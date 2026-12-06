package br.com.oficina.util;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;

/**
 * Estilo visual reto para os botoes da aplicacao.
 */
public class BotaoPlanoUI extends BasicButtonUI {

    private static final BotaoPlanoUI INSTANCIA = new BotaoPlanoUI();

    // Instancia singleton para o UIManager
    public static ComponentUI createUI(JComponent c) {
        return INSTANCIA;
    }

    @Override
    protected void installDefaults(AbstractButton b) {
        super.installDefaults(b);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        ButtonModel m = b.getModel();
        boolean primario = Boolean.TRUE.equals(b.getClientProperty("tema.primario"));

        Color fundo;
        Color borda;
        Color texto = Color.WHITE;
        if (!b.isEnabled()) {
            fundo = new Color(28, 30, 34);
            borda = new Color(48, 51, 58);
            texto = new Color(105, 110, 118);
        } else if (m.isPressed()) {
            fundo = IconHelper.COR_VERMELHO_HOVER;
            borda = IconHelper.COR_VERMELHO_HOVER;
        } else if (m.isRollover() || b.hasFocus() && !primario) {
            fundo = IconHelper.COR_VERMELHO;
            borda = IconHelper.COR_VERMELHO;
        } else if (primario) {
            fundo = new Color(190, 32, 24);
            borda = new Color(190, 32, 24);
        } else {
            fundo = new Color(38, 41, 47);
            borda = new Color(82, 87, 96);
            texto = new Color(228, 231, 235);
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(fundo);
        g2.fillRect(0, 0, c.getWidth(), c.getHeight());
        g2.setColor(borda);
        g2.drawRect(0, 0, c.getWidth() - 1, c.getHeight() - 1);
        g2.dispose();

        corTexto = texto;
        super.paint(g, c);
    }

    private Color corTexto = Color.WHITE;

    @Override
    protected void paintText(Graphics g, JComponent c, Rectangle textRect, String text) {
        AbstractButton b = (AbstractButton) c;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(b.getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(corTexto);
        javax.swing.plaf.basic.BasicGraphicsUtils.drawStringUnderlineCharAt(g2, text, b.getDisplayedMnemonicIndex(),
                textRect.x + getTextShiftOffset(), textRect.y + fm.getAscent() + getTextShiftOffset());
        g2.dispose();
    }

    @Override
    protected void paintFocus(Graphics g, AbstractButton b, Rectangle viewRect, Rectangle textRect, Rectangle iconRect) {
        // sem retangulo pontilhado de foco
    }
}
