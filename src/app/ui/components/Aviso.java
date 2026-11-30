package app.ui.components;

import app.ui.theme.Estilos;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;

public final class Aviso extends JPanel {

    private static final int ANCHO_TEXTO = 270;

    private final JLabel texto = new JLabel();

    public Aviso() {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        texto.setIconTextGap(10);
        add(texto, BorderLayout.CENTER);
        setVisible(false);
    }

    public void exito(String mensaje) {
        mostrar(mensaje, Icono.EXITO, "success");
    }

    public void error(String mensaje) {
        mostrar(mensaje, Icono.ERROR, "error");
    }

    public void informacion(String mensaje) {
        mostrar(mensaje, Icono.INFORMACION, "info");
    }

    public void ocultar() {
        texto.setText("");
        setVisible(false);
    }

    private void mostrar(String mensaje, Icono icono, String tipo) {
        Estilos.aplicar(this, "arc: 10; background: $app.%sBackground".formatted(tipo));
        Estilos.aplicar(texto, "foreground: $app.%sText".formatted(tipo));
        texto.setIcon(icono.crear(18));
        texto.setText("<html><body style='width: %dpx'>%s</body></html>".formatted(ANCHO_TEXTO, escapar(mensaje)));
        setVisible(true);
        revalidate();
        repaint();
    }

    private static String escapar(String mensaje) {
        return String.valueOf(mensaje).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\n", "<br>");
    }
}
