package app.ui.components;

import app.ui.theme.Estilos;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public final class Insignia extends JLabel {

    private Etiqueta etiqueta;

    public Insignia() {
        setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        Estilos.aplicar(this, "font: bold -2");
    }

    public Insignia(Etiqueta etiqueta) {
        this();
        mostrar(etiqueta);
    }

    public void mostrar(Etiqueta nueva) {
        etiqueta = nueva;
        setText(nueva.texto());
        repaint();
    }

    @Override
    public Color getForeground() {
        return etiqueta == null ? super.getForeground() : etiqueta.tono().texto();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        if (etiqueta != null) {
            Graphics2D lienzo = (Graphics2D) graphics.create();
            lienzo.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            lienzo.setColor(etiqueta.tono().fondo());
            lienzo.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            lienzo.dispose();
        }
        super.paintComponent(graphics);
    }
}
