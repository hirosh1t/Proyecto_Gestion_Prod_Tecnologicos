package app.ui;

import app.models.Usuario;
import app.ui.components.Icono;
import app.ui.theme.Estilos;
import app.ui.theme.Tema;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

final class BarraLateral extends JPanel {

    private static final int ANCHO = 232;
    private static final String OPCION = "background: $app.sidebar; foreground: $app.sidebarText; "
            + "hoverBackground: $app.sidebarHover; pressedBackground: $app.sidebarHover; focusedBackground: null; "
            + "selectedBackground: $app.accent; selectedForeground: #ffffff; borderWidth: 0; margin: 10,12,10,12";

    BarraLateral(List<Seccion> secciones, Usuario usuario, Consumer<Seccion> alElegir, Runnable alCerrarSesion) {
        super(new BorderLayout());
        setPreferredSize(new Dimension(ANCHO, 0));
        setBorder(BorderFactory.createEmptyBorder(20, 14, 16, 14));
        Estilos.aplicar(this, "background: $app.sidebar");
        add(crearNavegacion(secciones, alElegir), BorderLayout.NORTH);
        add(crearPie(usuario, alCerrarSesion), BorderLayout.SOUTH);
    }

    private JPanel crearNavegacion(List<Seccion> secciones, Consumer<Seccion> alElegir) {
        JPanel navegacion = columna();
        JLabel marca = new JLabel("Gestión Técnica", Icono.MARCA.crear(26), JLabel.LEFT);
        marca.setIconTextGap(10);
        marca.setBorder(BorderFactory.createEmptyBorder(0, 8, 18, 0));
        agregar(navegacion, Estilos.aplicar(marca, "foreground: #ffffff; font: bold +3"), 4);

        ButtonGroup grupo = new ButtonGroup();
        for (Seccion seccion : secciones) {
            JToggleButton opcion = new JToggleButton(seccion.titulo(), seccion.icono().crear(20));
            preparar(opcion);
            opcion.addActionListener(event -> alElegir.accept(seccion));
            opcion.setSelected(grupo.getButtonCount() == 0);
            grupo.add(opcion);
            agregar(navegacion, opcion, 4);
        }
        return navegacion;
    }

    private JPanel crearPie(Usuario usuario, Runnable alCerrarSesion) {
        JPanel pie = columna();
        JLabel nombre = new JLabel(usuario.getNombreCompleto());
        nombre.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        agregar(pie, Estilos.aplicar(nombre, "foreground: #ffffff; font: bold"), 2);
        JLabel rol = new JLabel(rolLegible(usuario.getRol()));
        rol.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        agregar(pie, Estilos.aplicar(rol, "foreground: $app.sidebarHighlight"), 14);

        JButton tema = new JButton();
        preparar(tema);
        describirTema(tema);
        tema.addActionListener(event -> {
            Tema.alternar();
            describirTema(tema);
        });
        agregar(pie, tema, 4);

        JButton salir = new JButton("Cerrar sesión", Icono.SALIR.crear(20));
        preparar(salir);
        salir.addActionListener(event -> alCerrarSesion.run());
        agregar(pie, salir, 0);
        return pie;
    }

    private static JPanel columna() {
        JPanel columna = new JPanel(new GridBagLayout());
        columna.setOpaque(false);
        return columna;
    }

    private static void agregar(JPanel columna, JComponent componente, int separacion) {
        GridBagConstraints posicion = new GridBagConstraints();
        posicion.gridx = 0;
        posicion.weightx = 1;
        posicion.fill = GridBagConstraints.HORIZONTAL;
        posicion.insets = new Insets(0, 0, separacion, 0);
        columna.add(componente, posicion);
    }

    private static void preparar(AbstractButton boton) {
        boton.setHorizontalAlignment(AbstractButton.LEFT);
        boton.setIconTextGap(12);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Estilos.aplicar(boton, OPCION);
    }

    private static void describirTema(JButton boton) {
        boton.setText(Tema.esOscuro() ? "Tema claro" : "Tema oscuro");
        boton.setIcon((Tema.esOscuro() ? Icono.SOL : Icono.LUNA).crear(20));
    }

    private static String rolLegible(String rol) {
        return rol.charAt(0) + rol.substring(1).toLowerCase(Locale.ROOT);
    }
}
