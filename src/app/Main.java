package app;

import java.io.IOException;
import java.nio.file.Path;

import app.config.DatabaseConfig;
import app.controller.AuthController;
import app.controller.CategoriaController;
import app.controller.ClienteController;
import app.controller.ProductoController;
import app.controller.RolController;
import app.controller.UsuarioController;
import app.exception.DataAccessException;
import app.repository.CategoriaRepository;
import app.repository.ClienteRepository;
import app.repository.ProductoRepository;
import app.repository.RolRepository;
import app.repository.SesionRepository;
import app.repository.UsuarioRepository;
import app.service.AuthService;
import app.service.CategoriaService;
import app.service.ClienteService;
import app.service.ProductoService;
import app.service.RolService;
import app.service.UsuarioService;
import app.storage.ImagenStorage;
import app.web.AdminGuard;
import app.web.Router;
import app.web.WebServer;

public class Main {

    private static final Path CONFIGURACION = Path.of("db.properties");
    private static final Path VISTAS = Path.of("view");
    private static final Path IMAGENES = Path.of(ImagenStorage.CARPETA_PUBLICA);
    private static final int PUERTO_PREDETERMINADO = 8090;

    public static void main(String[] args) {
        int puerto = Integer.getInteger("server.port", PUERTO_PREDETERMINADO);
        try {
            iniciar(puerto, DatabaseConfig.desdeArchivo(CONFIGURACION), new ImagenStorage(IMAGENES));
            System.out.println("Aplicación disponible en http://localhost:" + puerto);
        } catch (IOException e) {
            System.err.println("No se pudo iniciar la aplicación: " + e);
            System.exit(1);
        } catch (DataAccessException e) {
            System.err.println("No se pudo conectar a la base de datos: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void iniciar(int puerto, DatabaseConfig database, ImagenStorage imagenes) throws IOException {
        UsuarioRepository usuarioRepository = new UsuarioRepository();
        ClienteRepository clienteRepository = new ClienteRepository();
        CategoriaRepository categoriaRepository = new CategoriaRepository();
        AuthService auth = new AuthService(database, usuarioRepository, new SesionRepository(), clienteRepository);
        RolService roles = new RolService(database, auth, new RolRepository(), usuarioRepository);
        UsuarioService usuarios = new UsuarioService(database, auth, usuarioRepository, roles, clienteRepository);
        ClienteService clientes =
                new ClienteService(database, auth, clienteRepository, usuarioRepository, roles);
        CategoriaService categorias = new CategoriaService(database, auth, categoriaRepository);
        ProductoService productos = new ProductoService(
                database, auth, new ProductoRepository(), categoriaRepository, imagenes);
        usuarios.hayAdministrador();

        Router router = new Router();
        new AuthController(auth, usuarios).registrarRutas(router);
        new ClienteController(auth, clientes).registrarRutas(router);
        new UsuarioController(auth, usuarios).registrarRutas(router);
        new RolController(auth, roles).registrarRutas(router);
        new CategoriaController(auth, categorias).registrarRutas(router);
        new ProductoController(auth, productos).registrarRutas(router);
        new WebServer(puerto, router, VISTAS, imagenes.carpeta(), new AdminGuard(auth)).iniciar();
    }
}
