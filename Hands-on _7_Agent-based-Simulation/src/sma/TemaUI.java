import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public final class TemaUI {

    private TemaUI() {}

    // --- PALETA REALISTA: SOFTWARE DE INGENIERÍA / ENTERPRISE LIGHT ---
    public static final Color BG_APP         = new Color(243, 244, 246); // #F3F4F6
    public static final Color BG_SIDEBAR     = new Color(233, 236, 240); // #E9ECF0
    public static final Color BG_CARD        = new Color(255, 255, 255); // #FFFFFF
    public static final Color BG_INPUT       = new Color(249, 250, 251); // #F9FAFB
    public static final Color BORDER_SUBTLE  = new Color(209, 213, 219); // #D1D5DB
    public static final Color ACCENT_TEAL    = new Color(15, 118, 110);  // #0F766E
    public static final Color ACCENT_TEAL_HV = new Color(17, 94, 89);    // #115E59
    public static final Color ACCENT_INDIGO  = new Color(29, 78, 216);   // #1D4ED8
    public static final Color ACCENT_IND_HV  = new Color(30, 64, 175);   // #1E40AF
    public static final Color BTN_NEUTRAL    = new Color(229, 231, 235); // #E5E7EB
    public static final Color BTN_NEUTRAL_HV = new Color(209, 213, 219); // #D1D5DB
    public static final Color BTN_DANGER     = new Color(185, 28, 28);   // #B91C1C
    public static final Color BTN_DANGER_HV  = new Color(153, 27, 27);   // #991B1B
    public static final Color TEXT_PRIMARY   = new Color(17, 24, 39);    // #111827
    public static final Color TEXT_SECONDARY = new Color(75, 85, 99);    // #4B5563

    // --- TIPOGRAFÍAS ---
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_LABEL      = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_INPUT      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_NAV        = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_MONO       = new Font("Consolas", Font.PLAIN, 13);

    // --- PANEL CON ESQUINAS REDONDEADAS ---
    public static class RoundPanel extends JPanel {
        private final int radius;
        private final Color bgColor;
        private final Color borderColor;

        public RoundPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // --- CAMPO DE TEXTO CON FOCO ILUMINADO ---
    public static class RoundTextField extends JTextField {
        private final Color focusColor;
        private boolean focused = false;

        public RoundTextField(String text, Color focusColor) {
            super(text, 24);
            this.focusColor = focusColor;
            setOpaque(false);
            setFont(FONT_INPUT);
            setForeground(TEXT_PRIMARY);
            setCaretColor(focusColor);
            setBorder(new EmptyBorder(8, 12, 8, 12));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BG_INPUT);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

            g2.setColor(focused ? focusColor : BORDER_SUBTLE);
            g2.setStroke(new BasicStroke(focused ? 1.8f : 1.0f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // --- BOTÓN DE ACCIÓN CON HOVER ---
    public static class RoundButton extends JButton {
        private Color baseColor;
        private Color hoverColor;
        private boolean hovered = false;

        public RoundButton(String text, Color baseColor, Color hoverColor, Color textColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(textColor);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 18, 9, 18));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setColors(Color baseColor, Color hoverColor) {
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? hoverColor : baseColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // --- BOTÓN DE NAVEGACIÓN LATERAL CON ICONO VECTORIAL ---
    public static class NavButton extends JButton {
        private final String titulo;
        private final String subtitulo;
        private final int tipoIcono;
        private boolean activo = false;
        private boolean hovered = false;

        public NavButton(String titulo, String subtitulo, int tipoIcono) {
            this.titulo = titulo;
            this.subtitulo = subtitulo;
            this.tipoIcono = tipoIcono;

            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(220, 52));
            setPreferredSize(new Dimension(220, 52));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setActivo(boolean activo) {
            this.activo = activo;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color acento = (tipoIcono == 0) ? ACCENT_TEAL : ACCENT_INDIGO;

            if (activo) {
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(acento);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.fillRoundRect(4, 11, 4, getHeight() - 22, 4, 4);
            } else if (hovered) {
                g2.setColor(new Color(222, 226, 232));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }

            g2.setColor(activo ? acento : TEXT_SECONDARY);
            g2.setStroke(new BasicStroke(1.8f));
            int ix = 16, iy = 18;
            if (tipoIcono == 0) {
                g2.drawLine(ix, iy + 14, ix, iy + 6);
                g2.drawLine(ix + 5, iy + 14, ix + 5, iy + 2);
                g2.drawLine(ix + 10, iy + 14, ix + 10, iy + 8);
                g2.drawLine(ix + 15, iy + 14, ix + 15, iy + 4);
            } else if (tipoIcono == 1) {
                g2.drawLine(ix, iy + 14, ix + 15, iy + 2);
                g2.fillOval(ix + 2, iy + 8, 4, 4);
                g2.fillOval(ix + 10, iy + 3, 4, 4);
            } else if (tipoIcono == 2) {
                g2.drawLine(ix, iy + 14, ix + 14, iy + 4);
                g2.drawLine(ix + 2, iy + 10, ix + 16, iy);
            } else {
                g2.drawArc(ix, iy + 2, 16, 16, 0, 180);
            }

            g2.setFont(FONT_NAV);
            g2.setColor(activo ? TEXT_PRIMARY : new Color(55, 65, 81));
            g2.drawString(titulo, 40, 23);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(TEXT_SECONDARY);
            g2.drawString(subtitulo, 40, 39);

            g2.dispose();
        }
    }
}