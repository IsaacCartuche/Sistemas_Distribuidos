package com.empresa.consensus.controller;

import com.empresa.consensus.bully.NodoConsenso;
import com.empresa.consensus.byzantine.NodoBizantino;
import com.empresa.consensus.metrics.MetricasConsenso;
import com.empresa.consensus.model.Voto;
import com.empresa.consensus.voting.CoordinadorVotacion;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/consensus")
@RequiredArgsConstructor
public class ConsensusController {

    private final NodoConsenso nodoConsenso;
    private final CoordinadorVotacion coordinadorVotacion;
    private final NodoBizantino nodoBizantino;
    private final MetricasConsenso metricasConsenso;

    @GetMapping("/leader")
    public ResponseEntity<Map<String, Object>> getLeader() {
        return ResponseEntity.ok(Map.of(
                "nodeId", nodoConsenso.getNodeId(),
                "leaderId", nodoConsenso.getCoordinadorConocido(),
                "isLeader", nodoConsenso.getNodeId() == nodoConsenso.getCoordinadorConocido(),
                "active", nodoConsenso.isActivo()
        ));
    }

    @PostMapping("/election/trigger")
    public ResponseEntity<Map<String, Object>> triggerElection() {
        nodoConsenso.iniciarEleccion();
        return ResponseEntity.ok(Map.of(
                "message", "Elección iniciada por nodo " + nodoConsenso.getNodeId(),
                "nodeId", nodoConsenso.getNodeId()
        ));
    }

    @PostMapping("/fail")
    public ResponseEntity<Map<String, Object>> simulateFailure() {
        nodoConsenso.fallar();
        return ResponseEntity.ok(Map.of(
                "message", "Nodo " + nodoConsenso.getNodeId() + " fallado",
                "nodeId", nodoConsenso.getNodeId()
        ));
    }

    @PostMapping("/recover")
    public ResponseEntity<Map<String, Object>> recover() {
        nodoConsenso.recuperar();
        return ResponseEntity.ok(Map.of(
                "message", "Nodo " + nodoConsenso.getNodeId() + " recuperado",
                "nodeId", nodoConsenso.getNodeId()
        ));
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        return ResponseEntity.ok(Map.of(
                "nodeId", nodoConsenso.getNodeId(),
                "active", nodoConsenso.isActivo(),
                "inElection", nodoConsenso.isEnEleccion(),
                "receivedOk", nodoConsenso.isRecibioOK(),
                "knownCoordinator", nodoConsenso.getCoordinadorConocido()
        ));
    }

    // Parte 2: Votación simple
    @PostMapping("/vote/start")
    public ResponseEntity<Map<String, Object>> startVote(@RequestBody Map<String, String> body) {
        String transaccionId = body.get("transaccionId");
        String decision = body.getOrDefault("decision", "APROBAR_TRANSACCION");
        nodoConsenso.iniciarVotacion(transaccionId, decision);
        return ResponseEntity.ok(Map.of(
                "message", "Votación iniciada para " + transaccionId,
                "transaccionId", transaccionId,
                "decision", decision,
                "coordinador", nodoConsenso.getNodeId()
        ));
    }

    @GetMapping("/vote/status/{transaccionId}")
    public ResponseEntity<Map<String, Object>> getVoteStatus(@PathVariable String transaccionId) {
        var estado = coordinadorVotacion.getEstado(transaccionId);
        if (estado == null) {
            return ResponseEntity.ok(Map.of("message", "Votación no encontrada o finalizada"));
        }
        return ResponseEntity.ok(Map.of(
                "transaccionId", estado.getTransaccionId(),
                "decision", estado.getDecision(),
                "votos", estado.getVotos()
        ));
    }

    // Parte 3: Nodos bizantinos
    @PostMapping("/byzantine/enable")
    public ResponseEntity<Map<String, Object>> enableByzantine() {
        nodoBizantino.activarModoBizantino();
        return ResponseEntity.ok(Map.of("message", "Modo bizantino activado en nodo " + nodoConsenso.getNodeId()));
    }

    @PostMapping("/byzantine/disable")
    public ResponseEntity<Map<String, Object>> disableByzantine() {
        nodoBizantino.desactivarModoBizantino();
        return ResponseEntity.ok(Map.of("message", "Modo bizantino desactivado en nodo " + nodoConsenso.getNodeId()));
    }

    @PostMapping("/byzantine/strategy")
    public ResponseEntity<Map<String, Object>> setByzantineStrategy(@RequestBody Map<String, Object> body) {
        String transaccionId = (String) body.get("transaccionId");
        @SuppressWarnings("unchecked")
        Map<String, String> votosMap = (Map<String, String>) body.get("votos");
        Map<Integer, Voto> votos = new java.util.HashMap<>();
        if (votosMap != null) {
            votosMap.forEach((k, v) -> votos.put(Integer.parseInt(k), Voto.valueOf(v.toUpperCase())));
        }
        nodoBizantino.definirEstrategia(transaccionId, votos);
        return ResponseEntity.ok(Map.of(
                "message", "Estrategia bizantina definida para " + transaccionId,
                "transaccionId", transaccionId,
                "votos", votos
        ));
    }

    // Parte 4: Métricas y evaluación
    @PostMapping("/metrics/round/start")
    public ResponseEntity<Map<String, Object>> startRound(@RequestBody Map<String, Object> body) {
        String rondaId = (String) body.get("rondaId");
        int nodosTotales = (int) body.getOrDefault("nodosTotales", 7);
        int nodosBizantinos = (int) body.getOrDefault("nodosBizantinos", 0);
        metricasConsenso.registrarInicioRonda(rondaId, nodosTotales, nodosBizantinos);
        return ResponseEntity.ok(Map.of("message", "Ronda " + rondaId + " iniciada"));
    }

    @PostMapping("/metrics/round/vote")
    public ResponseEntity<Map<String, Object>> recordVote(@RequestBody Map<String, Object> body) {
        String rondaId = (String) body.get("rondaId");
        int nodoId = (int) body.get("nodoId");
        String voto = (String) body.get("voto");
        metricasConsenso.registrarVoto(rondaId, nodoId, voto);
        return ResponseEntity.ok(Map.of("message", "Voto registrado"));
    }

    @PostMapping("/metrics/round/end")
    public ResponseEntity<Map<String, Object>> endRound(@RequestBody Map<String, Object> body) {
        String rondaId = (String) body.get("rondaId");
        String decision = (String) body.get("decision");
        boolean consenso = (boolean) body.getOrDefault("consenso", true);
        metricasConsenso.registrarDecision(rondaId, decision, consenso);
        return ResponseEntity.ok(Map.of("message", "Ronda " + rondaId + " finalizada"));
    }

    @GetMapping("/metrics/history")
    public ResponseEntity<List<MetricasConsenso.MetricasRonda>> getHistory() {
        return ResponseEntity.ok(metricasConsenso.getHistorial());
    }

    @GetMapping("/metrics/last")
    public ResponseEntity<MetricasConsenso.MetricasRonda> getLastRound() {
        return ResponseEntity.ok(metricasConsenso.getUltimaRonda());
    }
}