package app.web;

import java.io.IOException;
import java.lang.System.Logger.Level;
import java.nio.charset.StandardCharsets;

import app.exception.DataAccessException;
import app.exception.ForbiddenException;
import app.exception.NotFoundException;
import app.exception.UnauthorizedException;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

class ApiHandler implements HttpHandler {

    private static final System.Logger LOG = System.getLogger(ApiHandler.class.getName());
    private static final Gson GSON = new Gson();
    private static final String JSON = "application/json";

    private final Router router;

    ApiHandler(Router router) {
        this.router = router;
    }

    @Override
    public void handle(HttpExchange intercambio) throws IOException {
        try (intercambio) {
            enviar(intercambio, procesar(intercambio));
        }
    }

    private Response procesar(HttpExchange intercambio) {
        if (!esLectura(intercambio) && !enviaJson(intercambio))
            return Response.error(415, "Se esperaba " + JSON);
        try {
            return router.despachar(intercambio);
        } catch (IllegalArgumentException e) {
            return Response.error(400, e.getMessage());
        } catch (UnauthorizedException e) {
            return Response.error(401, e.getMessage());
        } catch (ForbiddenException e) {
            return Response.error(403, e.getMessage());
        } catch (NotFoundException e) {
            return Response.error(404, e.getMessage());
        } catch (DataAccessException e) {
            LOG.log(Level.ERROR, "Error de base de datos", e);
            return Response.error(500, "Error de base de datos");
        } catch (RuntimeException e) {
            LOG.log(Level.ERROR, "Error inesperado", e);
            return Response.error(500, "Error inesperado");
        }
    }

    private static boolean esLectura(HttpExchange intercambio) {
        return intercambio.getRequestMethod().equals("GET");
    }

    private static boolean enviaJson(HttpExchange intercambio) {
        String tipo = intercambio.getRequestHeaders().getFirst("Content-Type");
        return tipo != null && tipo.startsWith(JSON);
    }

    private static void enviar(HttpExchange intercambio, Response respuesta) throws IOException {
        intercambio.getResponseHeaders().set("Cache-Control", "no-store");
        if (respuesta.cookie() != null)
            intercambio.getResponseHeaders().set("Set-Cookie", respuesta.cookie());
        if (respuesta.cuerpo() == null) {
            intercambio.sendResponseHeaders(respuesta.estado(), -1);
            return;
        }
        if (respuesta.cuerpo() instanceof Archivo(String nombre, String tipo, byte[] contenido)) {
            intercambio.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"" + nombre + "\"");
            escribir(intercambio, respuesta.estado(), tipo, contenido);
            return;
        }
        byte[] contenido = GSON.toJson(respuesta.cuerpo()).getBytes(StandardCharsets.UTF_8);
        escribir(intercambio, respuesta.estado(), JSON + "; charset=utf-8", contenido);
    }

    private static void escribir(HttpExchange intercambio, int estado, String tipo, byte[] contenido)
            throws IOException {
        intercambio.getResponseHeaders().set("Content-Type", tipo);
        intercambio.sendResponseHeaders(estado, contenido.length);
        intercambio.getResponseBody().write(contenido);
    }
}
