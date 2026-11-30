package app.ui.components;

import app.ui.theme.Estilos;

import javax.swing.JButton;
import java.awt.Cursor;

public final class Botones {

    private static final String PRIMARIO = "background: $app.accent; foreground: #ffffff; "
            + "hoverBackground: $app.accentHover; pressedBackground: $app.accentHover; "
            + "focusedBackground: $app.accent; default.background: $app.accent; default.foreground: #ffffff; "
            + "default.hoverBackground: $app.accentHover; default.pressedBackground: $app.accentHover; "
            + "default.focusedBackground: $app.accent; borderWidth: 0; default.borderWidth: 0; font: bold; ";
    private static final String MARGEN_AMPLIO = "margin: 10,16,10,16";
    private static final String MARGEN_ESTRECHO = "margin: 10,4,10,4";
    private static final String PELIGRO = "foreground: $app.errorText";
    private static final String ENLACE = "foreground: $app.accentText; margin: 4,6,4,6";
    private static final String ENLACE_PELIGRO = "foreground: $app.errorText; margin: 4,6,4,6";
    private static final String COMPACTO = "margin: 6,6,6,6";

    private Botones() {
    }

    public static JButton primario(String texto, Icono icono) {
        return Estilos.aplicar(secundario(texto, icono), PRIMARIO + MARGEN_AMPLIO);
    }

    public static JButton primarioEstrecho(String texto, Icono icono) {
        return Estilos.aplicar(secundario(texto, icono), PRIMARIO + MARGEN_ESTRECHO);
    }

    public static JButton secundario(String texto, Icono icono) {
        JButton boton = new JButton(texto, icono.crear(18));
        boton.setIconTextGap(8);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    public static JButton peligro(String texto, Icono icono) {
        return Estilos.aplicar(secundario(texto, icono), PELIGRO);
    }

    public static JButton peligro(String texto) {
        JButton boton = new JButton(texto);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return Estilos.aplicar(boton, PELIGRO);
    }

    public static JButton enlacePeligro(String texto, Runnable accion) {
        return Estilos.aplicar(enlace(texto, accion), ENLACE_PELIGRO);
    }

    public static JButton soloIcono(Icono icono, String ayuda) {
        JButton boton = new JButton(icono.crear(16));
        boton.setToolTipText(ayuda);
        boton.getAccessibleContext().setAccessibleName(ayuda);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return Estilos.aplicar(boton, COMPACTO);
    }

    public static JButton enlace(String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.putClientProperty("JButton.buttonType", "borderless");
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.addActionListener(event -> accion.run());
        return Estilos.aplicar(boton, ENLACE);
    }
}
