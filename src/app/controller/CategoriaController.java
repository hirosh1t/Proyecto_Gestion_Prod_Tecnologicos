package app.controller;

import app.dto.CategoriaRequest;
import app.model.Sesion;
import app.service.AuthService;
import app.service.CategoriaService;
import app.web.Request;
import app.web.Response;
import app.web.Router;

public class CategoriaController {

    private final AuthService auth;
    private final CategoriaService categorias;

    public CategoriaController(AuthService auth, CategoriaService categorias) {
        this.auth = auth;
        this.categorias = categorias;
    }

    public void registrarRutas(Router router) {
        router.get("/api/categorias", this::listar);
        router.post("/api/categorias", this::crear);
        router.put("/api/categorias/{id}", this::renombrar);
        router.delete("/api/categorias/{id}", this::eliminar);
    }

    private Response listar(Request request) {
        return Response.ok(categorias.listar());
    }

    private Response crear(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        categorias.crear(sesion, request.cuerpo(CategoriaRequest.class).nombre());
        return Response.creado();
    }

    private Response renombrar(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        String nombre = request.cuerpo(CategoriaRequest.class).nombre();
        categorias.renombrar(sesion, request.parametroEntero("id"), nombre);
        return Response.sinContenido();
    }

    private Response eliminar(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        categorias.eliminar(sesion, request.parametroEntero("id"));
        return Response.sinContenido();
    }
}
