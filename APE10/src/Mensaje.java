/** Registro inmutable de un mensaje enviado en la red simulada. */
public final class Mensaje {
    public final int orden;          // orden de registro
    public final double tEnvio;      // tiempo virtual de envío (ms)
    public final double tLlegada;    // tiempo virtual de llegada (ms)
    public final int origen;
    public final int destino;
    public final TipoMensaje tipo;
    public final boolean entregado;  // false si el destino estaba inactivo

    public Mensaje(int orden, double tEnvio, double tLlegada, int origen,
                   int destino, TipoMensaje tipo, boolean entregado) {
        this.orden = orden; this.tEnvio = tEnvio; this.tLlegada = tLlegada;
        this.origen = origen; this.destino = destino; this.tipo = tipo;
        this.entregado = entregado;
    }

    @Override public String toString() {
        return String.format("[t=%6.1f ms] P%-3d -> P%-3d : %-11s %s",
                tEnvio, origen, destino, tipo, entregado ? "" : "(sin respuesta: destino inactivo)");
    }
}
