package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/*
 Classe utilitária responsável pela identidade visual e personalização do sistema:
 Centraliza a paleta de cores, tipografia e customização de componentes Swing
 */
public class Estilos {

    // Paleta de cores
    public static final Color BG = new Color(248, 249, 251);
    public static final Color PANEL_BG = Color.WHITE;
    public static final Color BORDER_COLOR = new Color(220, 224, 232);
    public static final Color BORDER_ERROR = new Color(0xF75B5D);
    public static final Color TEXT_PRIMARY = new Color(20, 25, 40);
    public static final Color TEXT_MUTED = new Color(160, 165, 180);
    public static final Color INPUT_BG = Color.WHITE;
    public static final Color ROW_ALT = new Color(245, 247, 251);
    public static final Color COLOR_GREEN = new Color(0x42BE72);
    public static final Color COLOR_BLUE = new Color(0x3080EE);
    public static final Color COLOR_RED = new Color(0xF75B5D);
    public static final Color BTN_NEUTRAL = new Color(230, 232, 236);

    // Definições de fontes que serão inicializadas dinamicamente
    public static Font FONT_REGULAR;
    public static Font FONT_BOLD;

    /*
    Tenta carregar a fonte 'Montserrat' remotamento, caso o usuário esteja sem internet ou ocorra um erro,
    aplica a fonte nativa 'Segoe UI' como fallback.
     */
    public static void carregarFontes() {
        try {
            Font base = Font.createFont(Font.TRUETYPE_FONT,
                    new java.net.URL("https://fonts.gstatic.com/s/montserrat/v26/" +
                            "JTUHjIg1_i6t8kCHKm4532VJOt5-QNFgpCtr6Hw5aXo.woff2").openStream());
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(base);
            FONT_REGULAR = base.deriveFont(Font.PLAIN, 13f);
            FONT_BOLD = base.deriveFont(Font.BOLD, 13f);
        } catch (Exception e) {
            FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
            FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
        }
    }

    // Botões
    public static JButton criarBotao(String texto, Color bgNormal, Color fgColor) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                // Ativa o Antialiasing para suavizar as bordas arredondadas
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                Color bg = bgNormal;
                // Altera dinamicamente o brilho do botão conforme a interação do usuário
                if (getModel().isPressed()) bg = bg.darker().darker();
                else if (getModel().isRollover()) bg = bg.brighter();
                g2.setColor(bg);

                // Desenha o fundo retangular com cantos arredondados
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };

        //Configuração das propriedades padrão do Swing para permitir a renderização customizada
        btn.setFont(FONT_BOLD);
        btn.setForeground(fgColor);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        // Ouvinte de eventos do mouse para forçar a atualização estética (repaint) nos estados interativos
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.repaint();
            }

            public void mouseExited(MouseEvent e) {
                btn.repaint();
            }

            public void mousePressed(MouseEvent e) {
                btn.repaint();
            }

            public void mouseReleased(MouseEvent e) {
                btn.repaint();
            }
        });
        return btn;
    }

    // Campos de texto
    public static JTextField criarCampoTexto(String placeholder) {
        JTextField campo = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Renderiza o placeholder em itálico caso o campo esteja vazio e sem foco do teclado
                if (getText().isEmpty() && !isFocusOwner() && !placeholder.isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    FontMetrics fm = g2.getFontMetrics();
                    // Cálculo para alinhar o texto verticalmente ao centro do componente
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, 14, y);
                    g2.dispose();
                }
            }
        };
        campo.setFont(FONT_REGULAR);
        campo.setForeground(TEXT_PRIMARY);
        campo.setBackground(INPUT_BG);
        campo.setCaretColor(TEXT_PRIMARY);
        // Aplica uma borda composta: o contorno arredondado + um padding interno para o texto não encostar na borda
        campo.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(8, BORDER_COLOR),
                BorderFactory.createEmptyBorder(4, 14, 4, 14)
        ));
        // Repinta o campo ao ganhar ou perder foco para atualizar o estado do placeholder
        campo.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                campo.repaint();
            }

            public void focusLost(FocusEvent e) {
                campo.repaint();
            }
        });
        return campo;
    }

    // Painel organizador contendo um rótulo de título de seção e uma linha divisória horizontal
    public static JPanel secaoLabel(String texto) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(TEXT_PRIMARY);
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_COLOR);
        row.add(lbl, BorderLayout.WEST);
        row.add(sep, BorderLayout.CENTER);
        return row;
    }

    // Borda customizada para desenhar contornos arredondados nos componentes
    public static class RoundBorder extends AbstractBorder {
        private final int radius;
        private final Color color;

        public RoundBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color != null ? color : c.getForeground());
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        public Insets getBorderInsets(Component c) {
            return new Insets(6, 6, 6, 6);
        }

        public Insets getBorderInsets(Component c, Insets i) {
            i.set(6, 6, 6, 6);
            return i;
        }
    }
}