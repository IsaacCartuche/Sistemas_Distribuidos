package com.empresa.consensus.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.Map;

/**
 * Mensaje inmutable para comunicación entre nodos via RabbitMQ.
 * Adaptado de APE 10 (Mensaje.java) para entorno distribuido real.
 */
public record Mensaje(
    @JsonProperty("orden") long orden,
    @JsonProperty("timestamp") long timestamp,
    @JsonProperty("origen") int origen,
    @JsonProperty("destino") int destino,
    @JsonProperty("tipo") TipoMensaje tipo,
    @JsonProperty("payload") Map<String, Object> payload,
    @JsonProperty("entregado") boolean entregado
) implements Serializable {

    public static Mensaje bullyElection(long orden, int origen, int destino) {
        return new Mensaje(orden, System.currentTimeMillis(), origen, destino, TipoMensaje.ELECTION, Map.of(), true);
    }

    public static Mensaje bullyOk(long orden, int origen, int destino) {
        return new Mensaje(orden, System.currentTimeMillis(), origen, destino, TipoMensaje.OK, Map.of(), true);
    }

    public static Mensaje bullyCoordinator(long orden, int origen, int destino, int nuevoCoordinador) {
        return new Mensaje(orden, System.currentTimeMillis(), origen, destino, TipoMensaje.COORDINATOR, Map.of("coordinatorId", nuevoCoordinador), true);
    }

    public static Mensaje voteRequest(long orden, int origen, int destino, String transaccionId, String decision) {
        return new Mensaje(orden, System.currentTimeMillis(), origen, destino, TipoMensaje.VOTE_REQUEST,
                Map.of("transaccionId", transaccionId, "decision", decision), true);
    }

    public static Mensaje voteResponse(long orden, int origen, int destino, String transaccionId, Voto voto) {
        return new Mensaje(orden, System.currentTimeMillis(), origen, destino, TipoMensaje.VOTE_RESPONSE,
                Map.of("transaccionId", transaccionId, "voto", voto.name()), true);
    }

    public static Mensaje decision(long orden, int origen, int destino, String transaccionId, Resultado resultado) {
        return new Mensaje(orden, System.currentTimeMillis(), origen, destino, TipoMensaje.DECISION,
                Map.of("transaccionId", transaccionId, "resultado", resultado.name()), true);
    }

    // Helpers para extraer payload tipado
    public String getTransaccionId() {
        return payload != null ? (String) payload.get("transaccionId") : null;
    }

    public String getDecision() {
        return payload != null ? (String) payload.get("decision") : null;
    }

    public Voto getVoto() {
        return payload != null ? Voto.valueOf((String) payload.get("voto")) : null;
    }

    public Resultado getResultado() {
        return payload != null ? Resultado.valueOf((String) payload.get("resultado")) : null;
    }

    public Integer getCoordinatorId() {
        return payload != null ? (Integer) payload.get("coordinatorId") : null;
    }
}