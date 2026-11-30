package app.ui.pages.catalogo;

import app.models.Producto;
import app.ui.components.Botones;
import app.ui.components.Disponibilidad;
import app.ui.components.Formatos;
import app.ui.components.Icono;
import app.ui.components.Insignia;
import app.ui.components.Paneles;
import app.ui.components.Tarjeta;
import app.ui.components.Textos;
import app.ui.theme.Estilos;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.function.Consumer;
import java.util.function.Predicate;

final class TarjetaProducto extends Tarjeta {

    static final int ANCHO_IMAGEN = 160;
    static final int ALTO_IMAGEN = 110;

    private final Producto producto;
    private final JLabel imagen = new JLabel(Icono.IMAGEN.crear(40), SwingConstants.CENTER);
    private final JButton agregar = Botones.primarioEstrecho("Agregar", Icono.TIENDA);
    private final Predicate<Producto> puedeAgregar;

    TarjetaProducto(Producto producto, Consumer<Producto> alVer, Consumer<Producto> alAgregar,
            Predicate<Producto> puedeAgregar) {
        super(new BorderLayout(0, 10));
        this.producto = producto;
        this.puedeAgregar = puedeAgregar;
        imagen.setPreferredSize(new Dimension(ANCHO_IMAGEN, ALTO_IMAGEN));
        Estilos.aplicar(imagen, "foreground: $app.muted");

        JLabel nombre = Textos.destacado(producto.getNombre());
        nombre.setToolTipText(producto.getNombre());
        nombre.setMinimumSize(new Dimension(0, 0));
        nombre.setPreferredSize(new Dimension(0, nombre.getPreferredSize().height));
        JPanel datos = Paneles.columna(4, nombre,
                Textos.secundario(producto.getCategoria()),
                Paneles.extremos(Textos.cifra(Formatos.importe(producto.getPrecio())),
                        Paneles.fila(new Insignia(Disponibilidad.de(producto)))));

        JButton ver = alAgregar == null
                ? Botones.secundario("Ver ficha", Icono.FICHA)
                : Botones.soloIcono(Icono.FICHA, "Ver ficha");
        ver.addActionListener(event -> alVer.accept(producto));
        JPanel botones = Paneles.transparente(new BorderLayout(8, 0));
        if (alAgregar == null) {
            botones.add(ver, BorderLayout.CENTER);
        } else {
            agregar.addActionListener(event -> alAgregar.accept(producto));
            botones.add(ver, BorderLayout.WEST);
            botones.add(agregar, BorderLayout.CENTER);
            actualizar();
        }

        add(imagen, BorderLayout.NORTH);
        add(datos, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
    }

    Producto producto() {
        return producto;
    }

    void mostrarImagen(Icon icono) {
        imagen.setIcon(icono);
    }

    void actualizar() {
        if (puedeAgregar != null) {
            agregar.setEnabled(puedeAgregar.test(producto));
        }
    }
}
