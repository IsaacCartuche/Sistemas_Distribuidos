/** Tipos de mensaje que intervienen en el Algoritmo Bully. */
public enum TipoMensaje {
    ELECTION,     // "quiero iniciar una elección, ¿hay alguien mayor que yo?"
    OK,           // "estoy activo y tengo ID mayor; yo me encargo"
    COORDINATOR   // "soy el nuevo coordinador"
}
