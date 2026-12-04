import java.io.*;
import java.util.*;

/** Práctica 10 - Algoritmo Bully. Ejecuta los escenarios y el análisis comparativo. */
public class Main {

    static Red crear(int n, int... caidos) {
        Red r = new Red(n);
        for (Proceso p : r.procesosLista()) p.setCoordinadorConocido(n); // coordinador inicial = Pn
        for (int c : caidos) r.get(c).fallar();
        return r;
    }

    static void escenario(String titulo, int n, int iniciador, int... caidos) {
        System.out.println("\n==================================================================");
        System.out.println(titulo);
        System.out.println("==================================================================");
        Red r = crear(n, caidos);
        System.out.println("Procesos: P1..P" + n + " | Coordinador inicial: P" + n
                + " | Inactivos: " + Arrays.toString(caidos) + " | Detecta/Inicia: P" + iniciador);
        if (r.get(n).isActivo()) {
            System.out.println("(El coordinador P" + n + " sigue activo; P" + iniciador + " lanza una elección de prueba)");
        } else {
            r.get(iniciador).detectarFalla(0.0);
        }
        Red.Resultado res = r.ejecutar(iniciador);
        r.bitacora().stream().filter(s -> s.contains("detecta")).forEach(System.out::println);
        for (Mensaje m : r.mensajesOrdenados()) System.out.println(m);
        System.out.println("------------------------------------------------------------------");
        System.out.printf("ELECTION=%d  OK=%d  COORDINATOR=%d  TOTAL=%d  (sin respuesta=%d)%n",
                res.election, res.ok, res.coordinator, res.total, res.perdidos);
        System.out.println("Nuevo coordinador: P" + res.coordinador);
        System.out.printf("Tiempo de convergencia (virtual): %.1f ms | tiempo real de CPU: %.1f us%n",
                res.convergenciaVirtualMs, res.tiempoRealUs);
        System.out.println("Estado consistente en procesos activos: " + r.consistente());
    }

    public static void main(String[] args) throws Exception {
        System.out.printf("Parámetros de red simulada: latencia=%.0f ms, timeout=%.0f ms%n",
                Red.LATENCIA_MS, Red.TIMEOUT_MS);

        escenario("ESCENARIO A: falla del coordinador P5 (P2 detecta)", 5, 2, 5);
        escenario("ESCENARIO B: fallas simultáneas de P5 y P4 (P2 detecta)", 5, 2, 5, 4);
        escenario("ESCENARIO C: falla de P5, detecta P4 (mejor caso)", 5, 4, 5);
        escenario("ESCENARIO D: el proceso de mayor ID (P5) está activo", 5, 2);

        // Comparación con diferente número de procesos
        System.out.println("\n==================================================================");
        System.out.println("COMPARACIÓN POR NÚMERO DE PROCESOS (cae PN, detecta P2 / detecta P(N-1))");
        System.out.println("==================================================================");
        int[] ns = {3, 5, 10, 20, 50, 100, 200, 500};
        StringBuilder csv = new StringBuilder(
            "N,iniciador,ELECTION,OK,COORDINATOR,TOTAL,convergencia_ms,tiempo_real_us,coordinador,formula_total\n");
        System.out.printf("%-5s %-10s %-9s %-7s %-12s %-8s %-14s %-12s %-6s%n",
                "N", "Iniciador", "ELECTION", "OK", "COORDINATOR", "TOTAL", "Conv.(ms)", "Real(us)", "Lider");
        for (int n : ns) {
            for (int ini : new LinkedHashSet<>(Arrays.asList(2, n - 1))) {
                // promedio de tiempo real sobre varias repeticiones (calentamiento JIT)
                double sum = 0; int rep = 200; Red.Resultado res = null;
                for (int k = 0; k < rep; k++) {
                    Red r = crear(n, n);
                    res = r.ejecutar(ini);
                    if (k >= 50) sum += res.tiempoRealUs;
                }
                double real = sum / (rep - 50);
                long formula = formula(n, ini);
                System.out.printf("%-5d P%-9d %-9d %-7d %-12d %-8d %-14.1f %-12.1f P%-5d%n",
                        n, ini, res.election, res.ok, res.coordinator, res.total, res.convergenciaVirtualMs, real, res.coordinador);
                csv.append(String.format(Locale.US, "%d,%d,%d,%d,%d,%d,%.1f,%.2f,%d,%d%n",
                        n, ini, res.election, res.ok, res.coordinator, res.total,
                        res.convergenciaVirtualMs, real, res.coordinador, formula));
                if (formula != res.total) System.out.println("  !! la fórmula NO coincide: " + formula);
            }
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter("out/comparacion.csv"))) { pw.print(csv); }
        System.out.println("\nCSV generado: out/comparacion.csv");
    }

    /** Total teórico (cae solo PN, inicia i<=N-1): ELECTION + OK + COORDINATOR. */
    static long formula(int n, int i) {
        long k = n - i;                       // procesos activos desde i hasta N-1
        long election = k * (k + 1) / 2;      // sum_{q=i}^{N-1} (N-q) = k(k+1)/2
        long ok = k * (k - 1) / 2;            // pares (p<q) entre activos
        long coord = n - 2;                   // P(N-1) -> P1..P(N-2)
        return election + ok + coord;
    }
}
