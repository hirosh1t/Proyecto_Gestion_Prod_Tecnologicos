package app.ui.pages.catalogo;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

final class RejillaTarjetas extends JPanel implements Scrollable {

    private static final int ANCHO_MINIMO = 190;
    private static final int ANCHO_MAXIMO = 320;
    private static final int SEPARACION = 12;

    RejillaTarjetas() {
        setOpaque(false);
        setLayout(new Distribucion());
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                revalidate();
            }
        });
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return visible.height;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }

    private static final class Distribucion implements LayoutManager {

        @Override
        public void addLayoutComponent(String nombre, Component componente) {
        }

        @Override
        public void removeLayoutComponent(Component componente) {
        }

        @Override
        public Dimension preferredLayoutSize(Container contenedor) {
            int columnas = columnas(contenedor.getWidth());
            int filas = (contenedor.getComponentCount() + columnas - 1) / columnas;
            int alto = filas == 0 ? 0 : filas * altoTarjeta(contenedor) + (filas - 1) * SEPARACION;
            return new Dimension(ANCHO_MINIMO, alto);
        }

        @Override
        public Dimension minimumLayoutSize(Container contenedor) {
            return preferredLayoutSize(contenedor);
        }

        @Override
        public void layoutContainer(Container contenedor) {
            int columnas = columnas(contenedor.getWidth());
            int ancho = Math.min(ANCHO_MAXIMO,
                    (contenedor.getWidth() - (columnas - 1) * SEPARACION) / columnas);
            int alto = altoTarjeta(contenedor);
            for (int i = 0; i < contenedor.getComponentCount(); i++) {
                contenedor.getComponent(i).setBounds((i % columnas) * (ancho + SEPARACION),
                        (i / columnas) * (alto + SEPARACION), ancho, alto);
            }
        }

        private static int columnas(int ancho) {
            return Math.max(1, (ancho + SEPARACION) / (ANCHO_MINIMO + SEPARACION));
        }

        private static int altoTarjeta(Container contenedor) {
            int alto = 0;
            for (Component componente : contenedor.getComponents()) {
                alto = Math.max(alto, componente.getPreferredSize().height);
            }
            return alto;
        }
    }
}
