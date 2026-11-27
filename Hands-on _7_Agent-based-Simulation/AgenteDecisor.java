import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import java.util.HashMap;
import java.util.Map;
import javax.swing.SwingUtilities;

public class AgenteDecisor extends Agent implements DashboardDecisor.AccionesListener {

    private DashboardDecisor dashboard;

    @Override
    protected void setup() {
        System.out.println("[AgenteDecisor] Iniciado (Coordinador Puro - Arquitectura Modular).");

        // 1. Comportamiento cíclico para recibir respuestas INFORM de los especialistas
        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    if (msg.getPerformative() == ACLMessage.INFORM) {
                        String remitente = msg.getSender().getLocalName();
                        String reporte = msg.getContent();

                        System.out.println("\n[AgenteDecisor] Respuesta INFORM recibida de '" + remitente + "':\n");
                        System.out.println(reporte);

                        if (dashboard != null) {
                            SwingUtilities.invokeLater(() -> dashboard.mostrarReporte(remitente, reporte));
                        }
                    }
                } else {
                    block();
                }
            }
        });

        // 2. Lanzar la interfaz gráfica en el hilo de Swing
        SwingUtilities.invokeLater(() -> dashboard = new DashboardDecisor(this));
    }

    @Override
    public void onEjecutarSolicitud(String datosCrudos) {
        System.out.println("\n[AgenteDecisor] Payload recibido desde Dashboard: " + datosCrudos);
        inferirYEnrutar(datosCrudos);
    }

    @Override
    public void onCerrarPlataforma() {
        System.out.println("[AgenteDecisor] Apagando plataforma JADE y liberando recursos...");
        try {
            getContainerController().getPlatformController().kill();
        } catch (Exception ignored) {
        } finally {
            System.exit(0);
        }
    }

    // --- MOTOR DE INFERENCIA PURO Y ENRUTAMIENTO PUNTO A PUNTO ---
    private void inferirYEnrutar(String datosCrudos) {
        Map<String, String> claves = extraerClaves(datosCrudos);

        boolean tieneSeriesXY = claves.containsKey("Y") && (claves.containsKey("X") || claves.containsKey("X1"));
        boolean tieneEnsayosSinY = claves.containsKey("N") && !claves.containsKey("Y");

        String agenteDestino;
        String enfoqueDeducido;

        if (tieneSeriesXY) {
            agenteDestino = "predictivo";
            enfoqueDeducido = "Enfoque Predictivo (Vectores X/Y detectados -> Regresión)";
        } else if (tieneEnsayosSinY) {
            agenteDestino = "estocastico";
            enfoqueDeducido = "Enfoque Estocástico (Ensayos N sin serie Y -> Transformada Inversa)";
        } else {
            if (dashboard != null) {
                dashboard.mostrarAviso("Error de Inferencia", "Estructura de datos no reconocida.", TemaUI.BTN_DANGER);
            }
            return;
        }

        System.out.println("[AgenteDecisor] Enfoque inferido : " + enfoqueDeducido);
        System.out.println("[AgenteDecisor] Enrutando punto a punto hacia '" + agenteDestino + "' vía ACLMessage.REQUEST...");

        ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
        request.addReceiver(new AID(agenteDestino, AID.ISLOCALNAME));
        request.setContent(datosCrudos);
        send(request);
    }

    private Map<String, String> extraerClaves(String entrada) {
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