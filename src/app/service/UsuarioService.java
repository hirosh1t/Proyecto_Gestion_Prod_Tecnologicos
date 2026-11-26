package app.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import app.config.DatabaseConfig;
import app.exception.ForbiddenException;
import app.model.Permiso;
import app.model.Rol;
import app.model.Sesion;
import app.model.Usuario;
import app.repository.ClienteRepository;
import app.repository.UsuarioRepository;
import app.security.PasswordHasher;

public class UsuarioService {

    private static final String SOLO_CLIENTES = "El rol CLIENTE es solo para cuentas registradas como cliente";

    private final DatabaseConfig database;
    private final AuthService autenticacion;
    private final UsuarioRepository usuarios;
    private final RolService roles;
    private final ClienteRepository clientes;

    public UsuarioService(DatabaseConfig database, AuthService autenticacion,
            UsuarioRepository usuarios, RolService roles, ClienteRepository clientes) {
        this.database = database;
        this.autenticacion = autenticacion;
        this.usuarios = usuarios;
        this.roles = roles;
        this.clientes = clientes;
    }

    public boolean hayAdministrador() {
        return database.transaccion(c -> usuarios.existeConPermiso(c, Permiso.ADMINISTRAR_ACCESOS));
    }

    public void crearPrimerAdministrador(String correo, char[] clave) {
        database.transaccion(c -> {
            usuarios.bloquearCambios(c);
            if (usuarios.existeConPermiso(c, Permiso.ADMINISTRAR_ACCESOS))
                throw new ForbiddenException("Ya existe un administrador");
            insertar(c, correo, clave, Rol.ADMIN);
            return null;
        });
    }

    public void crear(Sesion sesion, String correo, char[] clave, String rol) {
        database.transaccion(c -> {
            autenticacion.exigirPermiso(c, sesion, Permiso.ADMINISTRAR_ACCESOS);
            if (Rol.CLIENTE.equals(Rol.normalizarNombre(rol)))
                throw new IllegalArgumentException(SOLO_CLIENTES);
            insertar(c, correo, clave, rol);
            return null;
        });
    }

    public List<Usuario> listar(Sesion sesion) {
        return database.transaccion(c -> {
            autenticacion.exigirPermiso(c, sesion, Permiso.ADMINISTRAR_ACCESOS);
            return usuarios.listar(c);
        });
    }

    public void asignarRol(Sesion sesion, String correo, String rol) {
        String cuenta = Usuario.normalizarCorreo(correo);
        database.transaccion(c -> {
            usuarios.bloquearCambios(c);
            autenticacion.exigirPermiso(c, sesion, Permiso.ADMINISTRAR_ACCESOS);
            if (Rol.CLIENTE.equals(Rol.normalizarNombre(rol)) && clientes.buscarPorCuenta(c, cuenta).isEmpty())
                throw new IllegalArgumentException(SOLO_CLIENTES);
            if (!usuarios.cambiarRol(c, cuenta, roles.obtenerId(c, rol)))
                throw new IllegalArgumentException("El usuario no existe");
            if (!usuarios.existeConPermiso(c, Permiso.ADMINISTRAR_ACCESOS))
                throw new IllegalArgumentException("Debe quedar al menos un usuario administrador");
            return null;
        });
    }

    private void insertar(Connection c, String correo, char[] clave, String rol) throws SQLException {
        String cuenta = Usuario.validarCorreo(correo);
        PasswordHasher.exigirClaveSegura(clave);
        if (usuarios.insertar(c, cuenta, PasswordHasher.cifrar(clave), roles.obtenerId(c, rol)).isEmpty())
            throw new IllegalArgumentException("Ya existe un usuario con ese correo");
    }
}
