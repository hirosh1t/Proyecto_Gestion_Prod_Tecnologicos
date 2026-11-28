package app.services;

import app.data.AppConfig;
import app.models.Administrador;
import app.models.Cliente;
import app.models.ClienteUsuario;
import app.models.Usuario;
import app.models.Vendedor;
import app.repositories.UsuarioRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;

public final class ServicioAutenticacion {

    private final UsuarioRepository usuarios;
    private final SecureRandom random = new SecureRandom();

    public ServicioAutenticacion(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public boolean requiereAdministradorInicial() {
        return usuarios.contar() == 0;
    }

    public void crearAdministradorInicial(String usuario, String nombre, char[] password) {
        crearAdministradorInicial(usuario, nombre, usuario, password);
    }

    public void crearAdministradorInicial(String usuario, String nombre, String correo, char[] password) {
        validarCredenciales(usuario, nombre, password);
        validarCorreo(correo);
        usuarios.crearAdministradorInicial(
                new Administrador(usuario.trim(), nombre.trim(), PasswordHasher.hash(password), correo.trim()));
    }

    public void crearVendedor(String usuario, String nombre, char[] password) {
        crearVendedor(usuario, nombre, usuario, password);
    }

    public void crearVendedor(String usuario, String nombre, String correo, char[] password) {
        validarCredenciales(usuario, nombre, password);
        validarCorreo(correo);
        usuarios.crearVendedor(new Vendedor(usuario.trim(), nombre.trim(),
                PasswordHasher.hash(password), correo.trim()));
    }

    public void registrarCliente(Cliente cliente, char[] password) {
        validarCredenciales(cliente.getCorreo(), cliente.getNombre(), password);
        ClienteUsuario usuario = new ClienteUsuario(cliente.getCorreo(), cliente.getNombre(),
                PasswordHasher.hash(password), cliente.getDocumento());
        usuarios.crearCliente(cliente, usuario);
    }

    public boolean correoConfigurado() {
        return AppConfig.get("SMTP_HOST", "smtp.host", null) != null;
    }

    public void enviarConfirmacionRegistro(String correo, String nombre) {
        new SmtpEmailSender().enviar(correo, "Cuenta creada correctamente",
                "Hola " + nombre + ",\n\nTu cuenta en Gestión de Productos Técnicos fue creada. "
                        + "Ya puedes iniciar sesión con este correo.");
    }

    public Optional<Usuario> autenticar(String usuario, char[] password) {
        if (usuario == null || usuario.isBlank() || password == null || password.length == 0) {
            return Optional.empty();
        }
        Optional<Usuario> encontrado = usuarios.buscarPorNombreUsuario(usuario.trim());
        if (encontrado.isEmpty()) {
            return Optional.empty();
        }
        Usuario cuenta = encontrado.get();
        return PasswordHasher.verify(password, cuenta.getPasswordHash())
                ? Optional.of(cuenta) : Optional.empty();
    }

    public String solicitarRecuperacion(String correo) {
        Optional<Usuario> cuenta = usuarios.buscarPorNombreUsuario(correo.trim());
        if (cuenta.isEmpty()) {
            return "Si el correo está registrado, recibirás un enlace de recuperación.";
        }
        Usuario usuario = cuenta.get();
        if (usuario.getCorreo() == null) {
            return "Si el correo está registrado, recibirás un enlace de recuperación.";
        }
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = HexFormat.of().formatHex(bytes);
        String tokenHash = sha256(token);
        usuarios.guardarTokenRecuperacion(usuario.getNombreUsuario(), tokenHash,
                LocalDateTime.now().plusMinutes(30));
        new SmtpEmailSender().enviar(usuario.getCorreo(), "Recuperación de contraseña",
                "Se solicitó restablecer la contraseña de tu cuenta.\n"
                        + "Código de recuperación (válido por 30 minutos):\n\n"
                        + token + "\n\nSi no solicitaste este cambio, ignora este mensaje.");
        return "Si el correo está registrado, recibirás un enlace de recuperación.";
    }

    public void restablecerPassword(String token, char[] password) {
        if (password == null || password.length < 10) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 10 caracteres.");
        }
        if (token == null || token.isBlank()
                || !usuarios.restablecerPassword(sha256(token.trim()), PasswordHasher.hash(password))) {
            throw new IllegalArgumentException("El código de recuperación no existe o ha vencido.");
        }
    }

    private static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 no está disponible en esta máquina.", exception);
        }
    }

    private static void validarCredenciales(String usuario, String nombre, char[] password) {
        if (usuario == null || usuario.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El usuario y el nombre completo son obligatorios.");
        }
        if (password == null || password.length < 10) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 10 caracteres.");
        }
    }

    private static void validarCorreo(String correo) {
        if (correo == null || !correo.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Ingresa un correo electrónico válido para recuperación.");
        }
    }
}
