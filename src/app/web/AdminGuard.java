package app.web;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import app.model.Permiso;
import app.service.AuthService;

public class AdminGuard {

    enum Acceso {
        PERMITIDO,
        SIN_SESION,
        DENEGADO
    }

    private static final Map<String, Permiso> SECCIONES = Map.of(
            "productos", Permiso.GESTIONAR_CATALOGO,
            "categorias", Permiso.GESTIONAR_CATALOGO,
            "clientes", Permiso.REGISTRAR_CLIENTES,
            "usuarios", Permiso.ADMINISTRAR_ACCESOS,
            "roles", Permiso.ADMINISTRAR_ACCESOS,
            "reportes", Permiso.VER_REPORTES);

    private final AuthService auth;

    public AdminGuard(AuthService auth) {
        this.auth = auth;
    }

    Acceso evaluar(String ruta, UUID sesionId) {
        Optional<Set<Permiso>> permisos = auth.buscarSesion(sesionId).map(auth::permisos);
        if (permisos.isEmpty())
            return Acceso.SIN_SESION;
        String[] segmentos = ruta.split("/");
        Permiso requerido = segmentos.length > 2 ? SECCIONES.get(segmentos[2]) : null;
        boolean permitido = requerido == null ? !permisos.get().isEmpty() : permisos.get().contains(requerido);
        return permitido ? Acceso.PERMITIDO : Acceso.DENEGADO;
    }
}
