package app.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

import app.config.DatabaseConfig;
import app.exception.ForbiddenException;
import app.model.Cliente;
import app.model.Permiso;
import app.model.Rol;
import app.model.Sesion;
import app.model.Usuario;
import app.repository.ClienteRepository;
import app.repository.UsuarioRepository;
import app.security.PasswordHasher;

public class ClienteService {

    private static final String DUPLICADO = "El correo o documento ingresado ya se encuentra registrado";
    private static final String FORMATO_TELEFONO = "[0-9+() -]{6,20}";
    private static final int NOMBRE_MAXIMO = 100;
    private static final int DIRECCION_MAXIMA = 200;

    private final DatabaseConfig database;
    private final AuthService autenticacion;
    private final ClienteRepository clientes;
    private final UsuarioRepository usuarios;
    private final RolService roles;
    private final NotificacionService notificaciones;

    public ClienteService(DatabaseConfig database, AuthService autenticacion, ClienteRepository clientes,
            UsuarioRepository usuarios, RolService roles, NotificacionService notificaciones) {
        this.database = database;
        this.autenticacion = autenticacion;
        this.clientes = clientes;
        this.usuarios = usuarios;
        this.roles = roles;
        this.notificaciones = notificaciones;
    }

    public void crearCuenta(Cliente cliente, char[] clave) {
        validar(cliente, clave);
        database.transaccion(c -> {
            insertar(c, cliente, clave, null);
            return null;
        });
        notificaciones.confirmarRegistro(cliente);
    }

    public void registrar(Sesion sesion, Cliente cliente, char[] clave) {
        validar(cliente, clave);
        database.transaccion(c -> {
            int registradoPor = autenticacion.exigirPermiso(c, sesion, Permiso.REGISTRAR_CLIENTES);
            insertar(c, cliente, clave, registradoPor);
            return null;
        });
    }

    public List<Cliente> listar(Sesion sesion) {
        return database.transaccion(c -> {
            autenticacion.exigirPermiso(c, sesion, Permiso.REGISTRAR_CLIENTES);
            return clientes.listar(c);
        });
    }

    public Cliente perfil(Sesion sesion) {
        return database.transaccion(c -> propio(c, sesion));
    }

    public Cliente actualizarPerfil(Sesion sesion, String nombre, String telefono, String direccion) {
        return database.transaccion(c -> {
            Cliente cliente = propio(c, sesion);
            cliente.setNombre(nombre);
            cliente.setTelefono(telefono);
            cliente.setDireccion(direccion);
            validarContacto(cliente);
            clientes.actualizar(c, cliente);
            return cliente;
        });
    }

    private Cliente propio(Connection c, Sesion sesion) throws SQLException {
        return clientes.buscarPorCuenta(c, sesion.correo())
                .orElseThrow(() -> new ForbiddenException("Su cuenta no tiene un perfil de cliente"));
    }

    private void insertar(Connection c, Cliente cliente, char[] clave, Integer registradoPor) throws SQLException {
        usuarios.bloquearCambios(c);
        if (clientes.existeDocumentoOCorreo(c, cliente.getDocumento(), cliente.getEmail()))
            throw new IllegalArgumentException(DUPLICADO);
        int usuarioId = usuarios
                .insertar(c, cliente.getEmail(), PasswordHasher.cifrar(clave), roles.obtenerId(c, Rol.CLIENTE))
                .orElseThrow(() -> new IllegalArgumentException(DUPLICADO));
        clientes.insertar(c, cliente, usuarioId, registradoPor);
    }

    private static void validar(Cliente cliente, char[] clave) {
        if (cliente.getTipoDocumento() == null)
            throw new IllegalArgumentException("Elija el tipo de documento");
        cliente.setDocumento(cliente.getDocumento().toUpperCase(Locale.ROOT));
        cliente.getTipoDocumento().validar(cliente.getDocumento());
        cliente.setEmail(Usuario.validarCorreo(cliente.getEmail()));
        validarContacto(cliente);
        PasswordHasher.exigirClaveSegura(clave);
    }

    private static void validarContacto(Cliente cliente) {
        if (cliente.getNombre().length() > NOMBRE_MAXIMO)
            throw new IllegalArgumentException("Nombre: máximo " + NOMBRE_MAXIMO + " caracteres");
        if (!cliente.getTelefono().matches(FORMATO_TELEFONO))
            throw new IllegalArgumentException("Teléfono inválido: de 6 a 20 dígitos");
        if (cliente.getDireccion() != null && cliente.getDireccion().length() > DIRECCION_MAXIMA)
            throw new IllegalArgumentException("Dirección: máximo " + DIRECCION_MAXIMA + " caracteres");
    }
}
