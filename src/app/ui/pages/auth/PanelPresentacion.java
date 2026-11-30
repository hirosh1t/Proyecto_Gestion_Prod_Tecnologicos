package app.ui.pages.auth;

import app.ui.components.Icono;
import app.ui.theme.Estilos;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;

final class PanelPresentacion extends JPanel {

    private static final int ANCHO = 380;

    PanelPresentacion() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 28));
        setPreferredSize(new Dimension(ANCHO, 0));
        Estilos.aplicar(this, "background: $app.sidebar");

        JLabel marca = new JLabel("Gestión Técnica", Icono.MARCA.crear(30), JLabel.LEFT);
        marca.setIconTextGap(12);
        add(Estilos.aplicar(marca, "foreground: #ffffff; font: bold +5"));
        add(Box.createVerticalGlue());
        add(Estilos.aplicar(new JLabel("<html>Gestión y venta de<br>productos técnicos</html>"),
                "foreground: #ffffff; font: bold +14"));
        add(Box.createVerticalStrut(28));
        add(ventaja(Icono.PRODUCTOS, "Catálogo con existencias al día"));
        add(Box.createVerticalStrut(14));
        add(ventaja(Icono.VENTAS, "Ventas con control de stock"));
        add(Box.createVerticalStrut(14));
        add(ventaja(Icono.REPORTES, "Reportes exportables"));
        add(Box.createVerticalGlue());
    }

    private static JLabel ventaja(Icono icono, String texto) {
        JLabel linea = new JLabel(texto, icono.crear(20), JLabel.LEFT);
        linea.setIconTextGap(12);
        return Estilos.aplicar(linea, "foreground: $app.sidebarText");
    }
}
