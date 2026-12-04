/**
 * Proceso distribuido simulado. Cada proceso tiene un ID único, un estado
 * (activo/inactivo), una función para enviar mensajes y la lógica Bully.
 */
public class Proceso {
    private final int id;
    private boolean activo = true;
    private boolean enEleccion = false;
    private boolean recibioOK = false;
    private int coordinadorConocido = -1;
    private final Red red;

    public Proceso(int id, Red red) { this.id = id; this.red = red; }

    public int getId()                  { return id; }
    public boolean isActivo()           { return activo; }
    public int getCoordinadorConocido() { return coordinadorConocido; }
    public void setCoordinadorConocido(int c) { coordinadorConocido = c; }
    public void fallar()                { activo = false; }
    public void recuperar()             { activo = true; }
    public void reiniciarEleccion()     { enEleccion = false; }

    /** Función para enviar mensajes (delegada en la red simulada). */
    public void enviar(int destino, TipoMensaje tipo, double t) {
        red.enviar(this, destino, tipo, t);
    }

    /** Detección de falla: el proceso intenta contactar al coordinador. */
    public boolean detectarFalla(double t) {
        Proceso coord = red.get(coordinadorConocido);
        boolean caido = !coord.isActivo();
        red.log(String.format("[t=%6.1f ms] P%d detecta que el coordinador P%d NO responde (timeout)",
                t, id, coordinadorConocido));
        return caido;
    }

    /** Inicia una elección en el instante t: ELECTION a todos los ID superiores. */
    public void iniciarEleccion(double t) {
        if (!activo || enEleccion) return;
        enEleccion = true;
        red.log(String.format("[t=%6.1f ms] P%d inicia ELECCIÓN", t, id));

        recibioOK = false;
        for (int j = id + 1; j <= red.n(); j++) enviar(j, TipoMensaje.ELECTION, t);

        // Si dentro del timeout no llega ningún OK, este proceso gana la elección.
        double tTimeout = t + red.timeout();
        red.programar(tTimeout, () -> {
            if (activo && !recibioOK) {
                red.log(String.format("[t=%6.1f ms] P%d: timeout sin recibir OK -> se proclama COORDINADOR", tTimeout, id));
                anunciarCoordinador(tTimeout);
            }
        });
    }

    /** Manejo de un mensaje recibido (solo se invoca si el proceso está activo). */
    public void recibir(TipoMensaje tipo, int origen, double tLlegada) {
        switch (tipo) {
            case ELECTION -> {
                enviar(origen, TipoMensaje.OK, tLlegada);   // responde OK al de menor ID
                iniciarEleccion(tLlegada);                  // y toma el control
            }
            case OK -> recibioOK = true;   // existe un proceso mayor activo: se deja de competir
            case COORDINATOR -> {
                coordinadorConocido = origen;
            }
        }
    }

    /** Anuncia COORDINATOR a todos los procesos de ID inferior. */
    private void anunciarCoordinador(double t) {
        coordinadorConocido = id;
        red.setCoordinador(id, t);
        for (int j = 1; j < id; j++) enviar(j, TipoMensaje.COORDINATOR, t);
    }
}
