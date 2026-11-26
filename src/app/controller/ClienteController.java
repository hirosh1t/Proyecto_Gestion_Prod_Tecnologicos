package app.controller;

import app.dto.ClienteRequest;
import app.dto.PerfilRequest;
import app.model.Sesion;
import app.service.AuthService;
import app.service.ClienteService;
import app.web.Request;
import app.web.Response;
import app.web.Router;

public class ClienteController {

    private final AuthService auth;
    private final ClienteService clientes;

    public ClienteController(AuthService auth, ClienteService clientes) {
        this.auth = auth;
        this.clientes = clientes;
    }

    public void registrarRutas(Router router) {
        router.post("/api/registro", this::crearCuenta);
        router.get("/api/clientes", this::listar);
        router.post("/api/clientes", this::registrar);
        router.get("/api/perfil", this::perfil);
        router.put("/api/perfil", this::actualizarPerfil);
    }

    private Response crearCuenta(Request request) {
        ClienteRequest datos = request.cuerpo(ClienteRequest.class);
        clientes.crearCuenta(datos.comoCliente(), datos.claveComoArreglo());
        return Response.creado();
    }

    private Response listar(Request request) {
        return Response.ok(clientes.listar(auth.exigirSesion(request.sesionId())));
    }

    private Response registrar(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        ClienteRequest datos = request.cuerpo(ClienteRequest.class);
        clientes.registrar(sesion, datos.comoCliente(), datos.claveComoArreglo());
        return Response.creado();
    }

    private Response perfil(Request request) {
        return Response.ok(clientes.perfil(auth.exigirSesion(request.sesionId())));
    }

    private Response actualizarPerfil(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        PerfilRequest datos = request.cuerpo(PerfilRequest.class);
        return Response.ok(clientes.actualizarPerfil(sesion, datos.nombre(), datos.telefono(), datos.direccion()));
    }
}
