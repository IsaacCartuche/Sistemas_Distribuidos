package com.empresa.consensus.byzantine;

import com.empresa.consensus.model.Voto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class NodoBizantino {

    private boolean modoBizantino = false;
    private final Map<String, Map<Integer, Voto>> estrategias = new ConcurrentHashMap<>();

    public void activarModoBizantino() {
        this.modoBizantino = true;
        log.warn("MODO BIZANTINO ACTIVADO en este nodo");
    }

    public void desactivarModoBizantino() {
        this.modoBizantino = false;
        log.info("MODO BIZANTINO DESACTIVADO");
    }

    public boolean esBizantino() {
        return modoBizantino;
    }

    public void definirEstrategia(String transaccionId, Map<Integer, Voto> votosPorNodo) {
        estrategias.put(transaccionId, Map.copyOf(votosPorNodo));
        log.info("Estrategia bizantina definida para {}: {}", transaccionId, votosPorNodo);
    }

    public boolean tieneEstrategiaPara(String transaccionId, int nodoDestino) {
        Map<Integer, Voto> estrategia = estrategias.get(transaccionId);
        return estrategia != null && estrategia.containsKey(nodoDestino);
    }

    public Voto obtenerVotoBizantino(String transaccionId, int nodoDestino) {
        Map<Integer, Voto> estrategia = estrategias.get(transaccionId);
        if (estrategia != null && estrategia.containsKey(nodoDestino)) {
            return estrategia.get(nodoDestino);
        }
        // Default: votar SI si no hay estrategia especifica
        return Voto.SI;
    }

    public void limpiarEstrategias() {
        estrategias.clear();
    }

    public boolean tieneEstrategiaParaTransaccion(String transaccionId) {
        return estrategias.containsKey(transaccionId);
    }

    public Voto obtenerPrimerVotoBizantino(String transaccionId) {
        Map<Integer, Voto> estrategia = estrategias.get(transaccionId);
        if (estrategia != null && !estrategia.isEmpty()) {
            return estrategia.values().iterator().next();
        }
        return Voto.SI;
    }
}