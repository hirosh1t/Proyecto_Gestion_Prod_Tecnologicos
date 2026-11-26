package app.web;

import java.util.List;
import java.util.UUID;

import com.sun.net.httpserver.HttpExchange;

public final class SessionCookie {

    private static final String NOMBRE = "gestion_sesion";
    private static final String ATRIBUTOS = "; Path=/; HttpOnly; SameSite=Strict";

    private SessionCookie() {
    }

    public static String crear(UUID sesionId) {
        return NOMBRE + "=" + sesionId + ATRIBUTOS;
    }

    public static String expirar() {
        return NOMBRE + "=" + ATRIBUTOS + "; Max-Age=0";
    }

    static UUID leer(HttpExchange intercambio) {
        List<String> cabeceras = intercambio.getRequestHeaders().get("Cookie");
        if (cabeceras == null)
            return null;
        for (String cabecera : cabeceras) {
            for (String par : cabecera.split(";")) {
                String[] partes = par.trim().split("=", 2);
                if (partes.length == 2 && partes[0].equals(NOMBRE))
                    return convertir(partes[1]);
            }
        }
        return null;
    }

    private static UUID convertir(String valor) {
        try {
            return UUID.fromString(valor);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
