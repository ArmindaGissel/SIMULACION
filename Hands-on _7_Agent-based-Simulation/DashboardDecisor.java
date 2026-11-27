import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class DashboardDecisor {

    // Interfaz desacoplada para comunicarse con AgenteDecisor
    public interface AccionesListener {
        void onEjecutarSolicitud(String payload);
        void onCerrarPlataforma();
    }

    private final AccionesListener listener;
    private JFrame ventanaPrincipal;
    private JPanel panelTarjetas;
    private CardLayout cardLayout;
    private int modeloSeleccionado = 0;

    private final List<TemaUI.NavButton> botonesNavegacion = new ArrayList<>();
    private JLabel lblAgenteBadge;
    private JLabel lblTituloTarjeta;
    private JLabel lblDescTarjeta;
    private TemaUI.RoundButton btnEjecutar;

    // Campos de entrada
    private TemaUI.RoundTextField txtN, txtA, txtB, txtTMax;
    private TemaUI.RoundTextField txtSlrX, txtSlrY;
    private TemaUI.RoundTextField txtMlrX1, txtMlrX2, txtMlrY;
    private TemaUI.RoundTextField txtPrX, txtPrY, txtPrGrado;

    public DashboardDecisor(AccionesListener listener) {
        this.listener = listener;
        inicializarUI();
    }

    private void inicializarUI() {
        ventanaPrincipal = new JFrame("SMA Simulation Studio — Coordinador Multiagente (Hands-on 7)");
        ventanaPrincipal.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        ventanaPrincipal.setAlwaysOnTop(true);
        ventanaPrincipal.getContentPane().setBackground(TemaUI.BG_APP);
        ventanaPrincipal.setLayout(new BorderLayout(0, 0));

        // --- SIDEBAR IZQUIERDO ---
        JPanel sidebar = new JPanel();
        sidebar.setBackground(TemaUI.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(250, 440));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, TemaUI.BORDER_SUBTLE),
                new EmptyBorder(20, 16, 20, 16)
        ));

        JLabel lblBrand = new JLabel("SMA STUDIO");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBrand.setForeground(TemaUI.ACCENT_TEAL);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblBrandSub = new JLabel("Arquitectura JADE · Sin DF");
        lblBrandSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblBrandSub.setForeground(TemaUI.TEXT_SECONDARY);
        lblBrandSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblBrand);
        sidebar.add(Box.createVerticalStrut(2));
        sidebar.add(lblBrandSub);
        sidebar.add(Box.createVerticalStrut(22));

        JLabel lblSeccion = new JLabel("MODELOS DISPONIBLES");
        lblSeccion.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblSeccion.setForeground(TemaUI.TEXT_SECONDARY);
        lblSeccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblSeccion);
        sidebar.add(Box.createVerticalStrut(10));

        String[] titulosNav = {
            "Transformada Inversa",
            "Regresión Lineal (SLR)",
            "Regresión Múltiple (MLR)",
            "Polinomial (Grado 2)"
        };
        String[] subtitulosNav = {
            "Simulación Estocástica SLA",
            "Ajuste lineal 1 variable",
            "Ajuste lineal 2 variables",
            "Curva cuadrática · Pivoteo"
        };

        for (int i = 0; i < titulosNav.length; i++) {
            final int indice = i;
            TemaUI.NavButton btnNav = new TemaUI.NavButton(titulosNav[i], subtitulosNav[i], i);
            btnNav.addActionListener(e -> seleccionarModelo(indice));
            botonesNavegacion.add(btnNav);
            sidebar.add(btnNav);
            sidebar.add(Box.createVerticalStrut(8));
        }

        sidebar.add(Box.createVerticalGlue());

        // Badge inferior de agente destino
        TemaUI.RoundPanel cardDestino = new TemaUI.RoundPanel(12, TemaUI.BG_CARD, TemaUI.BORDER_SUBTLE);
        cardDestino.setLayout(new BorderLayout(4, 4));
        cardDestino.setBorder(new EmptyBorder(10, 12, 10, 12));
        cardDestino.setMaximumSize(new Dimension(220, 66));
        cardDestino.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDestTitle = new JLabel("AGENTE DESTINO (ACL)");
        lblDestTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblDestTitle.setForeground(TemaUI.TEXT_SECONDARY);

        lblAgenteBadge = new JLabel("● ESTOCASTICO");
        lblAgenteBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAgenteBadge.setForeground(TemaUI.ACCENT_TEAL);

        cardDestino.add(lblDestTitle, BorderLayout.NORTH);
        cardDestino.add(lblAgenteBadge, BorderLayout.CENTER);
        sidebar.add(cardDestino);

        ventanaPrincipal.add(sidebar, BorderLayout.WEST);

        // --- ÁREA CENTRAL ---
        JPanel areaCentral = new JPanel(new BorderLayout(16, 16));
        areaCentral.setBackground(TemaUI.BG_APP);
        areaCentral.setBorder(new EmptyBorder(22, 24, 20, 24));

        JPanel headerCentral = new JPanel(new BorderLayout(4, 4));
        headerCentral.setOpaque(false);

        lblTituloTarjeta = new JLabel();
        lblTituloTarjeta.setFont(TemaUI.FONT_TITLE);
        lblTituloTarjeta.setForeground(TemaUI.TEXT_PRIMARY);

        lblDescTarjeta = new JLabel();
        lblDescTarjeta.setFont(TemaUI.FONT_SUBTITLE);
        lblDescTarjeta.setForeground(TemaUI.TEXT_SECONDARY);

        headerCentral.add(lblTituloTarjeta, BorderLayout.NORTH);
        headerCentral.add(lblDescTarjeta, BorderLayout.CENTER);
        areaCentral.add(headerCentral, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        panelTarjetas = new JPanel(cardLayout);
        panelTarjetas.setOpaque(false);

        panelTarjetas.add(crearTarjetaTransformadaInversa(), "CARD_0");
        panelTarjetas.add(crearTarjetaSLR(), "CARD_1");
        panelTarjetas.add(crearTarjetaMLR(), "CARD_2");
        panelTarjetas.add(crearTarjetaPolinomial(), "CARD_3");

        areaCentral.add(panelTarjetas, BorderLayout.CENTER);

        // Botones inferiores
        JPanel barraAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        barraAcciones.setOpaque(false);

        TemaUI.RoundButton btnCargar = new TemaUI.RoundButton(
                "Cargar datos.properties", TemaUI.BTN_NEUTRAL, TemaUI.BTN_NEUTRAL_HV, TemaUI.TEXT_PRIMARY);
        btnEjecutar = new TemaUI.RoundButton(
                "Ejecutar Simulación", TemaUI.ACCENT_TEAL, TemaUI.ACCENT_TEAL_HV, Color.WHITE);
        TemaUI.RoundButton btnSalir = new TemaUI.RoundButton(
                "Salir", TemaUI.BTN_DANGER, TemaUI.BTN_DANGER_HV, Color.WHITE);

        btnCargar.addActionListener(e -> cargarDesdeArchivo());
        btnEjecutar.addActionListener(e -> enviarFormulario());
        btnSalir.addActionListener(e -> {
            ventanaPrincipal.dispose();
            listener.onCerrarPlataforma();
        });

        barraAcciones.add(btnCargar);
        barraAcciones.add(btnEjecutar);
        barraAcciones.add(btnSalir);
        areaCentral.add(barraAcciones, BorderLayout.SOUTH);

        ventanaPrincipal.add(areaCentral, BorderLayout.CENTER);

        seleccionarModelo(0);
        ventanaPrincipal.setSize(800, 450);
        ventanaPrincipal.setMinimumSize(new Dimension(760, 420));
        ventanaPrincipal.setLocationRelativeTo(null);
        ventanaPrincipal.setVisible(true);
    }

    private void seleccionarModelo(int idx) {
        modeloSeleccionado = idx;
        cardLayout.show(panelTarjetas, "CARD_" + idx);

        for (int i = 0; i < botonesNavegacion.size(); i++) {
            botonesNavegacion.get(i).setActivo(i == idx);
        }

        if (idx == 0) {
            lblTituloTarjeta.setText("Transformada Inversa (Simulación SLA)");
            lblDescTarjeta.setText("Generación de variables aleatorias X = a + (b - a)·U y auditoría de cumplimiento SLA.");
            lblAgenteBadge.setText("● ESTOCASTICO");
            lblAgenteBadge.setForeground(TemaUI.ACCENT_TEAL);
            btnEjecutar.setColors(TemaUI.ACCENT_TEAL, TemaUI.ACCENT_TEAL_HV);
        } else {
            if (idx == 1) {
                lblTituloTarjeta.setText("Regresión Lineal Simple (SLR)");
                lblDescTarjeta.setText("Estimación por Mínimos Cuadrados Ordinarios (ŷ = β₀ + β₁·X) y proyección a 5 pasos.");
            } else if (idx == 2) {
                lblTituloTarjeta.setText("Regresión Lineal Múltiple (MLR)");
                lblDescTarjeta.setText("Modelo multivariable (ŷ = β₀ + β₁·X₁ + β₂·X₂) resuelto con pivoteo parcial.");
            } else if (idx == 3) {
                lblTituloTarjeta.setText("Regresión Polinomial (Grado 2)");
                lblDescTarjeta.setText("Ajuste curvilíneo de grado n (ŷ = β₀ + β₁·X + β₂·X²) mediante matriz de Vandermonde.");
            }
            lblAgenteBadge.setText("● PREDICTIVO");
            lblAgenteBadge.setForeground(TemaUI.ACCENT_INDIGO);
            btnEjecutar.setColors(TemaUI.ACCENT_INDIGO, TemaUI.ACCENT_IND_HV);
        }
    }

    // --- TARJETAS DE FORMULARIO ---
    private JPanel crearTarjetaTransformadaInversa() {
        TemaUI.RoundPanel card = new TemaUI.RoundPanel(14, TemaUI.BG_CARD, TemaUI.BORDER_SUBTLE);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        txtN = new TemaUI.RoundTextField("200", TemaUI.ACCENT_TEAL);
        txtA = new TemaUI.RoundTextField("2.0", TemaUI.ACCENT_TEAL);
        txtB = new TemaUI.RoundTextField("8.0", TemaUI.ACCENT_TEAL);
        txtTMax = new TemaUI.RoundTextField("6.0", TemaUI.ACCENT_TEAL);

        agregarFilaCampo(card, 0, "Número de ensayos (N):", txtN);
        agregarFilaCampo(card, 1, "Cota mínima (a):", txtA);
        agregarFilaCampo(card, 2, "Cota máxima (b):", txtB);
        agregarFilaCampo(card, 3, "Umbral SLA (T_max):", txtTMax);
        return card;
    }

    private JPanel crearTarjetaSLR() {
        TemaUI.RoundPanel card = new TemaUI.RoundPanel(14, TemaUI.BG_CARD, TemaUI.BORDER_SUBTLE);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        txtSlrX = new TemaUI.RoundTextField("1, 2, 3, 4, 5", TemaUI.ACCENT_INDIGO);
        txtSlrY = new TemaUI.RoundTextField("2.1, 3.9, 6.2, 8.0, 10.1", TemaUI.ACCENT_INDIGO);

        agregarFilaCampo(card, 0, "Vector independiente (X):", txtSlrX);
        agregarFilaCampo(card, 1, "Vector dependiente (Y):", txtSlrY);
        return card;
    }

    private JPanel crearTarjetaMLR() {
        TemaUI.RoundPanel card = new TemaUI.RoundPanel(14, TemaUI.BG_CARD, TemaUI.BORDER_SUBTLE);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        txtMlrX1 = new TemaUI.RoundTextField("1, 2, 3, 4, 5", TemaUI.ACCENT_INDIGO);
        txtMlrX2 = new TemaUI.RoundTextField("10, 15, 12, 25, 18", TemaUI.ACCENT_INDIGO);
        txtMlrY  = new TemaUI.RoundTextField("15, 22, 21, 36, 31", TemaUI.ACCENT_INDIGO);

        agregarFilaCampo(card, 0, "Variable independiente (X1):", txtMlrX1);
        agregarFilaCampo(card, 1, "Variable independiente (X2):", txtMlrX2);
        agregarFilaCampo(card, 2, "Variable dependiente (Y):", txtMlrY);
        return card;
    }

    private JPanel crearTarjetaPolinomial() {
        TemaUI.RoundPanel card = new TemaUI.RoundPanel(14, TemaUI.BG_CARD, TemaUI.BORDER_SUBTLE);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        txtPrX     = new TemaUI.RoundTextField("1, 2, 3, 4, 5", TemaUI.ACCENT_INDIGO);
        txtPrY     = new TemaUI.RoundTextField("2.1, 8.0, 18.2, 31.9, 50.1", TemaUI.ACCENT_INDIGO);
        txtPrGrado = new TemaUI.RoundTextField("2", TemaUI.ACCENT_INDIGO);

        agregarFilaCampo(card, 0, "Vector independiente (X):", txtPrX);
        agregarFilaCampo(card, 1, "Vector dependiente (Y):", txtPrY);
        agregarFilaCampo(card, 2, "Grado del polinomio:", txtPrGrado);
        return card;
    }

    private void agregarFilaCampo(JPanel panel, int fila, String etiqueta, JTextField campo) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(TemaUI.FONT_LABEL);
        lbl.setForeground(TemaUI.TEXT_PRIMARY);

        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0.0;
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(campo, gbc);
    }

    private void enviarFormulario() {
        String payload = "";
        if (modeloSeleccionado == 0) {
            String n = txtN.getText().trim(), a = txtA.getText().trim(),
                   b = txtB.getText().trim(), tMax = txtTMax.getText().trim();
            if (n.isEmpty() || a.isEmpty() || b.isEmpty() || tMax.isEmpty()) {
                mostrarAviso("Campos Incompletos", "Complete N, a, b y T_max.", TemaUI.BTN_DANGER);
                return;
            }
            payload = String.format("N=%s; a=%s; b=%s; T_max=%s", n, a, b, tMax);
        } else if (modeloSeleccionado == 1) {
            String x = txtSlrX.getText().trim(), y = txtSlrY.getText().trim();
            if (x.isEmpty() || y.isEmpty()) {
                mostrarAviso("Campos Incompletos", "Complete X e Y para SLR.", TemaUI.BTN_DANGER);
                return;
            }
            payload = String.format("X=%s; Y=%s", x, y);
        } else if (modeloSeleccionado == 2) {
            String x1 = txtMlrX1.getText().trim(), x2 = txtMlrX2.getText().trim(), y = txtMlrY.getText().trim();
            if (x1.isEmpty() || x2.isEmpty() || y.isEmpty()) {
                mostrarAviso("Campos Incompletos", "Complete X1, X2 e Y para MLR.", TemaUI.BTN_DANGER);
                return;
            }
            payload = String.format("X1=%s; X2=%s; Y=%s", x1, x2, y);
        } else if (modeloSeleccionado == 3) {
            String x = txtPrX.getText().trim(), y = txtPrY.getText().trim(), grado = txtPrGrado.getText().trim();
            if (x.isEmpty() || y.isEmpty() || grado.isEmpty()) {
                mostrarAviso("Campos Incompletos", "Complete X, Y y Grado.", TemaUI.BTN_DANGER);
                return;
            }
            payload = String.format("X=%s; Y=%s; grado=%s", x, y, grado);
        }

        listener.onEjecutarSolicitud(payload);
    }

    private void cargarDesdeArchivo() {
        Path ruta = Paths.get("datos.properties");
        if (!Files.exists(ruta)) {
            mostrarAviso("Archivo no encontrado", "No se encontró 'datos.properties' en:\n" + ruta.toAbsolutePath(), TemaUI.BTN_DANGER);
            return;
        }

        try (InputStream in = Files.newInputStream(ruta)) {
            Properties props = new Properties();
            props.load(in);

            boolean tienePrefijos = props.stringPropertyNames().stream()
                    .anyMatch(k -> k.startsWith("estocastico.") || k.startsWith("slr.")
                            || k.startsWith("mlr.") || k.startsWith("pr."));

            if (tienePrefijos) {
                if (props.containsKey("estocastico.N")) txtN.setText(props.getProperty("estocastico.N").trim());
                if (props.containsKey("estocastico.a")) txtA.setText(props.getProperty("estocastico.a").trim());
                if (props.containsKey("estocastico.b")) txtB.setText(props.getProperty("estocastico.b").trim());
                if (props.containsKey("estocastico.T_max")) txtTMax.setText(props.getProperty("estocastico.T_max").trim());

                if (props.containsKey("slr.X")) txtSlrX.setText(props.getProperty("slr.X").trim());
                if (props.containsKey("slr.Y")) txtSlrY.setText(props.getProperty("slr.Y").trim());

                if (props.containsKey("mlr.X1")) txtMlrX1.setText(props.getProperty("mlr.X1").trim());
                if (props.containsKey("mlr.X2")) txtMlrX2.setText(props.getProperty("mlr.X2").trim());
                if (props.containsKey("mlr.Y")) txtMlrY.setText(props.getProperty("mlr.Y").trim());

                if (props.containsKey("pr.X")) txtPrX.setText(props.getProperty("pr.X").trim());
                if (props.containsKey("pr.Y")) txtPrY.setText(props.getProperty("pr.Y").trim());
                if (props.containsKey("pr.grado")) txtPrGrado.setText(props.getProperty("pr.grado").trim());

                mostrarAviso(
                        "Parámetros Sincronizados",
                        "Se cargaron los datos de los 4 modelos desde 'datos.properties'.\nSeleccione cualquier modelo y presione 'Ejecutar Simulación'.",
                        TemaUI.ACCENT_TEAL
                );
            } else {
                List<String> paresValidos = new ArrayList<>();
                for (String clave : props.stringPropertyNames()) {
                    paresValidos.add(clave.trim() + "=" + props.getProperty(clave).trim());
                }
                if (paresValidos.isEmpty()) {
                    mostrarAviso("Archivo Vacío", "El archivo datos.properties no contiene pares clave=valor.", TemaUI.BTN_DANGER);
                    return;
                }
                listener.onEjecutarSolicitud(String.join("; ", paresValidos));
            }
        } catch (Exception e) {
            mostrarAviso("Error de Lectura", "No se pudo leer datos.properties: " + e.getMessage(), TemaUI.BTN_DANGER);
        }
    }

    // --- DIÁLOGOS DE REPORTE Y AVISO ---
    public void mostrarReporte(String remitente, String reporte) {
        JDialog dialogo = new JDialog(ventanaPrincipal, "Reporte del Especialista — " + remitente.toUpperCase(), true);
        dialogo.setAlwaysOnTop(true);
        dialogo.getContentPane().setBackground(TemaUI.BG_APP);
        dialogo.setLayout(new BorderLayout(12, 12));
        ((JPanel) dialogo.getContentPane()).setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel lblTitle = new JLabel("Resultado de Ejecución Multiagente");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(TemaUI.TEXT_PRIMARY);

        Color badgeColor = remitente.equalsIgnoreCase("estocastico") ? TemaUI.ACCENT_TEAL : TemaUI.ACCENT_INDIGO;
        Color badgeHover = remitente.equalsIgnoreCase("estocastico") ? TemaUI.ACCENT_TEAL_HV : TemaUI.ACCENT_IND_HV;

        JLabel lblBadge = new JLabel("  AGENTE: " + remitente.toUpperCase() + "  ");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBadge.setForeground(Color.WHITE);
        lblBadge.setOpaque(true);
        lblBadge.setBackground(badgeColor);
        lblBadge.setBorder(new EmptyBorder(4, 8, 4, 8));

        header.add(lblTitle, BorderLayout.WEST);
        header.add(lblBadge, BorderLayout.EAST);
        dialogo.add(header, BorderLayout.NORTH);

        JTextArea area = new JTextArea(reporte, 19, 72);
        area.setFont(TemaUI.FONT_MONO);
        area.setBackground(TemaUI.BG_CARD);
        area.setForeground(TemaUI.TEXT_PRIMARY);
        area.setCaretColor(badgeColor);
        area.setEditable(false);
        area.setBorder(new EmptyBorder(14, 16, 14, 16));
        area.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(TemaUI.BORDER_SUBTLE, 1));
        dialogo.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        TemaUI.RoundButton btnCerrar = new TemaUI.RoundButton("Aceptar y Continuar", badgeColor, badgeHover, Color.WHITE);
        btnCerrar.addActionListener(e -> dialogo.dispose());
        footer.add(btnCerrar);
        dialogo.add(footer, BorderLayout.SOUTH);

        dialogo.pack();
        dialogo.setLocationRelativeTo(ventanaPrincipal);
        dialogo.setVisible(true);
    }

    public void mostrarAviso(String titulo, String mensaje, Color colorAcento) {
        JDialog dialogo = new JDialog(ventanaPrincipal, titulo, true);
        dialogo.setAlwaysOnTop(true);
        dialogo.getContentPane().setBackground(TemaUI.BG_CARD);
        dialogo.setLayout(new BorderLayout(12, 12));
        ((JPanel) dialogo.getContentPane()).setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitulo.setForeground(colorAcento);

        JTextArea txtMsg = new JTextArea(mensaje);
        txtMsg.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtMsg.setForeground(TemaUI.TEXT_PRIMARY);
        txtMsg.setBackground(TemaUI.BG_CARD);
        txtMsg.setEditable(false);
        txtMsg.setLineWrap(true);
        txtMsg.setWrapStyleWord(true);
        txtMsg.setPreferredSize(new Dimension(380, 58));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        TemaUI.RoundButton btnOk = new TemaUI.RoundButton("Entendido", colorAcento, colorAcento.darker(), Color.WHITE);
        btnOk.addActionListener(e -> dialogo.dispose());
        footer.add(btnOk);

        dialogo.add(lblTitulo, BorderLayout.NORTH);
        dialogo.add(txtMsg, BorderLayout.CENTER);
        dialogo.add(footer, BorderLayout.SOUTH);

        dialogo.pack();
        dialogo.setLocationRelativeTo(ventanaPrincipal);
        dialogo.setVisible(true);
    }
}
