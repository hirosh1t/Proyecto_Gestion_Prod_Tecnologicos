package app.controller;

import app.dto.RecuperacionRequest;
import app.dto.RestablecerRequest;
import app.service.RecuperacionService;
import app.web.Request;
import app.web.Response;
import app.web.Router;

public class RecuperacionController {

    private final RecuperacionService recuperaciones;

    public RecuperacionController(RecuperacionService recuperaciones) {
        this.recuperaciones = recuperaciones;
    }

    public void registrarRutas(Router router) {
        router.post("/api/recuperacion", this::solicitar);
        router.post("/api/recuperacion/clave", this::restablecer);
    }

    private Response solicitar(Request request) {
        recuperaciones.solicitar(request.cuerpo(RecuperacionRequest.class).correo());
        return Response.sinContenido();
    }

    private Response restablecer(Request request) {
        RestablecerRequest datos = request.cuerpo(RestablecerRequest.class);
        recuperaciones.restablecer(datos.token(), datos.claveComoArreglo());
        return Response.sinContenido();
    }
}
