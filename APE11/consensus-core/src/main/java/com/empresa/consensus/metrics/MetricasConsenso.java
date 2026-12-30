package com.empresa.consensus.metrics;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class MetricasConsenso {

    private final Map<String, MetricasRonda> metricasPorRonda = new ConcurrentHashMap<>();
    private final List<MetricasRonda> historial = new ArrayList<>();

    public void registrarInicioRonda(String rondaId, int nodosTotales, int nodosBizantinos) {
        MetricasRonda m = new MetricasRonda(rondaId, nodosTotales, nodosBizantinos);
        metricasPorRonda.put(rondaId, m);
        log.info("Ronda {} iniciada: N={}, f={}", rondaId, nodosTotales, nodosBizantinos);
    }

    public void registrarVoto(String rondaId, int nodoId, String voto) {
        MetricasRonda m = metricasPorRonda.get(rondaId);
        if (m != null) {
            m.agregarVoto(nodoId, voto);
        }
    }

    public void registrarDecision(String rondaId, String decision, boolean consensoAlcanzado) {
        MetricasRonda m = metricasPorRonda.get(rondaId);
        if (m != null) {
            m.setDecisionFinal(decision);
            m.setConsensoAlcanzado(consensoAlcanzado);
            m.calcularInconsistencias();
            historial.add(m);
            metricasPorRonda.remove(rondaId);
            log.info("Ronda {} finalizada: decision={}, consenso={}, inconsistencias={}",
                    rondaId, decision, consensoAlcanzado, m.getInconsistencias().size());
        }
    }

    public List<MetricasRonda> getHistorial() {
        return List.copyOf(historial);
    }

    public MetricasRonda getUltimaRonda() {
        return historial.isEmpty() ? null : historial.get(historial.size() - 1);
    }

    public void limpiarHistorial() {
        historial.clear();
        metricasPorRonda.clear();
    }

    public static class MetricasRonda {
        private final String rondaId;
        private final int nodosTotales;
        private final int nodosBizantinos;
        private final Map<Integer, String> votos = new ConcurrentHashMap<>();
        private String decisionFinal;
        private boolean consensoAlcanzado;
        private List<String> inconsistencias = new ArrayList<>();
        private long timestampInicio = System.currentTimeMillis();
        private long timestampFin;

        public MetricasRonda(String rondaId, int nodosTotales, int nodosBizantinos) {
            this.rondaId = rondaId;
            this.nodosTotales = nodosTotales;
            this.nodosBizantinos = nodosBizantinos;
        }

        public void agregarVoto(int nodoId, String voto) {
            votos.put(nodoId, voto);
        }

        public void setDecisionFinal(String decisionFinal) {
            this.decisionFinal = decisionFinal;
            this.timestampFin = System.currentTimeMillis();
        }

        public void setConsensoAlcanzado(boolean consensoAlcanzado) {
            this.consensoAlcanzado = consensoAlcanzado;
        }

        public void calcularInconsistencias() {
            // Detectar votos contradictorios de un mismo nodo (bizantino)
            // En implementación real se compararía con ground truth
            long votosSi = votos.values().stream().filter("SI"::equalsIgnoreCase).count();
            long votosNo = votos.values().stream().filter("NO"::equalsIgnoreCase).count();

            if (votosSi > 0 && votosNo > 0 && nodosBizantinos > 0) {
                inconsistencias.add("Votos contradictorios detectados: SI=" + votosSi + " NO=" + votosNo);
            }
        }

        public String getRondaId() { return rondaId; }
        public int getNodosTotales() { return nodosTotales; }
        public int getNodosBizantinos() { return nodosBizantinos; }
        public Map<Integer, String> getVotos() { return Map.copyOf(votos); }
        public String getDecisionFinal() { return decisionFinal; }
        public boolean isConsensoAlcanzado() { return consensoAlcanzado; }
        public List<String> getInconsistencias() { return List.copyOf(inconsistencias); }
        public long getDuracionMs() { return timestampFin - timestampInicio; }

        public boolean cumpleN3fMas1() {
            return nodosTotales >= 3 * nodosBizantinos + 1;
        }
    }
}