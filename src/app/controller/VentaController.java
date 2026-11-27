package app.controller;

import app.dto.CompraRequest;
import app.dto.CompraResponse;
import app.dto.PedidoResponse;
import app.model.Sesion;
import app.service.AuthService;
import app.service.VentaService;
import app.web.Request;
import app.web.Response;
import app.web.Router;

public class VentaController {

    private final AuthService auth;
    private final VentaService ventas;

    public VentaController(AuthService auth, VentaService ventas) {
        this.auth = auth;
        this.ventas = ventas;
    }

    public void registrarRutas(Router router) {
        router.post("/api/ventas", this::confirmar);
        router.get("/api/pedidos", this::listar);
        router.get("/api/pedidos/{numero}", this::ver);
    }

    private Response confirmar(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        CompraRequest datos = request.cuerpo(CompraRequest.class);
        return Response.creado(new CompraResponse(ventas.confirmar(sesion, datos.total())));
    }

    private Response listar(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        return Response.ok(ventas.pedidos(sesion).stream().map(PedidoResponse::desde).toList());
    }

    private Response ver(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        return Response.ok(PedidoResponse.desde(ventas.pedido(sesion, request.parametro("numero"))));
    }
}
