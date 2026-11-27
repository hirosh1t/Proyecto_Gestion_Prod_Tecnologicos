package app.controller;

import app.dto.CantidadRequest;
import app.dto.CarritoRequest;
import app.dto.CarritoResponse;
import app.model.Carrito;
import app.model.Sesion;
import app.service.AuthService;
import app.service.CarritoService;
import app.web.Request;
import app.web.Response;
import app.web.Router;

public class CarritoController {

    private final AuthService auth;
    private final CarritoService carrito;

    public CarritoController(AuthService auth, CarritoService carrito) {
        this.auth = auth;
        this.carrito = carrito;
    }

    public void registrarRutas(Router router) {
        router.get("/api/carrito", this::ver);
        router.post("/api/carrito/items", this::agregar);
        router.put("/api/carrito/items/{codigo}", this::cambiar);
        router.delete("/api/carrito/items/{codigo}", this::quitar);
        router.delete("/api/carrito", this::vaciar);
    }

    private Response ver(Request request) {
        return describir(carrito.ver(sesion(request)));
    }

    private Response agregar(Request request) {
        Sesion sesion = sesion(request);
        CarritoRequest datos = request.cuerpo(CarritoRequest.class);
        return describir(carrito.agregar(sesion, datos.codigo(), datos.cantidad()));
    }

    private Response cambiar(Request request) {
        Sesion sesion = sesion(request);
        Integer cantidad = request.cuerpo(CantidadRequest.class).cantidad();
        return describir(carrito.cambiar(sesion, request.parametro("codigo"), cantidad));
    }

    private Response quitar(Request request) {
        return describir(carrito.quitar(sesion(request), request.parametro("codigo")));
    }

    private Response vaciar(Request request) {
        return describir(carrito.vaciar(sesion(request)));
    }

    private Sesion sesion(Request request) {
        return auth.exigirSesion(request.sesionId());
    }

    private static Response describir(Carrito carrito) {
        return Response.ok(CarritoResponse.desde(carrito));
    }
}
