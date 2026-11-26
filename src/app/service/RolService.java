package app.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import app.config.DatabaseConfig;
import app.model.Permiso;
import app.model.Rol;
import app.model.Sesion;
import app.repository.RolRepository;
import app.repository.UsuarioRepository;

public class RolService {

    private static final String FORMATO_NOMBRE = "[A-Z0-9_]{3,30}";

    private final DatabaseConfig database;
    private final AuthService autenticacion;
    private final RolRepository roles;
    private final UsuarioRepository usuarios;

    public RolService(DatabaseConfig database, AuthService autenticacion,
            RolRepository roles, UsuarioRepository usuarios) {
        this.database = database;
        this.autenticacion = autenticacion;
        this.roles = roles;
        this.usuarios = usuarios;
    }

    public List<Rol> listar(Sesion sesion) {
        return database.transaccion(c -> {
            autenticacion.exigirPermiso(c, sesion, Permiso.ADMINISTRAR_ACCESOS);
            return roles.listar(c);
        });
    }

    public void crear(Sesion sesion, String nombre, Set<Permiso> permisos) {
        String rol = Rol.normalizarNombre(nombre);
        validar(rol, permisos);
        database.transaccion(c -> {
            autenticacion.exigirPermiso(c, sesion, Permiso.ADMINISTRAR_ACCESOS);
            int rolId = roles.insertar(c, rol)
                    .orElseThrow(() -> new IllegalArgumentException("El rol ya existe"));
            roles.agregarPermisos(c, rolId, permisos);
            return null;
        });
    }

    public void eliminar(Sesion sesion, String nombre) {
        database.transaccion(c -> {
            autenticacion.exigirPermiso(c, sesion, Permiso.ADMINISTRAR_ACCESOS);
            usuarios.bloquearCambios(c);
            if (Rol.esDelSistema(Rol.normalizarNombre(nombre)))
                throw new IllegalArgumentException("Los roles del sistema no se pueden eliminar");
            int rolId = obtenerId(c, nombre);
            if (usuarios.existeConRol(c, rolId))
                throw new IllegalArgumentException("El rol está asignado a usuarios y no se puede eliminar");
            roles.eliminar(c, rolId);
            return null;
        });
    }

    int obtenerId(Connection c, String nombre) throws SQLException {
        return roles.buscarId(c, Rol.normalizarNombre(nombre))
                .orElseThrow(() -> new IllegalArgumentException("El rol no existe"));
    }

    private static void validar(String nombre, Set<Permiso> permisos) {
        if (!nombre.matches(FORMATO_NOMBRE))
            throw new IllegalArgumentException(
                    "Rol inválido: 3 a 30 letras sin tilde, números o guion bajo");
        if (permisos == null || permisos.isEmpty() || permisos.contains(null))
            throw new IllegalArgumentException("El rol necesita al menos un permiso válido");
    }
}
