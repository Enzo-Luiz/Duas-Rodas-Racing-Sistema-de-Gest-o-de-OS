package br.com.oficina.util;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Tema visual do sistema: escuro, com bordas retas e paleta Duas Rodas Racing.
 */
public final class Tema {

    public static final Color FUNDO = new Color(14, 15, 18);
    public static final Color CAMPO = new Color(24, 26, 30);
    public static final Color LINHA = new Color(62, 66, 74);
    public static final Color TEXTO = new Color(232, 234, 237);
    public static final Color TEXTO_SUAVE = new Color(150, 156, 166);
    public static final Color VERMELHO = IconHelper.COR_VERMELHO;

    private Tema() {
    }

    // ------------------------------------------------------------------
    // INSTALACAO DO LOOK AND FEEL
    // ------------------------------------------------------------------

    public static void instalar() {
        try {
            MetalLookAndFeel.setCurrentTheme(new TemaMetal());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ignored) {
        }

        UIManager.put("ButtonUI", "br.com.oficina.util.BotaoPlanoUI");

        Border campo = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINHA), BorderFactory.createEmptyBorder(4, 7, 4, 7));
        UIManager.put("TextField.border", campo);
        UIManager.put("PasswordField.border", campo);
        UIManager.put("FormattedTextField.border", campo);
        UIManager.put("TextArea.border", BorderFactory.createEmptyBorder(4, 6, 4, 6));
        UIManager.put("TextField.caretForeground", VERMELHO);
        UIManager.put("TextArea.caretForeground", VERMELHO);
        UIManager.put("PasswordField.caretForeground", VERMELHO);
        UIManager.put("TextField.selectionBackground", VERMELHO);
        UIManager.put("TextArea.selectionBackground", VERMELHO);
        UIManager.put("TextField.selectionForeground", Color.WHITE);
        UIManager.put("TextArea.selectionForeground", Color.WHITE);
        UIManager.put("TextField.background", CAMPO);
        UIManager.put("TextArea.background", CAMPO);
        UIManager.put("PasswordField.background", CAMPO);
        UIManager.put("TextField.foreground", TEXTO);
        UIManager.put("TextArea.foreground", TEXTO);

        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(LINHA));
        UIManager.put("ScrollPane.background", FUNDO);
        UIManager.put("Viewport.background", CAMPO);

        UIManager.put("Table.background", CAMPO);
        UIManager.put("Table.foreground", TEXTO);
        UIManager.put("Table.gridColor", new Color(44, 47, 54));
        UIManager.put("Table.selectionBackground", VERMELHO);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("TableHeader.background", new Color(34, 37, 43));
        UIManager.put("TableHeader.foreground", Color.WHITE);
        UIManager.put("TableHeader.cellBorder", BorderFactory.createMatteBorder(0, 0, 2, 0, VERMELHO));

        UIManager.put("ComboBox.background", CAMPO);
        UIManager.put("ComboBox.foreground", TEXTO);
        UIManager.put("ComboBox.selectionBackground", VERMELHO);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("ComboBox.buttonBackground", new Color(38, 41, 47));
        UIManager.put("ComboBox.disabledBackground", CAMPO);
        UIManager.put("TabbedPane.unselectedBackground", new Color(30, 32, 37));
        UIManager.put("TabbedPane.selected", new Color(22, 24, 28));
        UIManager.put("TabbedPane.tabAreaBackground", new Color(12, 13, 16));
        UIManager.put("TabbedPane.contentAreaColor", new Color(12, 13, 16));
        UIManager.put("TabbedPane.light", LINHA);
        UIManager.put("TabbedPane.highlight", LINHA);
        UIManager.put("TabbedPane.shadow", LINHA);
        UIManager.put("TabbedPane.darkShadow", LINHA);
        UIManager.put("TabbedPane.focus", VERMELHO);
        UIManager.put("List.background", CAMPO);
        UIManager.put("List.foreground", TEXTO);
        UIManager.put("List.selectionBackground", VERMELHO);
        UIManager.put("List.selectionForeground", Color.WHITE);

        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("ToolTip.background", new Color(34, 37, 43));
        UIManager.put("ToolTip.foreground", TEXTO);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(LINHA));
    }

    // Tema Metal customizado para tons escuros e destaque vermelho
    private static class TemaMetal extends DefaultMetalTheme {
        private final ColorUIResource p1 = new ColorUIResource(150, 30, 24);
        private final ColorUIResource p2 = new ColorUIResource(190, 34, 26);
        private final ColorUIResource p3 = new ColorUIResource(218, 37, 28);
        private final ColorUIResource s1 = new ColorUIResource(82, 87, 96);
        private final ColorUIResource s2 = new ColorUIResource(112, 118, 128);
        private final ColorUIResource s3 = new ColorUIResource(20, 22, 26);
        private final ColorUIResource branco = new ColorUIResource(24, 26, 30);   // fundo de campos/tabelas
        private final ColorUIResource preto = new ColorUIResource(232, 234, 237); // texto
        private final FontUIResource fonte = new FontUIResource("Segoe UI", Font.PLAIN, 13);
        private final FontUIResource fonteNegrito = new FontUIResource("Segoe UI", Font.BOLD, 13);

        @Override public String getName() { return "Racing"; }
        @Override protected ColorUIResource getPrimary1() { return p1; }
        @Override protected ColorUIResource getPrimary2() { return p2; }
        @Override protected ColorUIResource getPrimary3() { return p3; }
        @Override protected ColorUIResource getSecondary1() { return s1; }
        @Override protected ColorUIResource getSecondary2() { return s2; }
        @Override protected ColorUIResource getSecondary3() { return s3; }
        @Override protected ColorUIResource getWhite() { return branco; }
        @Override protected ColorUIResource getBlack() { return preto; }

        @Override public FontUIResource getControlTextFont() { return fonte; }
        @Override public FontUIResource getSystemTextFont() { return fonte; }
        @Override public FontUIResource getUserTextFont() { return fonte; }
        @Override public FontUIResource getMenuTextFont() { return fonte; }
        @Override public FontUIResource getWindowTitleFont() { return fonteNegrito; }
        @Override public FontUIResource getSubTextFont() { return fonte; }
    }

    // ------------------------------------------------------------------
    // ESTILIZACAO DAS TELAS INTERNAS
    // ------------------------------------------------------------------

    // Aplica estilizacao padrao aos componentes visuais da tela
    public static void estilizar(Container raiz) {
        if (raiz instanceof RootPaneContainer) {
            Container cp = ((RootPaneContainer) raiz).getContentPane();
            if (cp instanceof JComponent) {
                ((JComponent) cp).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            }
        }
        for (Component c : raiz.getComponents()) {
            if (c instanceof FundoMoto) {
                // mantem opaco: e o fundo
            } else if (c instanceof JPanel) {
                JPanel p = (JPanel) c;
                if (!Boolean.TRUE.equals(p.getClientProperty("tema.manter"))) {
                    p.setOpaque(false);
                }
                Border b = p.getBorder();
                if (b instanceof TitledBorder) {
                    p.setBorder(new BordaPainel(((TitledBorder) b).getTitle()));
                }
            } else if (c instanceof JTable) {
                estilizarTabela((JTable) c);
            } else if (c instanceof JComboBox) {
                ((JComboBox<?>) c).setRenderer(new ItemCombo());
            } else if (c instanceof JTabbedPane) {
                ((JTabbedPane) c).setOpaque(false);
            } else if (c instanceof JTextArea) {
                JTextArea t = (JTextArea) c;
                t.setBackground(CAMPO);
                t.setForeground(TEXTO);
            }
            if (c instanceof Container) {
                estilizar((Container) c);
            }
        }
    }

    private static void estilizarTabela(JTable t) {
        t.setRowHeight(28);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setGridColor(new Color(44, 47, 54));
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setFont(t.getTableHeader().getFont().deriveFont(Font.BOLD));
        t.setDefaultRenderer(Object.class, new LinhaZebrada());
    }

    // Renderizador customizado para o JComboBox
    @SuppressWarnings("rawtypes")
    private static class ItemCombo extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList list, Object value, int index, boolean sel, boolean foco) {
            super.getListCellRendererComponent(list, value, index, sel, false);
            setBorder(BorderFactory.createEmptyBorder(3, 7, 3, 7));
            if (index < 0) {
                setBackground(new Color(38, 41, 47));
                setForeground(TEXTO);
            } else if (sel) {
                setBackground(VERMELHO);
                setForeground(Color.WHITE);
            } else {
                setBackground(CAMPO);
                setForeground(TEXTO);
            }
            return this;
        }
    }

    // Renderizador com efeito zebrado para JTable
    private static class LinhaZebrada extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel, boolean foco,
                                                       int linha, int coluna) {
            super.getTableCellRendererComponent(table, value, sel, false, linha, coluna);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (sel) {
                setBackground(VERMELHO);
                setForeground(Color.WHITE);
            } else {
                setBackground(linha % 2 == 0 ? new Color(22, 24, 28) : new Color(29, 31, 36));
                setForeground(TEXTO);
            }
            return this;
        }
    }

    // Borda customizada reta com titulo e filete superior
    public static class BordaPainel extends AbstractBorder {
        private final String titulo;

        public BordaPainel(String titulo) {
            this.titulo = titulo == null ? "" : titulo;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(titulo.isEmpty() ? 12 : 38, 14, 14, 14);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets i) {
            Insets n = getBorderInsets(c);
            i.set(n.top, n.left, n.bottom, n.right);
            return i;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(new Color(10, 11, 13, 185));
            g2.fillRect(x, y, w, h);
            g2.setColor(LINHA);
            g2.drawRect(x, y, w - 1, h - 1);
            if (!titulo.isEmpty()) {
                g2.setColor(new Color(0, 0, 0, 110));
                g2.fillRect(x + 1, y + 1, w - 2, 28);
                g2.setColor(VERMELHO);
                g2.fillRect(x + 1, y + 1, 4, 28);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(titulo.toUpperCase(), x + 16, y + 1 + (28 + fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }
    }
}
