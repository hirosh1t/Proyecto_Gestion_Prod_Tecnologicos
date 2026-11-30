package app.ui.components;

import app.ui.theme.Estilos;

import javax.swing.JLabel;
import javax.swing.JTextArea;

public final class Textos {

    private Textos() {
    }

    public static JLabel titulo(String texto) {
        return Estilos.aplicar(new JLabel(texto), "font: bold +10");
    }

    public static JLabel subtitulo(String texto) {
        return Estilos.aplicar(new JLabel(texto), "font: bold +3");
    }

    public static JLabel cifra(String texto) {
        return Estilos.aplicar(new JLabel(texto), "font: bold +8");
    }

    public static JLabel destacado(String texto) {
        return Estilos.aplicar(new JLabel(texto), "font: bold");
    }

    public static JLabel secundario(String texto) {
        return Estilos.aplicar(new JLabel(texto), "foreground: $app.muted");
    }

    public static JTextArea parrafo(String texto) {
        JTextArea area = new JTextArea(texto);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setBorder(null);
        return area;
    }

    public static String escapar(String texto) {
        return String.valueOf(texto).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\n", "<br>");
    }

    public static String ajustado(String texto, int ancho) {
        return "<html><body style='width: %dpx'>%s</body></html>".formatted(ancho, escapar(texto));
    }
}
