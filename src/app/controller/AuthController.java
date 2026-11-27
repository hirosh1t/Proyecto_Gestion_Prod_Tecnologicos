package app.controller;

import app.dto.CredencialesRequest;
import app.dto.EstadoResponse;
import app.dto.SesionResponse;
import app.model.Sesion;
import app.service.AuthService;
import app.service.CarritoService;
import app.service.UsuarioService;
import app.web.Request;
import app.web.Response;
import app.web.Router;
import app.web.SessionCookie;

public class AuthController {

    private final AuthService auth;
    private final UsuarioService usuarios;
    private final CarritoService carrito;

    public AuthController(AuthService auth, UsuarioService usuarios, CarritoService carrito) {
        this.auth = auth;
        this.usuarios = usuarios;
        this.carrito = carrito;
    }

    public void registrarRutas(Router router) {
        router.get("/api/estado", this::estado);
        router.post("/api/administrador", this::crearAdministrador);
        router.post("/api/sesion", this::iniciarSesion);
        router.delete("/api/sesion", this::cerrarSesion);
    }

    private Response estado(Request request) {
        SesionResponse sesion = auth.buscarSesion(request.sesionId())
                .map(this::describir)
                .orElse(null);
        return Response.ok(new EstadoResponse(!usuarios.hayAdministrador(), sesion));
    }

    private Response crearAdministrador(Request request) {
        CredencialesRequest datos = request.cuerpo(CredencialesRequest.class);
        usuarios.crearPrimerAdministrador(datos.correo(), datos.claveComoArreglo());
        return Response.creado();
    }

    private Response iniciarSesion(Request request) {
        CredencialesRequest datos = request.cuerpo(CredencialesRequest.class);
        Sesion sesion = auth.iniciarSesion(datos.correo(), datos.claveComoArreglo());
        return Response.ok(describir(sesion)).conCookie(SessionCookie.crear(sesion.id()));
    }

    private Response cerrarSesion(Request request) {
        auth.buscarSesion(request.sesionId()).ifPresent(auth::cerrarSesion);
        return Response.sinContenido().conCookie(SessionCookie.expirar());
    }

    private SesionResponse describir(Sesion sesion) {
        return new SesionResponse(
                sesion.correo(),
                auth.nombreDeCliente(sesion).orElse(null),
                auth.permisos(sesion),
                carrito.unidades(sesion));
    }
}
