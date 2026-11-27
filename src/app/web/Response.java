package app.web;

import app.dto.ErrorResponse;

public record Response(int estado, Object cuerpo, String cookie) {

    public static Response ok(Object cuerpo) {
        return new Response(200, cuerpo, null);
    }

    public static Response creado() {
        return new Response(201, null, null);
    }

    public static Response creado(Object cuerpo) {
        return new Response(201, cuerpo, null);
    }

    public static Response sinContenido() {
        return new Response(204, null, null);
    }

    public static Response error(int estado, String mensaje) {
        return new Response(estado, new ErrorResponse(mensaje), null);
    }

    public Response conCookie(String nuevaCookie) {
        return new Response(estado, cuerpo, nuevaCookie);
    }
}
