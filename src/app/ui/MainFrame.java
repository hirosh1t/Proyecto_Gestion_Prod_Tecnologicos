package app.ui;

import app.models.Permiso;
import app.models.ClienteUsuario;
import app.models.Usuario;
import app.repositories.ClienteRepository;
import app.repositories.ProductoRepository;
import app.repositories.UsuarioRepository;
import app.repositories.VentaRepository;
import app.services.ServicioAutenticacion;
import app.services.ServicioVenta;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;

public final class MainFrame extends JFrame {

    public MainFrame(Usuario usuario) {
        super("Gestión y venta de productos técnicos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);

        ClienteRepository clientes = new ClienteRepository();
        ProductoRepository productos = new ProductoRepository();
        VentaRepository ventas = new VentaRepository();
        JTabbedPane secciones = new JTabbedPane();
        if (usuario instanceof ClienteUsuario cliente) {
            secciones.addTab("Tienda", new TiendaPanel(cliente, clientes, productos, ventas));
            secciones.addTab("Mi perfil", new PerfilClientePanel(clientes, cliente));
        } else {
            secciones.addTab("Productos", new ProductoPanel(productos,
                    usuario.tienePermiso(Permiso.GESTIONAR_PRODUCTOS)));
            secciones.addTab("Clientes", new ClientePanel(clientes, ventas));
            secciones.addTab("Ventas", new VentaPanel(clientes, productos,
                    new ServicioVenta(clientes, productos, ventas), usuario));
            secciones.addTab("Reportes", new ReportePanel(ventas, clientes, productos));
        }
        if (usuario.tienePermiso(Permiso.GESTIONAR_PRODUCTOS)) {
            secciones.addTab("Usuarios", new UsuariosPanel(
                    new ServicioAutenticacion(new UsuarioRepository())));
        }

        JLabel sesion = new JLabel("  " + usuario.getNombreCompleto() + "  |  " + usuario.getRol(),
                SwingConstants.LEFT);
        sesion.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JButton cerrarSesion = new JButton("Cerrar sesión");
        cerrarSesion.addActionListener(event -> {
            dispose();
            AccesoDialog.iniciarSesion(new ServicioAutenticacion(new UsuarioRepository()))
                    .ifPresent(siguiente -> new MainFrame(siguiente).setVisible(true));
        });
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.add(sesion, BorderLayout.WEST);
        encabezado.add(cerrarSesion, BorderLayout.EAST);
        add(encabezado, BorderLayout.NORTH);
        add(secciones, BorderLayout.CENTER);
    }
}
