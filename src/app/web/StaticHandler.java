package app.web;

import java.io.IOException;
import java.lang.System.Logger.Level;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Map;
import java.util.regex.Pattern;

import app.storage.ImagenStorage;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

class StaticHandler implements HttpHandler {

    private static final System.Logger LOG = System.getLogger(StaticHandler.class.getName());
    private static final String INICIO = "index.html";
    private static final String PAGINA_DENEGADA = "403.html";
    private static final String RUTA_DENEGADA = "/acceso-denegado";
    private static final String RUTA_INGRESO = "/ingresar";
    private static final String PREFIJO_IMAGENES = "/" + ImagenStorage.CARPETA_PUBLICA + "/";
    private static final Pattern RUTAS_DE_LA_APLICACION =
            Pattern.compile("/|/ingresar|/registro|/recuperar|/restablecer|/perfil|/carrito|/mis-pedidos"
                    + "|/(productos|pedidos)/[^/]+");
    private static final Pattern RUTAS_ADMINISTRATIVAS = Pattern.compile("/admin(/.*)?");
    private static final Map<String, String> TIPOS = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8",
            "png", "image/png",
            "jpg", "image/jpeg");

    private final Path vistas;
    private final Path imagenes;
    private final AdminGuard guardia;

    StaticHandler(Path vistas, Path imagenes, AdminGuard guardia) {
        this.vistas = vistas.toAbsolutePath().normalize();
        this.imagenes = imagenes;
        this.guardia = guardia;
    }

    @Override
    public void handle(HttpExchange intercambio) throws IOException {
        try (intercambio) {
            if (!intercambio.getRequestMethod().equals("GET")) {
                intercambio.sendResponseHeaders(405, -1);
                return;
            }
            atender(intercambio, intercambio.getRequestURI().getPath());
        } catch (RuntimeException e) {
            LOG.log(Level.ERROR, "No se pudo entregar la página", e);
            throw e;
        }
    }

    private void atender(HttpExchange intercambio, String ruta) throws IOException {
        if (RUTAS_ADMINISTRATIVAS.matcher(ruta).matches()) {
            switch (guardia.evaluar(ruta, SessionCookie.leer(intercambio))) {
                case PERMITIDO -> entregar(intercambio, 200, ubicar(vistas, INICIO));
                case SIN_SESION -> redirigir(intercambio, RUTA_INGRESO);
                case DENEGADO -> redirigir(intercambio, RUTA_DENEGADA);
            }
        } else if (ruta.equals(RUTA_DENEGADA)) {
            entregar(intercambio, 403, ubicar(vistas, PAGINA_DENEGADA));
        } else if (RUTAS_DE_LA_APLICACION.matcher(ruta).matches()) {
            entregar(intercambio, 200, ubicar(vistas, INICIO));
        } else if (ruta.startsWith(PREFIJO_IMAGENES)) {
            entregar(intercambio, 200, ubicar(imagenes, ruta.substring(PREFIJO_IMAGENES.length())));
        } else {
            entregar(intercambio, 200, ubicar(vistas, ruta.substring(1)));
        }
    }

    private static void redirigir(HttpExchange intercambio, String destino) throws IOException {
        intercambio.getResponseHeaders().set("Location", destino);
        intercambio.getResponseHeaders().set("Cache-Control", "no-store");
        intercambio.sendResponseHeaders(303, -1);
    }

    private static void entregar(HttpExchange intercambio, int estado, Path archivo) throws IOException {
        if (archivo == null) {
            intercambio.sendResponseHeaders(404, -1);
            return;
        }
        byte[] contenido = Files.readAllBytes(archivo);
        intercambio.getResponseHeaders().set("Content-Type", tipoDe(archivo));
        intercambio.getResponseHeaders().set("Cache-Control", "no-cache");
        intercambio.sendResponseHeaders(estado, contenido.length);
        intercambio.getResponseBody().write(contenido);
    }

    private static Path ubicar(Path raiz, String relativa) {
        try {
            Path archivo = raiz.resolve(relativa).normalize();
            return archivo.startsWith(raiz) && Files.isRegularFile(archivo) ? archivo : null;
        } catch (InvalidPathException e) {
            return null;
        }
    }

    private static String tipoDe(Path archivo) {
        String nombre = archivo.getFileName().toString();
        String extension = nombre.substring(nombre.lastIndexOf('.') + 1);
        return TIPOS.getOrDefault(extension, "application/octet-stream");
    }
}
