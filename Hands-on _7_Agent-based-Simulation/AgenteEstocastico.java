

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class AgenteEstocastico extends Agent {

    @Override
    protected void setup() {
        System.out.println("[AgenteEstocastico] Iniciado y listo (Transformada Inversa).");

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    if (msg.getPerformative() == ACLMessage.REQUEST) {
                        System.out.println("[AgenteEstocastico] REQUEST recibido de: " + msg.getSender().getLocalName());
                        String reporte = ejecutarTransformadaInversa(msg.getContent());

                        ACLMessage reply = msg.createReply();
                        reply.setPerformative(ACLMessage.INFORM);
                        reply.setContent(reporte);
                        send(reply);
                    }
                } else {
                    block();
                }
            }
        });
    }

    private String ejecutarTransformadaInversa(String contenido) {
        try {
            Map<String, String> params = parsearClaveValor(contenido);

            int n = Integer.parseInt(params.getOrDefault("N", "200"));
            double a = Double.parseDouble(params.getOrDefault("A", "2.0"));
            double b = Double.parseDouble(params.getOrDefault("B", "8.0"));
            double tMax = Double.parseDouble(params.getOrDefault("T_MAX", "6.0"));

            if (b <= a || n <= 0) {
                return "ERROR en AgenteEstocastico: Parámetros inválidos (verifique que b > a y N > 0).";
            }

            double rango = b - a;
            double anchoTramo = rango / 4.0;
            int[] observadas = new int[4];
            double esperada = n / 4.0;

            int fallasSLA = 0;
            double sumaX = 0.0;
            Random random = new Random();
            StringBuilder muestra = new StringBuilder();

            for (int i = 0; i < n; i++) {
                double u = random.nextDouble();
                double x = a + rango * u;
                sumaX += x;

                int idx = (int) ((x - a) / anchoTramo);
                if (idx >= 4) idx = 3;
                if (idx < 0) idx = 0;
                observadas[idx]++;

                boolean incumple = x > tMax;
                if (incumple) {
                    fallasSLA++;
                }

                if (i < 5) {
                    muestra.append(String.format(Locale.US,
                            "  #%d -> U = %.4f  |  X = %.2f + %.2f(%.4f) = %.4f s  [%s]\n",
                            (i + 1), u, a, rango, u, x, incumple ? "FALLA SLA" : "OK"));
                }
            }

            double chiCuadrada = 0.0;
            for (int i = 0; i < 4; i++) {
                double diff = observadas[i] - esperada;
                chiCuadrada += (diff * diff) / esperada;
            }
            boolean uniformeValida = chiCuadrada <= 7.815;

            double mediaMuestral = sumaX / n;
            double mediaTeorica = (a + b) / 2.0;
            double pFallaSimulada = ((double) fallasSLA / n) * 100.0;
            double pFallaTeorica = (tMax < a) ? 100.0 : (tMax >= b ? 0.0 : ((b - tMax) / rango) * 100.0);

            StringBuilder sb = new StringBuilder();
            sb.append("=== SIMULACIÓN ESTOCÁSTICA: TRANSFORMADA INVERSA ===\n");
            sb.append(String.format(Locale.US, "Ecuación calibrada : X = %.2f + %.2f · U\n", a, rango));
            sb.append(String.format(Locale.US, "Parámetros         : N = %d | Cotas = [%.2f, %.2f] s | SLA (T_max) = %.2f s\n\n",
                    n, a, b, tMax));

            sb.append("Muestra de las primeras 5 peticiones simuladas:\n");
            sb.append(muestra).append("\n");

            sb.append("Validación de Uniformidad (Prueba Chi-cuadrada, k=4, gl=3):\n");
            sb.append(String.format(Locale.US, "  Frecuencias Observadas (Oi): [%d, %d, %d, %d] vs Esperada (Ei): %.1f\n",
                    observadas[0], observadas[1], observadas[2], observadas[3], esperada));
            sb.append(String.format(Locale.US, "  Estadístico Chi^2 = %.4f  (Criterio <= 7.815 -> %s)\n\n",
                    chiCuadrada, uniformeValida ? "UNIFORMIDAD VALIDADA" : "DESVIACIÓN DETECTADA"));

            sb.append("Resultados de Auditoría Operativa SLA:\n");
            sb.append(String.format(Locale.US, "  Media Muestral (x̄)        : %.4f s  (Teórica: %.4f s)\n",
                    mediaMuestral, mediaTeorica));
            sb.append(String.format(Locale.US, "  Peticiones fuera de SLA   : %d / %d\n", fallasSLA, n));
            sb.append(String.format(Locale.US, "  Probabilidad de Falla     : %.2f%%  (Teórica: %.2f%%)\n",
                    pFallaSimulada, pFallaTeorica));

            return sb.toString();

        } catch (Exception e) {
            return "ERROR en AgenteEstocastico al procesar entrada: " + e.getMessage();
        }
    }

    private Map<String, String> parsearClaveValor(String entrada) {
        Map<String, String> mapa = new HashMap<>();
        String[] pares = entrada.split("[;\\n]");
        for (String par : pares) {
            if (par.contains("=")) {
                String[] kv = par.split("=", 2);
                mapa.put(kv[0].trim().toUpperCase(), kv[1].trim());
            }
        }
        return mapa;
    }
}