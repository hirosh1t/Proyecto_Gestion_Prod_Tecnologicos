package app.ui.pages.catalogo;

import app.models.Producto;
import app.repositories.ProductoRepository;
import app.ui.components.Aviso;
import app.ui.components.Botones;
import app.ui.components.Dialogo;
import app.ui.components.Disponibilidad;
import app.ui.components.Formatos;
import app.ui.components.Icono;
import app.ui.components.Imagenes;
import app.ui.components.Insignia;
import app.ui.components.Notificaciones;
import app.ui.components.Paneles;
import app.ui.components.Tarea;
import app.ui.components.Textos;
import app.ui.theme.Estilos;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

public final class FichaProducto {

    private static final int LADO_IMAGEN = 260;
    private static final int ANCHO_DATOS = 340;

    private record Datos(Producto producto, Optional<Icon> imagen) {
    }

    private FichaProducto() {
    }

    public static void abrir(Component origen, ProductoRepository productos, String codigo,
            BiConsumer<Producto, Integer> alAgregar) {
        Tarea.ejecutar(() -> {
            Producto producto = productos.buscarPorId(codigo).orElseThrow(
                    () -> new IllegalArgumentException("El producto ya no está disponible."));
            return new Datos(producto,
                    Imagenes.ajustar(productos.obtenerImagen(codigo), LADO_IMAGEN, LADO_IMAGEN));
        }, datos -> mostrar(origen, datos, alAgregar),
                error -> Notificaciones.error(origen, error.getMessage()));
    }

    private static void mostrar(Component origen, Datos datos, BiConsumer<Producto, Integer> alAgregar) {
        Producto producto = datos.producto();
        JLabel imagen = new JLabel("", SwingConstants.CENTER);
        imagen.setIcon(datos.imagen().orElseGet(() -> Icono.IMAGEN.crear(64)));
        imagen.setPreferredSize(new Dimension(LADO_IMAGEN, LADO_IMAGEN));
        Estilos.aplicar(imagen, "foreground: $app.muted");

        JScrollPane especificacion = new JScrollPane(Textos.parrafo(producto.getEspecificacion()));
        especificacion.setBorder(BorderFactory.createEmptyBorder());
        especificacion.setPreferredSize(new Dimension(ANCHO_DATOS, 110));

        Aviso aviso = new Aviso();
        JLabel nombre = Textos.subtitulo(Textos.ajustado(producto.getNombre(), ANCHO_DATOS - 90));
        JPanel informacion = Paneles.columna(8,
                nombre,
                Textos.secundario(producto.getCodigo() + " · " + producto.getCategoria()),
                Textos.cifra(Formatos.importe(producto.getPrecio())),
                Paneles.extremos(new Insignia(Disponibilidad.de(producto)),
                        Textos.secundario(producto.getStock() + " en stock")),
                Textos.destacado("Especificación"),
                especificacion,
                aviso);

        JPanel contenido = Paneles.transparente(new BorderLayout(20, 0));
        contenido.add(imagen, BorderLayout.WEST);
        contenido.add(informacion, BorderLayout.CENTER);

        List<JButton> acciones = new ArrayList<>();
        JSpinner cantidad = new JSpinner(
                new SpinnerNumberModel(1, 1, Math.max(1, producto.getStock()), 1));
        JButton agregar = Botones.primario("Agregar al carrito", Icono.TIENDA);
        if (alAgregar != null) {
            contenido.add(Paneles.extremos(Paneles.fila(Textos.secundario("Cantidad"), cantidad), null),
                    BorderLayout.SOUTH);
            agregar.setEnabled(producto.getStock() > 0);
            cantidad.setEnabled(producto.getStock() > 0);
        }
        JButton cerrar = new JButton("Cerrar");
        acciones.add(cerrar);
        if (alAgregar != null) {
            acciones.add(agregar);
        }
        Dialogo dialogo = new Dialogo(origen, "Ficha técnica", contenido, acciones.toArray(JButton[]::new));
        cerrar.addActionListener(event -> dialogo.dispose());
        agregar.addActionListener(event -> {
            try {
                alAgregar.accept(producto, (Integer) cantidad.getValue());
                dialogo.dispose();
            } catch (RuntimeException error) {
                aviso.error(error.getMessage());
                dialogo.ajustar();
            }
        });
        dialogo.getRootPane().setDefaultButton(alAgregar == null ? cerrar : agregar);
        dialogo.abrir();
    }
}
