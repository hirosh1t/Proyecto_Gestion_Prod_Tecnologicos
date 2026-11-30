package app.ui.components;

import javax.swing.JButton;
import javax.swing.JComponent;
import java.awt.Component;
import java.util.function.Supplier;

public final class DialogoFormulario {

    private DialogoFormulario() {
    }

    public static void abrir(Component origen, String titulo, String accion, JComponent campos,
            Supplier<Runnable> preparar, Runnable alTerminar) {
        Aviso aviso = new Aviso();
        JButton aceptar = Botones.primario(accion, Icono.GUARDAR);
        JButton cancelar = new JButton("Cancelar");
        Dialogo dialogo = new Dialogo(origen, titulo, Paneles.columna(8, aviso, campos), cancelar, aceptar);
        cancelar.addActionListener(event -> dialogo.dispose());
        aceptar.addActionListener(event -> {
            aviso.ocultar();
            Runnable envio;
            try {
                envio = preparar.get();
            } catch (RuntimeException error) {
                avisar(dialogo, aviso, error);
                return;
            }
            if (envio == null) {
                return;
            }
            aceptar.setEnabled(false);
            aceptar.setText("Guardando…");
            Tarea.realizar(envio, () -> {
                dialogo.dispose();
                alTerminar.run();
            }, error -> {
                aceptar.setEnabled(true);
                aceptar.setText(accion);
                avisar(dialogo, aviso, error);
            });
        });
        dialogo.getRootPane().setDefaultButton(aceptar);
        dialogo.abrir();
    }

    private static void avisar(Dialogo dialogo, Aviso aviso, RuntimeException error) {
        aviso.error(error.getMessage());
        dialogo.ajustar();
    }
}
