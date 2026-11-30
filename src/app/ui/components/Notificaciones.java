package app.ui.components;

import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.BiConsumer;

public final class Notificaciones {

    private static final String PILA = "app.notificaciones";
    private static final int MARGEN = 20;
    private static final int SUPERIOR = 44;
    private static final int MAXIMO = 2;
    private static final int BREVE = 3500;
    private static final int EXTENSA = 6500;

    private Notificaciones() {
    }

    public static void exito(Component origen, String mensaje) {
        publicar(origen, mensaje, Aviso::exito, BREVE);
    }

    public static void error(Component origen, String mensaje) {
        publicar(origen, mensaje, Aviso::error, EXTENSA);
    }

    public static void informacion(Component origen, String mensaje) {
        publicar(origen, mensaje, Aviso::informacion, BREVE);
    }

    private static void publicar(Component origen, String mensaje, BiConsumer<Aviso, String> tipo, int duracion) {
        JRootPane raiz = SwingUtilities.getRootPane(origen);
        if (raiz == null) {
            return;
        }
        JPanel pila = pila(raiz);
        while (pila.getComponentCount() >= MAXIMO) {
            pila.remove(0);
        }
        Aviso aviso = new Aviso();
        tipo.accept(aviso, mensaje);
        aviso.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        aviso.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                retirar(raiz, pila, aviso);
            }
        });
        GridBagConstraints posicion = new GridBagConstraints();
        posicion.gridx = 0;
        posicion.fill = GridBagConstraints.HORIZONTAL;
        posicion.insets = new Insets(8, 0, 0, 0);
        pila.add(aviso, posicion);
        ubicar(raiz, pila);

        Timer espera = new Timer(duracion, event -> retirar(raiz, pila, aviso));
        espera.setRepeats(false);
        espera.start();
    }

    private static JPanel pila(JRootPane raiz) {
        if (raiz.getClientProperty(PILA) instanceof JPanel existente) {
            return existente;
        }
        JPanel pila = Paneles.transparente(new GridBagLayout());
        JLayeredPane capas = raiz.getLayeredPane();
        capas.add(pila, JLayeredPane.POPUP_LAYER);
        capas.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                ubicar(raiz, pila);
            }
        });
        raiz.putClientProperty(PILA, pila);
        return pila;
    }

    private static void retirar(JRootPane raiz, JPanel pila, Aviso aviso) {
        pila.remove(aviso);
        ubicar(raiz, pila);
    }

    private static void ubicar(JRootPane raiz, JPanel pila) {
        JLayeredPane capas = raiz.getLayeredPane();
        Dimension tamano = pila.getPreferredSize();
        pila.setBounds(capas.getWidth() - tamano.width - MARGEN, SUPERIOR, tamano.width, tamano.height);
        pila.revalidate();
        capas.repaint();
    }
}
