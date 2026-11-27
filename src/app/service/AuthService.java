package app.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import app.config.DatabaseConfig;
import app.exception.ForbiddenException;
import app.exception.UnauthorizedException;
import app.model.Cliente;
import app.model.Credencial;
import app.model.Permiso;
import app.model.Sesion;
import app.model.Usuario;
import app.repository.CarritoRepository;
import app.repository.ClienteRepository;
import app.repository.SesionRepository;
import app.repository.UsuarioRepository;
import app.security.PasswordHasher;

public class AuthService {

    private static final String SESION_FINALIZADA = "La sesión no está activa";

    private final DatabaseConfig database;
    private final UsuarioRepository usuarios;
    private final SesionRepository sesiones;
    private final ClienteRepository clientes;
    private final CarritoRepository carritos;

    public AuthService(DatabaseConfig database, UsuarioRepository usuarios, SesionRepository sesiones,
            ClienteRepository clientes, CarritoRepository carritos) {
        this.database = database;
        this.usuarios = usuarios;
        this.sesiones = sesiones;
        this.clientes = clientes;
        this.carritos = carritos;
    }

    public Sesion iniciarSesion(String correo, char[] clave) {
        String cuenta = Usuario.normalizarCorreo(correo);
        return database.transaccion(c -> {
            Credencial credencial = usuarios.buscarCredencial(c, cuenta)
                    .filter(encontrada -> PasswordHasher.verificar(clave, encontrada.claveCifrada()))
                    .orElseThrow(() -> new UnauthorizedException("Credenciales inválidas"));
            Sesion sesion = new Sesion(UUID.randomUUID(), cuenta);
            sesiones.abrir(c, sesion.id(), credencial.usuarioId());
            return sesion;
        });
    }

    public Optional<Sesion> buscarSesion(UUID sesionId) {
        if (sesionId == null)
            return Optional.empty();
        return database.transaccion(c -> sesiones.buscarVigente(c, sesionId));
    }

    public Sesion exigirSesion(UUID sesionId) {
        return buscarSesion(sesionId).orElseThrow(() -> new UnauthorizedException(SESION_FINALIZADA));
    }

    public boolean cerrarSesion(Sesion sesion) {
        return database.transaccion(c -> {
            carritos.vaciar(c, sesion.id());
            return sesiones.cerrar(c, sesion.id());
        });
    }

    public Set<Permiso> permisos(Sesion sesion) {
        return database.transaccion(c -> sesiones.permisosVigentes(c, sesion.id()));
    }

    public Optional<String> nombreDeCliente(Sesion sesion) {
        return database.transaccion(c -> clientes.buscarPorCuenta(c, sesion.correo()).map(Cliente::getNombre));
    }

    Cliente exigirCliente(Connection c, Sesion sesion) throws SQLException {
        if (sesiones.buscarVigente(c, sesion.id()).isEmpty())
            throw new UnauthorizedException(SESION_FINALIZADA);
        return clientes.buscarPorCuenta(c, sesion.correo())
                .orElseThrow(() -> new ForbiddenException("Solo las cuentas de cliente pueden comprar"));
    }

    int exigirPermiso(Connection c, Sesion sesion, Permiso permiso) throws SQLException {
        Optional<Integer> usuarioId = sesiones.buscarUsuarioAutorizado(c, sesion.id(), permiso);
        if (usuarioId.isPresent())
            return usuarioId.get();
        if (sesiones.buscarVigente(c, sesion.id()).isEmpty())
            throw new UnauthorizedException(SESION_FINALIZADA);
        throw new ForbiddenException("No tiene permiso para esta acción");
    }
}
