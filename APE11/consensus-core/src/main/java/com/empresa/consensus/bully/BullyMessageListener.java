package com.empresa.consensus.bully;

import com.empresa.consensus.model.Mensaje;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BullyMessageListener {

    private final NodoConsenso nodoConsenso;

    @RabbitListener(queues = "#{@nodeQueue.name}")
    public void recibirMensaje(Mensaje mensaje) {
        log.debug("P{} recibió: {} de P{}", nodoConsenso.getNodeId(), mensaje.tipo(), mensaje.origen());
        nodoConsenso.recibir(mensaje);
    }

    @RabbitListener(queues = "#{@broadcastQueue.name}")
    public void recibirBroadcast(Mensaje mensaje) {
        log.debug("P{} recibió broadcast: {} de P{}", nodoConsenso.getNodeId(), mensaje.tipo(), mensaje.origen());
        nodoConsenso.recibir(mensaje);
    }
}