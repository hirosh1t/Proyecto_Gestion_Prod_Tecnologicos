package app.ui.components;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

public final class Atajos {

    private Atajos() {
    }

    public static void nuevo(JComponent ambito, Runnable accion) {
        registrar(ambito, "nuevo", KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), accion);
    }

    public static void buscar(JComponent ambito, JComponent campo) {
        registrar(ambito, "buscar", KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK),
                campo::requestFocusInWindow);
    }

    public static void escape(JComponent ambito, Runnable accion) {
        registrar(ambito, "escape", KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), accion);
    }

    private static void registrar(JComponent ambito, String nombre, KeyStroke tecla, Runnable accion) {
        ambito.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(tecla, nombre);
        ambito.getActionMap().put(nombre, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                accion.run();
            }
        });
    }
}
