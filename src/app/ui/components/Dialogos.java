package app.ui.components;

import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.Component;
import java.util.concurrent.atomic.AtomicBoolean;

public final class Dialogos {

    private static final int ANCHO_TEXTO = 280;

    private Dialogos() {
    }

    public static boolean confirmar(Component origen, String titulo, String mensaje, String accion) {
        AtomicBoolean aceptado = new AtomicBoolean();
        JButton cancelar = new JButton("Cancelar");
        JButton aceptar = Botones.peligro(accion);
        Dialogo dialogo = new Dialogo(origen, titulo, new JLabel(Textos.ajustado(mensaje, ANCHO_TEXTO)),
                cancelar, aceptar);
        cancelar.addActionListener(event -> dialogo.dispose());
        aceptar.addActionListener(event -> {
            aceptado.set(true);
            dialogo.dispose();
        });
        dialogo.getRootPane().setDefaultButton(cancelar);
        dialogo.abrir();
        return aceptado.get();
    }
}
