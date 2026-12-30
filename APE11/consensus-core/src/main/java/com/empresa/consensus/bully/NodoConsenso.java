package com.empresa.consensus.bully;

import com.empresa.consensus.byzantine.NodoBizantino;
import com.empresa.consensus.config.ConsensusProperties;
import com.empresa.consensus.config.RabbitMQConfig;
import com.empresa.consensus.model.Mensaje;
import com.empresa.consensus.model.TipoMensaje;
import com.empresa.consensus.voting.CoordinadorVotacion;
import com.empresa.consensus.voting.ParticipanteVotacion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Component
@RequiredArgsConstructor
public class NodoConsenso {

    private final ConsensusProperties properties;
    private final RabbitTemplate rabbitTemplate;
    private final RabbitMQConfig rabbitMQConfig;
    private final CoordinadorVotacion coordinadorVotacion;
    private final NodoBizantino nodoBizantino;
    private final ObjectProvider<ParticipanteVotacion> participanteVotacionProvider;

    private final AtomicBoolean activo = new AtomicBoolean(true);
    private final AtomicBoolean enEleccion = new AtomicBoolean(false);
    private final AtomicBoolean recibioOK = new AtomicBoolean(false);
    private final AtomicInteger coordinadorConocido = new AtomicInteger(-1);
    private final AtomicLong ordenMensaje = new AtomicLong(0);

    // Para tracking de elección actual
    private final AtomicInteger electionInitiator = new AtomicInteger(-1);

    @PostConstruct
    public void init() {
        // El coordinador inicial es el nodo con mayor ID
        coordinadorConocido.set(properties.getTotalNodes());
        log.info("Nodo {} iniciado. Coordinador inicial conocido: P{}", properties.getNodeId(), coordinadorConocido.get());

        // Si soy el coordinador inicial y estoy activo, anunciarme
        if (properties.getNodeId() == properties.getTotalNodes()) {
            anunciarCoordinador();
        }
    }

    @PreDestroy
    public void shutdown() {
        activo.set(false);
    }

    public int getNodeId() {
        return properties.getNodeId();
    }

    public boolean isActivo() {
        return activo.get();
    }

    public void fallar() {
        activo.set(false);
        log.warn("Nodo {} FALLÓ", properties.getNodeId());
    }

    public void recuperar() {
        activo.set(true);
        log.info("Nodo {} RECUPERADO", properties.getNodeId());
    }

    public int getCoordinadorConocido() {
        return coordinadorConocido.get();
    }

    /**
     * Detecta si el coordinador actual no responde.
     * En entorno real, esto se haría con heartbeats o timeouts de requests.
     */
    public boolean detectarFallaCoordinador() {
        int coord = coordinadorConocido.get();
        if (coord == properties.getNodeId()) {
            return false; // Yo soy el coordinador
        }
        if (coord == -1) {
            return true; // No hay coordinador conocido
        }

        // En implementación real: enviar heartbeat RPC y esperar respuesta
        // Por simplicidad en APE 11 Parte 1: simulamos detección por flag
        boolean caido = !activo.get(); // placeholder - en real verificar conectividad
        log.info("[t={} ms] P{} detecta que el coordinador P{} NO responde",
                System.currentTimeMillis(), properties.getNodeId(), coord);
        return caido;
    }

