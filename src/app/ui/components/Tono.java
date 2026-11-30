package app.ui.components;

import javax.swing.UIManager;
import java.awt.Color;

public enum Tono {

    EXITO("success"),
    ALERTA("warning"),
    PELIGRO("error"),
    INFORMATIVO("info"),
    NEUTRO("neutral");

    private final String clave;

    Tono(String clave) {
        this.clave = clave;
    }

    public Color fondo() {
        return UIManager.getColor("app." + clave + "Background");
    }

    public Color texto() {
        return UIManager.getColor("app." + clave + "Text");
    }
}
