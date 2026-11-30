package app.ui.components;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Window;

public final class Dialogo extends JDialog {

    public Dialogo(Component origen, String titulo, JComponent contenido, JButton... acciones) {
        super(origen instanceof Window ventana ? ventana : SwingUtilities.getWindowAncestor(origen),
                titulo, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        for (JButton accion : acciones) {
            pie.add(accion);
        }
        JPanel marco = new JPanel(new BorderLayout(0, 14));
        marco.setBorder(BorderFactory.createEmptyBorder(16, 22, 18, 22));
        marco.add(contenido, BorderLayout.CENTER);
        marco.add(pie, BorderLayout.SOUTH);
        setContentPane(marco);
        Atajos.escape(getRootPane(), this::dispose);
    }

    public JButton botonCerrar(String texto) {
        JButton cerrar = new JButton(texto);
        cerrar.addActionListener(event -> dispose());
        return cerrar;
    }

    public void ajustar() {
        pack();
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(getWidth(), pantalla.width), Math.min(getHeight(), pantalla.height));
    }

    public void abrir() {
        ajustar();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }
}
