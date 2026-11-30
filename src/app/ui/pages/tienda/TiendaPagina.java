package app.ui.pages.tienda;

import app.models.ClienteUsuario;
import app.models.Producto;
import app.repositories.ClienteRepository;
import app.repositories.ProductoRepository;
import app.repositories.VentaRepository;
import app.services.ServicioVenta;
import app.ui.components.Notificaciones;
import app.ui.components.Refrescable;
import app.ui.pages.catalogo.CatalogoVista;
import app.ui.pages.catalogo.FichaProducto;
import app.ui.pages.compra.Carrito;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;

public final class TiendaPagina extends JPanel implements Refrescable {

    private final ProductoRepository productos;
    private final Carrito carrito;
    private final CatalogoVista catalogo;
    private final CarritoLateral lateral;

    public TiendaPagina(ClienteUsuario usuario, ClienteRepository clientes, ProductoRepository productos,
            VentaRepository ventas) {
        super(new BorderLayout(14, 0));
        this.productos = productos;
        this.carrito = new Carrito(usuario.getNombreUsuario());

        RuntimeException fallo = null;
        try {
            carrito.cargar();
        } catch (RuntimeException error) {
            fallo = error;
        }
        catalogo = new CatalogoVista(productos, this::verFicha, this::agregarUno,
                producto -> carrito.cantidad(producto.getCodigo()) < producto.getStock());
        lateral = new CarritoLateral(carrito, usuario.getDocumento(), clientes, productos,
                new ServicioVenta(clientes, productos, ventas), catalogo::actualizarBotones,
                catalogo::refrescar);
        add(catalogo, BorderLayout.CENTER);
        add(lateral, BorderLayout.EAST);
        if (fallo != null) {
            String mensaje = fallo.getMessage();
            SwingUtilities.invokeLater(() -> Notificaciones.error(this, mensaje));
        }
    }

    @Override
    public void refrescar() {
        catalogo.refrescar();
        lateral.refrescar();
    }

    private void verFicha(Producto producto) {
        FichaProducto.abrir(this, productos, producto.getCodigo(), this::agregar);
    }

    private void agregarUno(Producto producto) {
        try {
            Producto actual = productos.buscarPorId(producto.getCodigo()).orElseThrow(
                    () -> new IllegalArgumentException("El producto ya no está disponible."));
            agregar(actual, 1);
        } catch (RuntimeException error) {
            Notificaciones.error(this, error.getMessage());
        }
    }

    private void agregar(Producto producto, int unidades) {
        carrito.agregar(producto, unidades);
        lateral.refrescar();
        catalogo.actualizarBotones();
        Notificaciones.exito(this, "Agregado al carrito: " + producto.getNombre() + ".");
    }
}
