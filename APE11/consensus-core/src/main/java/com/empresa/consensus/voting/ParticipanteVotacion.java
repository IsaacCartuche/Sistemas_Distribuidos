package com.empresa.consensus.voting;

import com.empresa.consensus.byzantine.NodoBizantino;
import com.empresa.consensus.config.ConsensusProperties;
import com.empresa.consensus.model.Mensaje;
import com.empresa.consensus.model.Resultado;
import com.empresa.consensus.model.Voto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ParticipanteVotacion {

    private final ConsensusProperties properties;
    private final NodoBizantino nodoBizantino;
    private final CoordinadorVotacion coordinadorVotacion;

    private final Map<String, VotacionLocal> votacionesLocales = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        // El participante se registra para escuchar votos
    }

    public void manejarVoteRequest(Mensaje mensaje, boolean nodoActivo) {
        if (!nodoActivo) return;

        String transaccionId = mensaje.getTransaccionId();
        String decision = mensaje.getDecision();

        log.info("P{} recibe VOTE_REQUEST para {}: {}", properties.getNodeId(), transaccionId, decision);

        // Determinar voto (honesto o bizantino)
        Voto voto = determinarVoto(transaccionId, decision);

        // Enviar VOTE_RESPONSE al coordinador
        long orden = System.currentTimeMillis();
        Mensaje respuesta = Mensaje.voteResponse(orden, properties.getNodeId(), mensaje.origen(), transaccionId, voto);

        // El coordinador es quien envió el request
        // Usamos exchange de votacion con routing key de respuesta
    }

    private Voto determinarVoto(String transaccionId, String decision) {
        // Verificar si este nodo es bizantino para esta transaccion
        if (nodoBizantino.esBizantino()) {
            // Log para evidencia: nodo bizantino participando
            log.warn("P{} (BIZANTINO) participando en votación {}: modo activo", 
                    properties.getNodeId(), transaccionId);
            
            // Si hay estrategia definida para esta transacción (cualquier destinatario)
            if (nodoBizantino.tieneEstrategiaParaTransaccion(transaccionId)) {
                // Usar primer voto de la estrategia como voto contradictorio de evidencia
                Voto votoBizantino = nodoBizantino.obtenerPrimerVotoBizantino(transaccionId);
                log.warn("P{} (BIZANTINO) vota {} para {} (estrategia contradictoria)", 
                        properties.getNodeId(), votoBizantino, transaccionId);
                return votoBizantino;
            }
        }

        // Voto honesto: validar la transaccion (simulacion simple)
        return validarTransaccionHonesta(transaccionId, decision);
    }

    private Voto validarTransaccionHonesta(String transaccionId, String decision) {
        // Simulacion: aprobar transacciones pares, rechazar impares
        // En real: consultar base de datos, verificar disponibilidad, etc.
        try {
            int idNum = Integer.parseInt(transaccionId.replaceAll("\\D+", ""));
            return (idNum % 2 == 0) ? Voto.SI : Voto.NO;
        } catch (NumberFormatException e) {
            return Voto.SI; // default aprobar
        }
    }

    public void manejarVoteResponse(Mensaje mensaje, boolean nodoActivo) {
        if (!nodoActivo) return;

        String transaccionId = mensaje.getTransaccionId();
        Voto voto = mensaje.getVoto();

        coordinadorVotacion.recibirVoto(transaccionId, mensaje.origen(), voto);
    }

    public void manejarDecision(Mensaje mensaje, boolean nodoActivo) {
        if (!nodoActivo) return;

        String transaccionId = mensaje.getTransaccionId();
        Resultado resultado = mensaje.getResultado();

        log.info("P{} recibe DECISION para {}: {}", properties.getNodeId(), transaccionId, resultado);

        // Aplicar decision localmente
        aplicarDecision(transaccionId, resultado);

        // Limpiar estado local
        votacionesLocales.remove(transaccionId);
    }

    private void aplicarDecision(String transaccionId, Resultado resultado) {
        log.info("P{} aplica decision {} para transaccion {}", properties.getNodeId(), resultado, transaccionId);
        // En real: commit/rollback en base de datos, liberar recursos, etc.
    }

    public static class VotacionLocal {
        private final String transaccionId;
        private final String decision;
        private Voto votoEmitido;

        public VotacionLocal(String transaccionId, String decision) {
            this.transaccionId = transaccionId;
            this.decision = decision;
        }

        public String getTransaccionId() { return transaccionId; }
        public String getDecision() { return decision; }
        public Voto getVotoEmitido() { return votoEmitido; }
        public void setVotoEmitido(Voto votoEmitido) { this.votoEmitido = votoEmitido; }
    }
}