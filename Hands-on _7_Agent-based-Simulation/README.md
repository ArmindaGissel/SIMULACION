# Sistema Multiagente (SMA) — Simulación Estocástica y Modelos Predictivos

Implementación de un Sistema Multiagente (SMA) en Java sobre la plataforma **JADE**, diseñado bajo una arquitectura desacoplada y modular para la toma de decisiones automatizada entre enfoques estocásticos y predictivos sin el uso del Directory Facilitator (DF).

## Arquitectura del Sistema

El sistema opera mediante comunicación directa punto a punto utilizando mensajes ACL (`ACLMessage.REQUEST` y `ACLMessage.INFORM`) y asignación dinámica de puertos (`ServerSocket(0)`):

1. **`MainContainer`**: Inicializa la plataforma JADE en un puerto libre asignado automáticamente por el sistema operativo, levanta la interfaz RMA y despliega los agentes especialistas antes de iniciar al coordinador.
2. **`AgenteDecisor` (Coordinador Puro)**: Actúa como puerta de entrada e inferidor lógico. Evalúa la estructura de los datos recibidos (presencia de series `X`/`Y` frente a ensayos `N`) sin realizar cálculos matemáticos y enruta la solicitud al especialista correspondiente.
3. **`AgenteEstocastico` (Especialista en Simulación)**: Ejecuta simulaciones basadas en el Método de la Transformada Inversa ($X = a + (b - a)\cdot U$), calcula el cumplimiento de métricas SLA ($T_{\max}$) y valida la uniformidad mediante la prueba de bondad de ajuste Chi-cuadrada ($\chi^2$).
4. **`AgentePredictivo` (Especialista en Regresión)**: Resuelve modelos de Regresión Lineal Simple (SLR), Regresión Lineal Múltiple (MLR) y Regresión Polinomial (grado $n$) mediante Mínimos Cuadrados Ordinarios (OLS) y eliminación gaussiana con pivoteo parcial, generando proyecciones a 5 pasos.
5. **`DashboardDecisor` y `TemaUI` (Capa de Presentación)**: Interfaz gráfica de escritorio construida con Java 2D (`Graphics2D` con antialiasing) bajo estilo *Enterprise Light*, que permite configurar parámetros manualmente por modelo o sincronizarlos en bloque desde `datos.properties`.

## Estructura del Proyecto

```text
SistemaMultiagente/
├── lib/
│   └── jade.jar
├── src/sma/
│   ├── MainContainer.java
│   ├── AgenteDecisor.java
│   ├── AgentePredictivo.java
│   ├── AgenteEstocastico.java
│   ├── DashboardDecisor.java
│   └── TemaUI.java
├── datos.properties
└── README.md

Ejecución
Asegúrate de tener jade.jar referenciado en el Classpath del proyecto.

Ejecuta el método main de la clase MainContainer.java.

En la ventana SMA Simulation Studio, selecciona el modelo deseado en la barra lateral o presiona Cargar datos.properties para poblar los 4 escenarios automáticamente.

Haz clic en Ejecutar Simulación para enviar el mensaje ACL y visualizar el reporte técnico del agente especialista.

Presiona Salir para apagar limpiamente la plataforma JADE y liberar el puerto.