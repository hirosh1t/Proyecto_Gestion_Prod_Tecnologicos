package app.ui.pages.ventas;

import app.models.Cliente;
import app.models.Permiso;
import app.models.Producto;
import app.models.Usuario;
import app.repositories.ClienteRepository;
import app.repositories.ProductoRepository;
import app.services.ServicioVenta;
import app.ui.components.Atajos;
import app.ui.components.Botones;
import app.ui.components.CampoBusqueda;
import app.ui.components.Columna;
import app.ui.components.Consulta;
import app.ui.components.Icono;
import app.ui.components.Notificaciones;
import app.ui.components.Paneles;
import app.ui.components.Refrescable;
import app.ui.components.TablaDatos;
import app.ui.components.Tarjeta;
import app.ui.components.Textos;
import app.ui.pages.compra.Carrito;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;

public final class VentasPagina extends JPanel implements Refrescable {

    private static final int ANCHO_CANTIDAD = 90;

    private record Datos(List<Cliente> clientes, List<Producto> productos) {
    }

    private final ClienteRepository clientes;
    private final ProductoRepository productos;
    private final boolean permitido;
    private final Carrito carrito;
    private final BoletaPanel boleta;
    private final Consulta consulta = new Consulta();
    private final CampoBusqueda busqueda = new CampoBusqueda("Buscar producto por nombre, código o categoría",
            this::filtrar);
    private final TablaDatos<Producto> tabla = new TablaDatos<>("No hay productos que coincidan.",
            Columna.texto("Producto", 200, Producto::getNombre),
            Columna.importe("Precio", 65, Producto::getPrecio),
            Columna.entero("Stock", 50, producto -> (long) producto.getStock()));
    private final JSpinner cantidad = new JSpinner(new SpinnerNumberModel(1, 1, 100_000, 1));
    private final JButton agregar = Botones.primario("Agregar", Icono.NUEVO);
    private List<Producto> catalogo = List.of();

    public VentasPagina(ClienteRepository clientes, ProductoRepository productos, ServicioVenta servicioVenta,
            Usuario usuario) {
        super(new BorderLayout(14, 0));
        this.clientes = clientes;
        this.productos = productos;
        this.permitido = usuario.tienePermiso(Permiso.REGISTRAR_VENTAS);
        this.carrito = new Carrito(usuario.getNombreUsuario());
        try {
            carrito.cargar();
        } catch (RuntimeException error) {
            String mensaje = error.getMessage();
            SwingUtilities.invokeLater(() -> Notificaciones.error(this, mensaje));
        }
        boleta = new BoletaPanel(carrito, productos, servicioVenta, permitido, this::refrescar);

        JButton actualizar = Botones.soloIcono(Icono.ACTUALIZAR, "Actualizar catálogo y clientes");
        actualizar.addActionListener(event -> refrescar());
        cantidad.getAccessibleContext().setAccessibleName("Cantidad");
        cantidad.setPreferredSize(new Dimension(ANCHO_CANTIDAD, cantidad.getPreferredSize().height));
        agregar.addActionListener(event -> tabla.seleccionado().ifPresent(this::agregar));

        Tarjeta seleccion = new Tarjeta(new BorderLayout(0, 8));
        seleccion.add(Paneles.expandido(busqueda, actualizar), BorderLayout.NORTH);
        seleccion.add(tabla, BorderLayout.CENTER);
        seleccion.add(Paneles.extremos(null, Paneles.fila(Textos.secundario("Cantidad"), cantidad, agregar)),
                BorderLayout.SOUTH);
        add(seleccion, BorderLayout.CENTER);
        add(boleta, BorderLayout.EAST);

        tabla.alSeleccionar(() -> agregar.setEnabled(permitido
                && tabla.seleccionado().filter(producto -> producto.getStock() > 0).isPresent()));
        tabla.alActivar(producto -> {
            if (permitido) {
                agregar(producto);
            }
        });
        Atajos.buscar(this, busqueda);
        Atajos.escape(this, () -> {
            busqueda.setText("");
            tabla.limpiarSeleccion();
        });
        refrescar();
    }

    @Override
    public void refrescar() {
        consulta.solicitar(() -> new Datos(clientes.listar(), productos.listar()), datos -> {
            catalogo = datos.productos();
            boleta.mostrarClientes(datos.clientes());
            filtrar();
        }, error -> {
            tabla.fallar();
            Notificaciones.error(this, error.getMessage());
        });
    }

    private void filtrar() {
        tabla.mostrar(catalogo.stream()
                .filter(producto -> busqueda.coincide(producto.getNombre(), producto.getCodigo(),
                        producto.getCategoria()))
                .toList());
    }

    private void agregar(Producto producto) {
        try {
            carrito.agregar(producto, (Integer) cantidad.getValue());
            cantidad.setValue(1);
            boleta.refrescarLineas();
        } catch (RuntimeException error) {
            Notificaciones.error(this, error.getMessage());
        }
    }
}