    /**
     * Inicia elección Bully: envía ELECTION a todos los nodos con ID mayor.
     * Adaptado de APE 10 Proceso.iniciarEleccion()
     */
    public void iniciarEleccion() {
        if (!activo.get() || enEleccion.get()) {
            return;
        }
        enEleccion.set(true);
        recibioOK.set(false);
        electionInitiator.set(properties.getNodeId());

        long orden = ordenMensaje.incrementAndGet();
        log.info("[t={} ms] P{} inicia ELECCIÓN", System.currentTimeMillis(), properties.getNodeId());

        // Enviar ELECTION a todos los nodos con ID mayor
        for (int j = properties.getNodeId() + 1; j <= properties.getTotalNodes(); j++) {
            if (j != properties.getNodeId()) {
                Mensaje msg = Mensaje.bullyElection(orden, properties.getNodeId(), j);
                enviarMensaje(msg, "node." + j);
            }
        }

        // Programar timeout: si no recibo OK, me proclamo coordinador
        new Thread(() -> {
            try {
                Thread.sleep(properties.getElectionTimeoutMs());
                if (activo.get() && enEleccion.get() && !recibioOK.get()) {
                    log.info("[t={} ms] P{}: timeout sin recibir OK -> se proclama COORDINADOR",
                            System.currentTimeMillis(), properties.getNodeId());
                    anunciarCoordinador();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    /**
     * Maneja mensaje recibido (callback desde listener RabbitMQ).
     * Adaptado de APE 10 Proceso.recibir()
     */
    public void recibir(Mensaje mensaje) {
        if (!activo.get()) return;

        switch (mensaje.tipo()) {
            case ELECTION -> manejarElection(mensaje);
            case OK -> manejarOk(mensaje);
            case COORDINATOR -> manejarCoordinator(mensaje);
            case VOTE_REQUEST -> manejarVoteRequest(mensaje);
            case VOTE_RESPONSE -> manejarVoteResponse(mensaje);
            case DECISION -> manejarDecision(mensaje);
            default -> log.debug("Mensaje no manejado en Bully: {}", mensaje.tipo());
        }
    }

    private void manejarVoteRequest(Mensaje msg) {
        participanteVotacionProvider.getObject().manejarVoteRequest(msg, activo.get());
    }

    private void manejarVoteResponse(Mensaje msg) {
        participanteVotacionProvider.getObject().manejarVoteResponse(msg, activo.get());
    }

    private void manejarDecision(Mensaje msg) {
        participanteVotacionProvider.getObject().manejarDecision(msg, activo.get());
    }

    /**
     * Inicia una votacion como coordinador.
     * Solo debe ser llamado por el nodo que es coordinador actual.
     */
    public void iniciarVotacion(String transaccionId, String decision) {
        log.info("P{} iniciando votacion para {}: {}", properties.getNodeId(), transaccionId, decision);
        if (coordinadorConocido.get() != properties.getNodeId()) {
            log.warn("P{} no es coordinador, no puede iniciar votacion", properties.getNodeId());
            return;
        }
        coordinadorVotacion.iniciarVotacion(transaccionId, decision, properties.getTotalNodes(), properties.getNodeId());
    }

    private void manejarElection(Mensaje msg) {
        // Responder OK al nodo de menor ID
        long orden = ordenMensaje.incrementAndGet();
        Mensaje ok = Mensaje.bullyOk(orden, properties.getNodeId(), msg.origen());
        enviarMensaje(ok, "node." + msg.origen());

        // Y tomar control: iniciar mi propia elección
        if (!enEleccion.get()) {
            iniciarEleccion();
        }
    }

    private void manejarOk(Mensaje msg) {
        // Existe un proceso mayor activo: me dejo de competir
        recibioOK.set(true);
        enEleccion.set(false);
        log.debug("P{} recibió OK de P{}", properties.getNodeId(), msg.origen());
    }

    private void manejarCoordinator(Mensaje msg) {
        int nuevoCoord = msg.getCoordinatorId();
        coordinadorConocido.set(nuevoCoord);
        enEleccion.set(false);
        recibioOK.set(false);
        log.info("P{} actualiza coordinador conocido: P{}", properties.getNodeId(), nuevoCoord);
    }

    /**
     * Anuncia COORDINATOR a todos los nodos de ID inferior.
     * Adaptado de APE 10 Proceso.anunciarCoordinador()
     */
    private void anunciarCoordinador() {
        coordinadorConocido.set(properties.getNodeId());
        enEleccion.set(false);
        recibioOK.set(false);

        long orden = ordenMensaje.incrementAndGet();
        for (int j = 1; j < properties.getNodeId(); j++) {
            Mensaje msg = Mensaje.bullyCoordinator(orden, properties.getNodeId(), j, properties.getNodeId());
            enviarMensaje(msg, "node." + j);
        }
        log.info("P{} se proclamó COORDINADOR y notificó a nodos inferiores", properties.getNodeId());
    }

    private void enviarMensaje(Mensaje msg, String routingKey) {
        try {
            rabbitTemplate.convertAndSend(rabbitMQConfig.bullyExchange().getName(), routingKey, msg);
        } catch (Exception e) {
            log.error("Error enviando mensaje a {}: {}", routingKey, e.getMessage());
        }
    }

    // Métodos para testing/métricas
    public boolean isEnEleccion() { return enEleccion.get(); }
    public boolean isRecibioOK() { return recibioOK.get(); }
}