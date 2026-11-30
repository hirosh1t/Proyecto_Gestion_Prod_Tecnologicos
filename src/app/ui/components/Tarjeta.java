package app.ui.components;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

public class Tarjeta extends JPanel {

    private static final int RADIO = 14;

    public Tarjeta(LayoutManager distribucion) {
        super(distribucion);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D lienzo = (Graphics2D) graphics.create();
        lienzo.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        lienzo.setColor(UIManager.getColor("app.surface"));
        lienzo.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIO, RADIO);
        lienzo.setColor(UIManager.getColor("app.border"));
        lienzo.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIO, RADIO);
        lienzo.dispose();
        super.paintComponent(graphics);
    }
}
