# Sistema Multiagente (SMA) — Coordinación y Análisis Analítico (JADE)

Implementación de un Sistema Multiagente descentralizado desarrollado en **Java** sobre la plataforma **JADE**, orientado a la simulación estocástica y el análisis predictivo sin dependencia del *Directory Facilitator (DF)*.

## Arquitectura de Agentes

1. **`AgenteDecisor` (Coordinador / Interfaz Java2D):**
   - Orquesta la entrada de parámetros desde una interfaz gráfica de escritorio o desde `datos.properties`.
   - Infiere dinámicamente el dominio del problema a partir de la estructura de claves y enruta la petición punto a punto mediante `ACLMessage.REQUEST`.
2. **`AgenteEstocastico` (Especialista en Simulación):**
   - Ejecuta simulaciones Monte Carlo mediante el método de la **Transformada Inversa** ($X = a + (b - a)\cdot U$).
   - Realiza validación estadística de uniformidad (**Prueba Chi-cuadrada $\chi^2$**) y auditoría de cumplimiento de SLA ($T_{\max}$).
3. **`AgentePredictivo` (Especialista en Regresión):**
   - Resuelve modelos de **Regresión Lineal Simple (SLR)**, **Regresión Lineal Múltiple (MLR)** y **Regresión Polinomial (Grado 2)** mediante eliminación gaussiana con pivoteo parcial, calculando el coeficiente de determinación $R^2$ y proyecciones futuras.

## Requisitos y Ejecución

- **JDK:** Java 17 o superior.
- **Librería:** `jade.jar` (JADE Framework) agregada al *Classpath* del proyecto.
- **Clase Principal:** Ejecutar `sma.MainContainer` para iniciar el contenedor principal y desplegar los 3 agentes.
