import java.util.*;
import java.util.function.*;

/** Red simulada: entrega mensajes, registra la bitácora y mantiene el reloj virtual. */
public class Red {
    public static final double LATENCIA_MS = 10.0;   // retardo de un salto
    public static final double TIMEOUT_MS  = 30.0;   // espera de OK (> 2 x latencia)

    private final List<Proceso> procesos = new ArrayList<>();
    private final List<Mensaje> mensajes = new ArrayList<>();
    private final List<String> bitacora  = new ArrayList<>();
    private int orden = 0;
    private int coordinadorFinal = -1;
    private double tInicio = 0, tFin = 0;

    /** Evento de la simulación de eventos discretos (entrega de mensaje o timeout). */
    private static final class Evento {
        final double t; final long seq; final Runnable accion;
        Evento(double t, long seq, Runnable a) { this.t = t; this.seq = seq; this.accion = a; }
    }
    private final PriorityQueue<Evento> cola = new PriorityQueue<>(
            Comparator.<Evento>comparingDouble(e -> e.t).thenComparingLong(e -> e.seq));
    private long seqEv = 0;

    public void programar(double t, Runnable accion) { cola.add(new Evento(t, seqEv++, accion)); }

    public Red(int n) {
        for (int i = 1; i <= n; i++) procesos.add(new Proceso(i, this));
    }

    public int n()                 { return procesos.size(); }
    public List<Proceso> procesosLista() { return procesos; }
    public Proceso get(int id)     { return procesos.get(id - 1); }
    public double timeout()        { return TIMEOUT_MS; }
    public List<Mensaje> mensajes(){ return mensajes; }
    public List<String> bitacora() { return bitacora; }
    public int coordinadorFinal()  { return coordinadorFinal; }
    public void log(String s)      { bitacora.add(s); }

    public void setCoordinador(int id, double tAnuncio) { coordinadorFinal = id; }

    public void enviar(Proceso origen, int destino, TipoMensaje tipo, double t) {
        Proceso d = get(destino);
        double llegada = t + LATENCIA_MS;
        Mensaje m = new Mensaje(orden++, t, llegada, origen.getId(), destino, tipo, d.isActivo());
        mensajes.add(m);
        tFin = Math.max(tFin, llegada);
        if (d.isActivo()) programar(llegada, () -> d.recibir(tipo, origen.getId(), llegada));
    }

    /** Ejecuta un escenario completo y devuelve las métricas. */
    public Resultado ejecutar(int iniciador) {
        long ns0 = System.nanoTime();
        tInicio = 0; tFin = 0;
        programar(0.0, () -> get(iniciador).iniciarEleccion(0.0));
        while (!cola.isEmpty()) { Evento e = cola.poll(); e.accion.run(); }
        long ns = System.nanoTime() - ns0;

        Resultado r = new Resultado();
        r.n = n(); r.iniciador = iniciador; r.coordinador = coordinadorFinal;
        r.convergenciaVirtualMs = tFin - tInicio;
        r.tiempoRealUs = ns / 1000.0;
        for (Mensaje m : mensajes) {
            r.total++;
            switch (m.tipo) { case ELECTION -> r.election++; case OK -> r.ok++; case COORDINATOR -> r.coordinator++; }
            if (!m.entregado) r.perdidos++;
        }
        return r;
    }

    /** Mensajes ordenados cronológicamente (tiempo virtual de envío). */
    public List<Mensaje> mensajesOrdenados() {
        List<Mensaje> l = new ArrayList<>(mensajes);
        l.sort(Comparator.<Mensaje>comparingDouble(m -> m.tEnvio).thenComparingInt(m -> m.orden));
        return l;
    }

    public boolean consistente() {
        for (Proceso p : procesos)
            if (p.isActivo() && p.getCoordinadorConocido() != coordinadorFinal) return false;
        return true;
    }

    public static class Resultado {
        public int n, iniciador, coordinador, total, election, ok, coordinator, perdidos;
        public double convergenciaVirtualMs, tiempoRealUs;
    }
}
