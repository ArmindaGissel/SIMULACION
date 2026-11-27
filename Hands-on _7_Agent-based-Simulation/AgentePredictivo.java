

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AgentePredictivo extends Agent {

    @Override
    protected void setup() {
        System.out.println("[AgentePredictivo] Iniciado y listo (SLR / MLR / PR con pivoteo parcial).");

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    if (msg.getPerformative() == ACLMessage.REQUEST) {
                        System.out.println("[AgentePredictivo] REQUEST recibido de: " + msg.getSender().getLocalName());
                        String reporte = procesarDatosPredictivos(msg.getContent());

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

    private String procesarDatosPredictivos(String contenido) {
        try {
            Map<String, String> params = parsearClaveValor(contenido);

            if (!params.containsKey("Y")) {
                return "ERROR en AgentePredictivo: No se encontró el vector dependiente Y.";
            }

            double[] y = parsearVector(params.get("Y"));

            // 1. Regresión Lineal Múltiple (MLR): claves X1, X2 e Y
            if (params.containsKey("X1") && params.containsKey("X2")) {
                double[] x1 = parsearVector(params.get("X1"));
                double[] x2 = parsearVector(params.get("X2"));
                if (x1.length != y.length || x2.length != y.length) {
                    return "ERROR en AgentePredictivo: Los vectores X1, X2 e Y deben tener la misma longitud.";
                }
                double[] x1Pred = params.containsKey("X1_PRED") ? parsearVector(params.get("X1_PRED")) : null;
                double[] x2Pred = params.containsKey("X2_PRED") ? parsearVector(params.get("X2_PRED")) : null;
                return ejecutarMLR(x1, x2, y, x1Pred, x2Pred);
            }

            if (!params.containsKey("X")) {
                return "ERROR en AgentePredictivo: No se encontró el vector independiente X (ni X1, X2).";
            }

            double[] x = parsearVector(params.get("X"));
            if (x.length != y.length) {
                return "ERROR en AgentePredictivo: Los vectores X e Y deben tener la misma longitud.";
            }

            double[] xPred = params.containsKey("X_PRED") ? parsearVector(params.get("X_PRED")) : null;
            int grado = params.containsKey("GRADO") ? Integer.parseInt(params.get("GRADO")) : 1;

            // 2. Regresión Polinomial (PR): X, Y con grado >= 2
            if (grado >= 2) {
                if (x.length <= grado) {
                    return "ERROR en AgentePredictivo: Se requieren más puntos que el grado del polinomio.";
                }
                return ejecutarPolinomial(x, y, grado, xPred);
            }

            // 3. Regresión Lineal Simple (SLR): X e Y
            return ejecutarSLR(x, y, xPred);

        } catch (Exception e) {
            return "ERROR en AgentePredictivo al procesar datos: " + e.getMessage();
        }
    }

    // --- 1. REGRESIÓN LINEAL SIMPLE (SLR) ---
    private String ejecutarSLR(double[] x, double[] y, double[] xPredCustom) {
        int n = x.length;
        double[][] matrizX = new double[n][2];
        double minX = x[0], maxX = x[0];

        for (int i = 0; i < n; i++) {
            matrizX[i][0] = 1.0;
            matrizX[i][1] = x[i];
            if (x[i] < minX) minX = x[i];
            if (x[i] > maxX) maxX = x[i];
        }

        double[] beta = resolverMinimosCuadrados(matrizX, y);
        double r2 = calcularR2(matrizX, y, beta);

        StringBuilder sb = new StringBuilder();
        sb.append("=== ANÁLISIS PREDICTIVO: REGRESIÓN LINEAL SIMPLE (SLR) ===\n");
        sb.append(String.format(Locale.US, "Muestras procesadas (N) : %d pares (X, Y)\n", n));
        sb.append(String.format(Locale.US, "Ecuación ajustada       : ŷ = %.4f %s %.4f·X\n",
                beta[0], (beta[1] >= 0 ? "+" : "-"), Math.abs(beta[1])));
        sb.append(String.format(Locale.US, "Coeficiente R²          : %.4f\n\n", r2));

        double[] puntosEvaluar = obtenerPuntosPrediccion(xPredCustom, minX, maxX, n);
        sb.append(String.format("Predicciones Generadas (%d puntos):\n", puntosEvaluar.length));
        for (int i = 0; i < puntosEvaluar.length; i++) {
            double xFut = puntosEvaluar[i];
            double yHat = beta[0] + beta[1] * xFut;
            sb.append(String.format(Locale.US, "  %d) X = %8.2f  -->  ŷ = %10.4f\n", (i + 1), xFut, yHat));
        }
        return sb.toString();
    }

    // --- 2. REGRESIÓN LINEAL MÚLTIPLE (MLR) ---
    private String ejecutarMLR(double[] x1, double[] x2, double[] y, double[] x1Custom, double[] x2Custom) {
        int n = y.length;
        double[][] matrizX = new double[n][3];
        double minX1 = x1[0], maxX1 = x1[0];
        double minX2 = x2[0], maxX2 = x2[0];

        for (int i = 0; i < n; i++) {
            matrizX[i][0] = 1.0;
            matrizX[i][1] = x1[i];
            matrizX[i][2] = x2[i];
            if (x1[i] < minX1) minX1 = x1[i];
            if (x1[i] > maxX1) maxX1 = x1[i];
            if (x2[i] < minX2) minX2 = x2[i];
            if (x2[i] > maxX2) maxX2 = x2[i];
        }

        double[] beta = resolverMinimosCuadrados(matrizX, y);
        double r2 = calcularR2(matrizX, y, beta);

        StringBuilder sb = new StringBuilder();
        sb.append("=== ANÁLISIS PREDICTIVO: REGRESIÓN LINEAL MÚLTIPLE (MLR) ===\n");
        sb.append(String.format(Locale.US, "Muestras procesadas (N) : %d registros (X1, X2, Y)\n", n));
        sb.append(String.format(Locale.US, "Ecuación ajustada       : ŷ = %.4f %s %.4f·X1 %s %.4f·X2\n",
                beta[0],
                (beta[1] >= 0 ? "+" : "-"), Math.abs(beta[1]),
                (beta[2] >= 0 ? "+" : "-"), Math.abs(beta[2])));
        sb.append(String.format(Locale.US, "Coeficiente R²          : %.4f\n\n", r2));

        double[] evalX1, evalX2;
        if (x1Custom != null && x2Custom != null && x1Custom.length == x2Custom.length) {
            evalX1 = x1Custom;
            evalX2 = x2Custom;
        } else {
            evalX1 = obtenerPuntosPrediccion(null, minX1, maxX1, n);
            evalX2 = obtenerPuntosPrediccion(null, minX2, maxX2, n);
        }

        sb.append(String.format("Predicciones Generadas (%d puntos):\n", evalX1.length));
        for (int i = 0; i < evalX1.length; i++) {
            double yHat = beta[0] + beta[1] * evalX1[i] + beta[2] * evalX2[i];
            sb.append(String.format(Locale.US, "  %d) (X1 = %7.2f, X2 = %7.2f)  -->  ŷ = %10.4f\n",
                    (i + 1), evalX1[i], evalX2[i], yHat));
        }
        return sb.toString();
    }

    // --- 3. REGRESIÓN POLINOMIAL (PR) ---
    private String ejecutarPolinomial(double[] x, double[] y, int grado, double[] xPredCustom) {
        int n = y.length;
        double[][] matrizX = new double[n][grado + 1];
        double minX = x[0], maxX = x[0];

        for (int i = 0; i < n; i++) {
            if (x[i] < minX) minX = x[i];
            if (x[i] > maxX) maxX = x[i];
            for (int j = 0; j <= grado; j++) {
                matrizX[i][j] = Math.pow(x[i], j);
            }
        }

        double[] beta = resolverMinimosCuadrados(matrizX, y);
        double r2 = calcularR2(matrizX, y, beta);

        StringBuilder ecuacion = new StringBuilder(String.format(Locale.US, "ŷ = %.4f", beta[0]));
        for (int j = 1; j <= grado; j++) {
            ecuacion.append(String.format(Locale.US, " %s %.4f·X^%d",
                    (beta[j] >= 0 ? "+" : "-"), Math.abs(beta[j]), j));
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("=== ANÁLISIS PREDICTIVO: REGRESIÓN POLINOMIAL (GRADO %d) ===\n", grado));
        sb.append(String.format(Locale.US, "Muestras procesadas (N) : %d pares (X, Y)\n", n));
        sb.append("Ecuación ajustada       : ").append(ecuacion).append("\n");
        sb.append(String.format(Locale.US, "Coeficiente R²          : %.4f\n\n", r2));

        double[] puntosEvaluar = obtenerPuntosPrediccion(xPredCustom, minX, maxX, n);
        sb.append(String.format("Predicciones Generadas (%d puntos):\n", puntosEvaluar.length));
        for (int i = 0; i < puntosEvaluar.length; i++) {
            double xFut = puntosEvaluar[i];
            double yHat = 0.0;
            for (int j = 0; j <= grado; j++) {
                yHat += beta[j] * Math.pow(xFut, j);
            }
            sb.append(String.format(Locale.US, "  %d) X = %8.2f  -->  ŷ = %10.4f\n", (i + 1), xFut, yHat));
        }
        return sb.toString();
    }

    private double[] obtenerPuntosPrediccion(double[] custom, double minX, double maxX, int n) {
        if (custom != null && custom.length > 0) {
            return custom;
        }
        double[] futuros = new double[5];
        double paso = (n > 1 && maxX > minX) ? (maxX - minX) / (n - 1) : 1.0;
        for (int i = 0; i < 5; i++) {
            futuros[i] = maxX + (i + 1) * paso;
        }
        return futuros;
    }

    private double[] resolverMinimosCuadrados(double[][] X, double[] y) {
        int n = X.length;
        int p = X[0].length;
        double[][] XtX = new double[p][p];
        double[] XtY = new double[p];

        for (int i = 0; i < p; i++) {
            for (int j = 0; j < p; j++) {
                double suma = 0.0;
                for (int k = 0; k < n; k++) {
                    suma += X[k][i] * X[k][j];
                }
                XtX[i][j] = suma;
            }
            double sumaY = 0.0;
            for (int k = 0; k < n; k++) {
                sumaY += X[k][i] * y[k];
            }
            XtY[i] = sumaY;
        }

        for (int i = 0; i < p; i++) {
            int filaMax = i;
            for (int k = i + 1; k < p; k++) {
                if (Math.abs(XtX[k][i]) > Math.abs(XtX[filaMax][i])) {
                    filaMax = k;
                }
            }
            double[] tempFila = XtX[i];
            XtX[i] = XtX[filaMax];
            XtX[filaMax] = tempFila;

            double tempVal = XtY[i];
            XtY[i] = XtY[filaMax];
            XtY[filaMax] = tempVal;

            if (Math.abs(XtX[i][i]) < 1e-12) {
                throw new ArithmeticException("Matriz singular o colinealidad perfecta en los datos.");
            }

            for (int k = i + 1; k < p; k++) {
                double factor = XtX[k][i] / XtX[i][i];
                XtY[k] -= factor * XtY[i];
                for (int j = i; j < p; j++) {
                    XtX[k][j] -= factor * XtX[i][j];
                }
            }
        }

        double[] beta = new double[p];
        for (int i = p - 1; i >= 0; i--) {
            double suma = 0.0;
            for (int j = i + 1; j < p; j++) {
                suma += XtX[i][j] * beta[j];
            }
            beta[i] = (XtY[i] - suma) / XtX[i][i];
        }
        return beta;
    }

    private double calcularR2(double[][] X, double[] y, double[] beta) {
        int n = y.length;
        double mediaY = 0.0;
        for (double val : y) mediaY += val;
        mediaY /= n;

        double ssTot = 0.0, ssRes = 0.0;
        for (int i = 0; i < n; i++) {
            double yPred = 0.0;
            for (int j = 0; j < beta.length; j++) {
                yPred += X[i][j] * beta[j];
            }
            ssTot += Math.pow(y[i] - mediaY, 2);
            ssRes += Math.pow(y[i] - yPred, 2);
        }
        return (ssTot == 0) ? 1.0 : 1.0 - (ssRes / ssTot);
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

    private double[] parsearVector(String csv) {
        String[] tokens = csv.split(",");
        double[] vec = new double[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            vec[i] = Double.parseDouble(tokens[i].trim());
        }
        return vec;
    }
}