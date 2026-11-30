package app.ui;

import app.models.ClienteUsuario;
import app.models.Permiso;
import app.models.Usuario;
import app.repositories.ClienteRepository;
import app.repositories.ProductoRepository;
import app.repositories.UsuarioRepository;
import app.repositories.VentaRepository;
import app.services.ServicioAutenticacion;
import app.services.ServicioVenta;
import app.ui.components.Icono;
import app.ui.components.Refrescable;
import app.ui.components.Textos;
import app.ui.pages.clientes.ClientesPagina;
import app.ui.pages.pedidos.PedidosPagina;
import app.ui.pages.perfil.PerfilPagina;
import app.ui.pages.productos.ProductosPagina;
import app.ui.pages.reportes.ReportesPagina;
import app.ui.pages.tienda.TiendaPagina;
import app.ui.pages.usuarios.UsuariosPagina;
import app.ui.pages.ventas.VentasPagina;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class MainFrame extends JFrame {

    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final JLabel titulo = Textos.titulo("");
    private final JLabel descripcion = Textos.secundario("");
    private final Map<String, JComponent> abiertas = new HashMap<>();

    public MainFrame(Usuario usuario, Runnable alCerrarSesion) {
        super("Gestión Técnica");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        ajustarTamano();

        List<Seccion> secciones = secciones(usuario);
        BarraLateral barra = new BarraLateral(secciones, usuario, this::mostrar, () -> {
            alCerrarSesion.run();
            dispose();
        });

        JPanel encabezado = new JPanel(new GridLayout(0, 1, 0, 2));
        encabezado.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));
        encabezado.add(titulo);
        encabezado.add(descripcion);
        contenido.setBorder(BorderFactory.createEmptyBorder(0, 24, 16, 24));

        JPanel principal = new JPanel(new BorderLayout());
        principal.add(encabezado, BorderLayout.NORTH);
        principal.add(contenido, BorderLayout.CENTER);
        add(barra, BorderLayout.WEST);
        add(principal, BorderLayout.CENTER);

        mostrar(secciones.get(0));
    }

    private void ajustarTamano() {
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1320, pantalla.width), Math.min(800, pantalla.height));
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);
    }

    private void mostrar(Seccion seccion) {
        JComponent vista = abiertas.get(seccion.titulo());
        if (vista == null) {
            vista = seccion.vista().get();
            abiertas.put(seccion.titulo(), vista);
            contenido.add(vista, seccion.titulo());
        } else if (vista instanceof Refrescable refrescable) {
            refrescable.refrescar();
        }
        titulo.setText(seccion.titulo());
        descripcion.setText(seccion.descripcion());
        tarjetas.show(contenido, seccion.titulo());
    }

    private static List<Seccion> secciones(Usuario usuario) {
        ClienteRepository clientes = new ClienteRepository();
        ProductoRepository productos = new ProductoRepository();
        VentaRepository ventas = new VentaRepository();
        List<Seccion> secciones = new ArrayList<>();
        if (usuario instanceof ClienteUsuario cliente) {
            secciones.add(new Seccion("Tienda", "Elige productos y confirma tu compra.", Icono.TIENDA,
                    () -> new TiendaPagina(cliente, clientes, productos, ventas)));
            secciones.add(new Seccion("Mis pedidos", "Historial de tus compras.", Icono.VENTAS,
                    () -> new PedidosPagina(ventas, cliente.getDocumento())));
            secciones.add(new Seccion("Mi perfil", "Tus datos de contacto y entrega.", Icono.PERFIL,
                    () -> new PerfilPagina(clientes, cliente)));
        } else {
            secciones.add(new Seccion("Productos", "Catálogo, precios y existencias.", Icono.PRODUCTOS,
                    () -> new ProductosPagina(productos, usuario.tienePermiso(Permiso.GESTIONAR_PRODUCTOS))));
            secciones.add(new Seccion("Clientes", "Registro e historial de clientes.", Icono.CLIENTES,
                    () -> new ClientesPagina(clientes, ventas)));
            secciones.add(new Seccion("Ventas", "Registra ventas y descuenta existencias.", Icono.VENTAS,
                    () -> new VentasPagina(clientes, productos,
                            new ServicioVenta(clientes, productos, ventas), usuario)));
            secciones.add(new Seccion("Reportes", "Ventas, inventario y consumo de clientes.", Icono.REPORTES,
                    () -> new ReportesPagina(ventas, clientes, productos)));
        }
        if (usuario.tienePermiso(Permiso.GESTIONAR_PRODUCTOS)) {
            secciones.add(new Seccion("Usuarios", "Cuentas de acceso al sistema.", Icono.USUARIOS, () -> {
                UsuarioRepository usuarios = new UsuarioRepository();
                return new UsuariosPagina(new ServicioAutenticacion(usuarios), usuarios);
            }));
        }
        return secciones;
    }
}
