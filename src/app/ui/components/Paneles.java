package app.ui.components;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;

public final class Paneles {

    private Paneles() {
    }

    public static JPanel transparente(LayoutManager distribucion) {
        JPanel panel = new JPanel(distribucion);
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel fila(JComponent... componentes) {
        JPanel fila = transparente(new GridBagLayout());
        for (int i = 0; i < componentes.length; i++) {
            GridBagConstraints posicion = new GridBagConstraints();
            posicion.gridx = i;
            posicion.insets = new Insets(0, i == 0 ? 0 : 8, 0, 0);
            fila.add(componentes[i], posicion);
        }
        return fila;
    }

    public static JPanel acciones(JComponent... componentes) {
        JPanel fila = transparente(new GridLayout(1, 0, 8, 0));
        for (JComponent componente : componentes) {
            fila.add(componente);
        }
        return fila;
    }

    public static JPanel columna(int separacion, JComponent... componentes) {
        JPanel columna = transparente(new GridBagLayout());
        for (int i = 0; i < componentes.length; i++) {
            GridBagConstraints posicion = new GridBagConstraints();
            posicion.gridx = 0;
            posicion.gridy = i;
            posicion.weightx = 1;
            posicion.fill = GridBagConstraints.HORIZONTAL;
            posicion.insets = new Insets(i == 0 ? 0 : separacion, 0, 0, 0);
            columna.add(componentes[i], posicion);
        }
        return columna;
    }

    public static JPanel extremos(JComponent izquierda, JComponent derecha) {
        JPanel linea = transparente(new BorderLayout(12, 0));
        if (izquierda != null) {
            linea.add(izquierda, BorderLayout.WEST);
        }
        if (derecha != null) {
            linea.add(derecha, BorderLayout.EAST);
        }
        return linea;
    }

    public static JPanel expandido(JComponent centro, JComponent derecha) {
        JPanel linea = transparente(new BorderLayout(12, 0));
        linea.add(centro, BorderLayout.CENTER);
        linea.add(derecha, BorderLayout.EAST);
        return linea;
    }
}
