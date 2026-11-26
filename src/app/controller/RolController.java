package app.controller;

import app.dto.RolRequest;
import app.model.Permiso;
import app.model.Sesion;
import app.service.AuthService;
import app.service.RolService;
import app.web.Request;
import app.web.Response;
import app.web.Router;

public class RolController {

    private final AuthService auth;
    private final RolService roles;

    public RolController(AuthService auth, RolService roles) {
        this.auth = auth;
        this.roles = roles;
    }

    public void registrarRutas(Router router) {
        router.get("/api/roles", this::listar);
        router.post("/api/roles", this::crear);
        router.delete("/api/roles/{nombre}", this::eliminar);
        router.get("/api/permisos", this::listarPermisos);
    }

    private Response listar(Request request) {
        return Response.ok(roles.listar(auth.exigirSesion(request.sesionId())));
    }

    private Response crear(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        RolRequest datos = request.cuerpo(RolRequest.class);
        roles.crear(sesion, datos.nombre(), datos.permisos());
        return Response.creado();
    }

    private Response eliminar(Request request) {
        roles.eliminar(auth.exigirSesion(request.sesionId()), request.parametro("nombre"));
        return Response.sinContenido();
    }

    private Response listarPermisos(Request request) {
        auth.exigirSesion(request.sesionId());
        return Response.ok(Permiso.values());
    }
}
