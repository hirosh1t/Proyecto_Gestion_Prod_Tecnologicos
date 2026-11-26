package app.web;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public class WebServer {

    private static final String POLITICA_CONTENIDO = "default-src 'self'; "
            + "script-src 'self' https://cdn.jsdelivr.net; "
            + "style-src 'self' https://cdn.jsdelivr.net https://fonts.googleapis.com; "
            + "font-src https://cdn.jsdelivr.net https://fonts.gstatic.com; "
            + "img-src 'self' data: blob:; "
            + "frame-ancestors 'none'; base-uri 'none'; form-action 'self'";

    private final HttpServer servidor;

    public WebServer(int puerto, Router router, Path vistas, Path imagenes, AdminGuard guardia)
            throws IOException {
        servidor = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), puerto), 0);
        servidor.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        Filter seguridad = Filter.beforeHandler("cabeceras de seguridad", WebServer::protegerRespuesta);
        servidor.createContext("/api/", new ApiHandler(router)).getFilters().add(seguridad);
        servidor.createContext("/", new StaticHandler(vistas, imagenes, guardia)).getFilters().add(seguridad);
    }

    public void iniciar() {
        servidor.start();
    }

    private static void protegerRespuesta(HttpExchange intercambio) {
        Headers cabeceras = intercambio.getResponseHeaders();
        cabeceras.set("Content-Security-Policy", POLITICA_CONTENIDO);
        cabeceras.set("X-Content-Type-Options", "nosniff");
        cabeceras.set("Referrer-Policy", "no-referrer");
    }
}
