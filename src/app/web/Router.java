package app.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import com.sun.net.httpserver.HttpExchange;

public class Router {

    private record Ruta(String metodo, String[] segmentos, Function<Request, Response> accion) {
    }

    private final List<Ruta> rutas = new ArrayList<>();

    public void get(String patron, Function<Request, Response> accion) {
        agregar("GET", patron, accion);
    }

    public void post(String patron, Function<Request, Response> accion) {
        agregar("POST", patron, accion);
    }

    public void put(String patron, Function<Request, Response> accion) {
        agregar("PUT", patron, accion);
    }

    public void delete(String patron, Function<Request, Response> accion) {
        agregar("DELETE", patron, accion);
    }

    Response despachar(HttpExchange intercambio) {
        String[] segmentos = intercambio.getRequestURI().getPath().split("/");
        for (Ruta ruta : rutas) {
            if (!ruta.metodo().equals(intercambio.getRequestMethod()))
                continue;
            Optional<Map<String, String>> parametros = coincidir(ruta.segmentos(), segmentos);
            if (parametros.isPresent())
                return ruta.accion().apply(new Request(intercambio, parametros.get()));
        }
        return Response.error(404, "Recurso no encontrado");
    }

    private void agregar(String metodo, String patron, Function<Request, Response> accion) {
        rutas.add(new Ruta(metodo, patron.split("/"), accion));
    }

    private static Optional<Map<String, String>> coincidir(String[] patron, String[] segmentos) {
        if (patron.length != segmentos.length)
            return Optional.empty();
        Map<String, String> parametros = new HashMap<>();
        for (int i = 0; i < patron.length; i++) {
            if (patron[i].startsWith("{"))
                parametros.put(patron[i].substring(1, patron[i].length() - 1), segmentos[i]);
            else if (!patron[i].equals(segmentos[i]))
                return Optional.empty();
        }
        return Optional.of(parametros);
    }
}
