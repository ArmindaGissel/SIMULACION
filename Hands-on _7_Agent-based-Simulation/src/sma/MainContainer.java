import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import java.net.ServerSocket;

public class MainContainer {

    public static void main(String[] args) {
        try {
            // Obtener automáticamente un puerto disponible en el sistema operativo
            int puertoLibre;
            try (ServerSocket socket = new ServerSocket(0)) {
                puertoLibre = socket.getLocalPort();
            }

            Runtime rt = Runtime.instance();
            rt.setCloseVM(true); // Libera el puerto y detiene la JVM al cerrar el RMA

            Profile profile = new ProfileImpl();
            profile.setParameter(Profile.MAIN_HOST, "localhost");
            profile.setParameter(Profile.MAIN_PORT, String.valueOf(puertoLibre));
            profile.setParameter(Profile.LOCAL_PORT, String.valueOf(puertoLibre));
            profile.setParameter(Profile.GUI, "true"); // Activa la GUI RMA de JADE

            System.out.println("[MainContainer] Iniciando plataforma JADE en puerto dinámico: " + puertoLibre);
            AgentContainer mainContainer = rt.createMainContainer(profile);

            // 1. Arrancar primero a los agentes especialistas para garantizar su registro
            AgentController predictivo = mainContainer.createNewAgent(
                    "predictivo", "AgentePredictivo", null);
            AgentController estocastico = mainContainer.createNewAgent(
                    "estocastico", "AgenteEstocastico", null);

            predictivo.start();
            estocastico.start();

            // 2. Arrancar al final al Agente Decisor (Coordinador / Interfaz)
            AgentController decisor = mainContainer.createNewAgent(
                    "decisor", "AgenteDecisor", null);
            decisor.start();

        } catch (Exception e) {
            System.err.println("[MainContainer] Error al iniciar la plataforma JADE: " + e.getMessage());
            e.printStackTrace();
        }
    }
}