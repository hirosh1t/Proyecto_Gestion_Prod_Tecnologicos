package app.ui.theme;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.JComponent;

public final class Estilos {

    private Estilos() {
    }

    public static <T extends JComponent> T aplicar(T componente, String estilo) {
        componente.putClientProperty(FlatClientProperties.STYLE, estilo);
        return componente;
    }
}
