package com.empresa.consensus.voting;

import com.empresa.consensus.config.RabbitMQConfig;
import com.empresa.consensus.model.Mensaje;
import com.empresa.consensus.model.Resultado;
import com.empresa.consensus.model.TipoMensaje;
import com.empresa.consensus.model.Voto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Component
@RequiredArgsConstructor
public class CoordinadorVotacion {

    private final RabbitTemplate rabbitTemplate;
    private final RabbitMQConfig rabbitMQConfig;

    private final Map<String, VotacionEstado> votacionesActivas = new ConcurrentHashMap<>();
    private final AtomicLong ordenMensaje = new AtomicLong(0);

    public void iniciarVotacion(String transaccionId, String decision, int totalNodos, int nodeId) {
        log.info("Coordinador P{} inicia votacion para transaccion: {}", nodeId, transaccionId);

        VotacionEstado estado = new VotacionEstado(transaccionId, decision, totalNodos, nodeId);
        votacionesActivas.put(transaccionId, estado);

        // Enviar VOTE_REQUEST a todos los nodos (incluyendo a si mismo)
        for (int i = 1; i <= totalNodos; i++) {
            long orden = ordenMensaje.incrementAndGet();
            Mensaje msg = Mensaje.voteRequest(orden, nodeId, i, transaccionId, decision);
            String routingKey = "vote." + transaccionId + ".node." + i;
            rabbitTemplate.convertAndSend(rabbitMQConfig.votingExchange().getName(), routingKey, msg);
        }

        // Programar timeout para recolectar votos
        new Thread(() -> {
            try {
                Thread.sleep(10000); // voteTimeoutMs
                finalizarVotacion(transaccionId, nodeId, totalNodos);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    public void recibirVoto(String transaccionId, int nodoOrigen, Voto voto) {
        VotacionEstado estado = votacionesActivas.get(transaccionId);
        if (estado != null) {
            estado.registrarVoto(nodoOrigen, voto);
            log.debug("Voto recibido de P{} para {}: {}", nodoOrigen, transaccionId, voto);
        }
    }

    private void finalizarVotacion(String transaccionId, int coordinadorId, int totalNodos) {
        VotacionEstado estado = votacionesActivas.remove(transaccionId);
        if (estado == null) return;

        Map<Integer, Voto> votos = estado.getVotos();
        long votosSi = votos.values().stream().filter(v -> v == Voto.SI).count();
        long votosNo = votos.values().stream().filter(v -> v == Voto.NO).count();

        Resultado resultado = votosSi > votosNo ? Resultado.COMMIT : Resultado.ABORT;
        boolean consensoAlcanzado = votosSi + votosNo > totalNodos / 2; // mayoria simple

        log.info("Votacion {} finalizada: SI={} NO={} -> {} (consenso: {})",
                transaccionId, votosSi, votosNo, resultado, consensoAlcanzado);

        // Difundir DECISION a todos los nodos
        for (int i = 1; i <= totalNodos; i++) {
            long orden = ordenMensaje.incrementAndGet();
            Mensaje msg = Mensaje.decision(orden, coordinadorId, i, transaccionId, resultado);
            String routingKey = "vote." + transaccionId + ".node." + i;
            rabbitTemplate.convertAndSend(rabbitMQConfig.votingExchange().getName(), routingKey, msg);
        }
    }

    public VotacionEstado getEstado(String transaccionId) {
        return votacionesActivas.get(transaccionId);
    }

    public static class VotacionEstado {
        private final String transaccionId;
        private final String decision;
        private final int totalNodos;
        private final int coordinadorId;
        private final Map<Integer, Voto> votos = new ConcurrentHashMap<>();

        public VotacionEstado(String transaccionId, String decision, int totalNodos, int coordinadorId) {
            this.transaccionId = transaccionId;
            this.decision = decision;
            this.totalNodos = totalNodos;
            this.coordinadorId = coordinadorId;
        }

        public void registrarVoto(int nodoId, Voto voto) {
            votos.put(nodoId, voto);
        }

        public Map<Integer, Voto> getVotos() {
            return Map.copyOf(votos);
        }

        public String getTransaccionId() { return transaccionId; }
        public String getDecision() { return decision; }
    }
}