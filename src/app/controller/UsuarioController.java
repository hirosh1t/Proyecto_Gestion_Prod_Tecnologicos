package app.controller;

import app.dto.AsignarRolRequest;
import app.dto.UsuarioRequest;
import app.model.Sesion;
import app.service.AuthService;
import app.service.UsuarioService;
import app.web.Request;
import app.web.Response;
import app.web.Router;

public class UsuarioController {

    private final AuthService auth;
    private final UsuarioService usuarios;

    public UsuarioController(AuthService auth, UsuarioService usuarios) {
        this.auth = auth;
        this.usuarios = usuarios;
    }

    public void registrarRutas(Router router) {
        router.get("/api/usuarios", this::listar);
        router.post("/api/usuarios", this::crear);
        router.put("/api/usuarios/{correo}/rol", this::asignarRol);
    }

    private Response listar(Request request) {
        return Response.ok(usuarios.listar(auth.exigirSesion(request.sesionId())));
    }

    private Response crear(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        UsuarioRequest datos = request.cuerpo(UsuarioRequest.class);
        usuarios.crear(sesion, datos.correo(), datos.claveComoArreglo(), datos.rol());
        return Response.creado();
    }

    private Response asignarRol(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        AsignarRolRequest datos = request.cuerpo(AsignarRolRequest.class);
        usuarios.asignarRol(sesion, request.parametro("correo"), datos.rol());
        return Response.sinContenido();
    }
}
