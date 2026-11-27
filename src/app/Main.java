package app;

import java.io.IOException;
import java.nio.file.Path;

import app.config.DatabaseConfig;
import app.config.MailConfig;
import app.controller.AuthController;
import app.controller.CarritoController;
import app.controller.CategoriaController;
import app.controller.ClienteController;
import app.controller.ProductoController;
import app.controller.RecuperacionController;
import app.controller.ReporteController;
import app.controller.RolController;
import app.controller.UsuarioController;
import app.controller.VentaController;
import app.exception.DataAccessException;
import app.mail.EnviadorCorreo;
import app.repository.CarritoRepository;
import app.repository.CategoriaRepository;
import app.repository.ClienteRepository;
import app.repository.ProductoRepository;
import app.repository.RecuperacionRepository;
import app.repository.ReporteRepository;
import app.repository.RolRepository;
import app.repository.SesionRepository;
import app.repository.UsuarioRepository;
import app.repository.VentaRepository;
import app.service.AuthService;
import app.service.CarritoService;
import app.service.CategoriaService;
import app.service.ClienteService;
import app.service.NotificacionService;
import app.service.ProductoService;
import app.service.RecuperacionService;
import app.service.ReporteService;
import app.service.RolService;
import app.service.UsuarioService;
import app.service.VentaService;
import app.storage.ImagenStorage;
import app.web.AdminGuard;
import app.web.Router;
import app.web.WebServer;

public class Main {

    private static final Path CONFIGURACION = Path.of("db.properties");
    private static final Path CORREO = Path.of("mail.properties");
    private static final Path VISTAS = Path.of("view");
    private static final Path IMAGENES = Path.of(ImagenStorage.CARPETA_PUBLICA);
    private static final int PUERTO_PREDETERMINADO = 8090;

    public static void main(String[] args) {
        int puerto = Integer.getInteger("server.port", PUERTO_PREDETERMINADO);
        try {
            String url = "http://localhost:" + puerto;
            iniciar(puerto, DatabaseConfig.desdeArchivo(CONFIGURACION), new ImagenStorage(IMAGENES),
                    MailConfig.desdeArchivo(CORREO, url));
            System.out.println("Aplicación disponible en " + url);
        } catch (IOException e) {
            System.err.println("No se pudo iniciar la aplicación: " + e);
            System.exit(1);
        } catch (DataAccessException e) {
            System.err.println("No se pudo conectar a la base de datos: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void iniciar(int puerto, DatabaseConfig database, ImagenStorage imagenes, MailConfig correo)
            throws IOException {
        UsuarioRepository usuarioRepository = new UsuarioRepository();
        ClienteRepository clienteRepository = new ClienteRepository();
        CategoriaRepository categoriaRepository = new CategoriaRepository();
        ProductoRepository productoRepository = new ProductoRepository();
        CarritoRepository carritoRepository = new CarritoRepository();
        SesionRepository sesionRepository = new SesionRepository();
        AuthService auth = new AuthService(
                database, usuarioRepository, sesionRepository, clienteRepository, carritoRepository);
        NotificacionService notificaciones =
                new NotificacionService(new EnviadorCorreo(correo), correo.urlAplicacion());
        RecuperacionService recuperaciones = new RecuperacionService(database, usuarioRepository, sesionRepository,
                carritoRepository, new RecuperacionRepository(), notificaciones);
        RolService roles = new RolService(database, auth, new RolRepository(), usuarioRepository);
        UsuarioService usuarios = new UsuarioService(database, auth, usuarioRepository, roles, clienteRepository);
        ClienteService clientes = new ClienteService(
                database, auth, clienteRepository, usuarioRepository, roles, notificaciones);
        CategoriaService categorias = new CategoriaService(database, auth, categoriaRepository);
        ProductoService productos = new ProductoService(
                database, auth, productoRepository, categoriaRepository, imagenes);
        CarritoService carrito = new CarritoService(database, auth, productoRepository, carritoRepository);
        VentaService ventas = new VentaService(
                database, auth, productoRepository, carritoRepository, new VentaRepository());
        ReporteService reportes = new ReporteService(database, auth, new ReporteRepository(), productoRepository);
        usuarios.hayAdministrador();

        Router router = new Router();
        new AuthController(auth, usuarios, carrito).registrarRutas(router);
        new RecuperacionController(recuperaciones).registrarRutas(router);
        new ClienteController(auth, clientes).registrarRutas(router);
        new UsuarioController(auth, usuarios).registrarRutas(router);
        new RolController(auth, roles).registrarRutas(router);
        new CategoriaController(auth, categorias).registrarRutas(router);
        new ProductoController(auth, productos).registrarRutas(router);
        new CarritoController(auth, carrito).registrarRutas(router);
        new VentaController(auth, ventas).registrarRutas(router);
        new ReporteController(auth, reportes).registrarRutas(router);
        new WebServer(puerto, router, VISTAS, imagenes.carpeta(), new AdminGuard(auth)).iniciar();
    }
}
