package app.web;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.UUID;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;

public class Request {

    private static final int TAMANO_MAXIMO = 16 * 1024;
    private static final String INVALIDA = "Solicitud inválida";
    private static final Gson GSON = new Gson();

    private final HttpExchange intercambio;
    private final Map<String, String> parametros;

    Request(HttpExchange intercambio, Map<String, String> parametros) {
        this.intercambio = intercambio;
        this.parametros = parametros;
    }

    public String parametro(String nombre) {
        return parametros.get(nombre);
    }

    public int parametroEntero(String nombre) {
        return entero(parametro(nombre));
    }

    public String consulta(String nombre) {
        String consulta = intercambio.getRequestURI().getRawQuery();
        if (consulta == null)
            return null;
        for (String par : consulta.split("&")) {
            String[] partes = par.split("=", 2);
            if (partes.length == 2 && partes[0].equals(nombre))
                return URLDecoder.decode(partes[1], StandardCharsets.UTF_8);
        }
        return null;
    }

    public Integer consultaEntera(String nombre) {
        String valor = consulta(nombre);
        return valor == null || valor.isEmpty() ? null : entero(valor);
    }

    public LocalDate consultaFecha(String nombre) {
        String valor = consulta(nombre);
        if (valor == null || valor.isEmpty())
            return null;
        try {
            return LocalDate.parse(valor);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha inválida", e);
        }
    }

    public UUID sesionId() {
        return SessionCookie.leer(intercambio);
    }

    public <T> T cuerpo(Class<T> tipo) {
        return cuerpo(tipo, TAMANO_MAXIMO);
    }

    public <T> T cuerpo(Class<T> tipo, int tamanoMaximo) {
        try {
            byte[] contenido = intercambio.getRequestBody().readNBytes(tamanoMaximo + 1);
            if (contenido.length > tamanoMaximo)
                throw new IllegalArgumentException(INVALIDA);
            T cuerpo = GSON.fromJson(new String(contenido, StandardCharsets.UTF_8), tipo);
            if (cuerpo == null)
                throw new IllegalArgumentException(INVALIDA);
            return cuerpo;
        } catch (JsonParseException e) {
            throw new IllegalArgumentException(INVALIDA, e);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static int entero(String valor) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(INVALIDA, e);
        }
    }
}
