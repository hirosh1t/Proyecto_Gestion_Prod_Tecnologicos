package app.service;

import java.util.Optional;

import app.config.DatabaseConfig;
import app.model.Credencial;
import app.model.Usuario;
import app.repository.CarritoRepository;
import app.repository.RecuperacionRepository;
import app.repository.SesionRepository;
import app.repository.UsuarioRepository;
import app.security.PasswordHasher;
import app.security.TokenSeguro;

public class RecuperacionService {

    private static final int MINUTOS_DE_VIGENCIA = 30;
    private static final String ENLACE_INVALIDO = "El enlace no es válido o ya venció. Solicite uno nuevo";

    private final DatabaseConfig database;
    private final UsuarioRepository usuarios;
    private final SesionRepository sesiones;
    private final CarritoRepository carritos;
    private final RecuperacionRepository recuperaciones;
    private final NotificacionService notificaciones;

    public RecuperacionService(DatabaseConfig database, UsuarioRepository usuarios, SesionRepository sesiones,
            CarritoRepository carritos, RecuperacionRepository recuperaciones, NotificacionService notificaciones) {
        this.database = database;
        this.usuarios = usuarios;
        this.sesiones = sesiones;
        this.carritos = carritos;
        this.recuperaciones = recuperaciones;
        this.notificaciones = notificaciones;
    }

    public void solicitar(String correo) {
        String cuenta = Usuario.validarCorreo(correo);
        String token = TokenSeguro.generar();
        boolean registrada = database.transaccion(c -> {
            usuarios.bloquearCambios(c);
            Optional<Integer> usuarioId = usuarios.buscarCredencial(c, cuenta).map(Credencial::usuarioId);
            if (usuarioId.isPresent())
                recuperaciones.reemplazar(c, usuarioId.get(), TokenSeguro.resumir(token), MINUTOS_DE_VIGENCIA);
            return usuarioId.isPresent();
        });
        if (registrada)
            notificaciones.enviarRecuperacion(cuenta, token, MINUTOS_DE_VIGENCIA);
    }

    public void restablecer(String token, char[] clave) {
        PasswordHasher.exigirClaveSegura(clave);
        if (token == null || token.isBlank())
            throw new IllegalArgumentException(ENLACE_INVALIDO);
        database.transaccion(c -> {
            int usuarioId = recuperaciones.consumir(c, TokenSeguro.resumir(token))
                    .orElseThrow(() -> new IllegalArgumentException(ENLACE_INVALIDO));
            usuarios.cambiarClave(c, usuarioId, PasswordHasher.cifrar(clave));
            carritos.vaciarDelUsuario(c, usuarioId);
            sesiones.cerrarDelUsuario(c, usuarioId);
            return null;
        });
    }
}
