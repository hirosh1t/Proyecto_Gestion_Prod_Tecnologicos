package app.repositories;

import app.data.DatabaseConnection;
import app.models.Administrador;
import app.models.Cliente;
import app.models.ClienteUsuario;
import app.models.CuentaUsuario;
import app.models.Usuario;
import app.models.Vendedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class UsuarioRepository {

    public long contar() {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM usuarios");
                ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getLong(1);
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo consultar los usuarios.", exception);
        }
    }

    public Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario) {
        String sql = """
                SELECT u.nombre_usuario, u.nombre_completo, u.password_hash, u.rol, u.correo, c.documento
                FROM usuarios u LEFT JOIN clientes c ON c.usuario_id = u.id
                WHERE (LOWER(u.nombre_usuario) = LOWER(?) OR LOWER(u.correo) = LOWER(?))
                  AND u.activo = TRUE
                ORDER BY CASE WHEN LOWER(u.nombre_usuario) = LOWER(?) THEN 0 ELSE 1 END
                LIMIT 1
                """;
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nombreUsuario);
            statement.setString(2, nombreUsuario);
            statement.setString(3, nombreUsuario);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapearUsuario(result));
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo consultar el usuario.", exception);
        }
    }

    public void crearAdministradorInicial(Administrador administrador) {
        String sql = """
                INSERT INTO usuarios (nombre_usuario, nombre_completo, password_hash, rol, correo)
                VALUES (?, ?, ?, 'ADMINISTRADOR', ?)
                """;
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement lock = connection.prepareStatement("LOCK TABLE usuarios IN EXCLUSIVE MODE")) {
                lock.execute();
            }
            try (PreparedStatement count = connection.prepareStatement("SELECT COUNT(*) FROM usuarios");
                    ResultSet result = count.executeQuery()) {
                result.next();
                if (result.getLong(1) != 0) {
                    throw new DataAccessException("Ya existe una cuenta; no se puede volver a crear el administrador inicial.", null);
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, administrador.getNombreUsuario());
                statement.setString(2, administrador.getNombreCompleto());
                statement.setString(3, administrador.getPasswordHash());
                statement.setString(4, administrador.getCorreo());
                statement.executeUpdate();
            }
            connection.commit();
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo crear el administrador inicial.", exception);
        }
    }

    public void crearVendedor(Vendedor vendedor) {
        String sql = """
                INSERT INTO usuarios (nombre_usuario, nombre_completo, password_hash, rol, correo)
                VALUES (?, ?, ?, 'VENDEDOR', ?)
                """;
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, vendedor.getNombreUsuario());
            statement.setString(2, vendedor.getNombreCompleto());
            statement.setString(3, vendedor.getPasswordHash());
            statement.setString(4, vendedor.getCorreo());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo crear el vendedor. Verifica que el usuario no esté repetido.", exception);
        }
    }

    public void crearCliente(Cliente cliente, ClienteUsuario usuario) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long usuarioId;
                String insertUsuario = """
                        INSERT INTO usuarios (nombre_usuario, nombre_completo, password_hash, rol, correo)
                        VALUES (?, ?, ?, 'CLIENTE', ?) RETURNING id
                        """;
                try (PreparedStatement statement = connection.prepareStatement(insertUsuario)) {
                    statement.setString(1, usuario.getNombreUsuario());
                    statement.setString(2, usuario.getNombreCompleto());
                    statement.setString(3, usuario.getPasswordHash());
                    statement.setString(4, usuario.getCorreo());
                    try (ResultSet result = statement.executeQuery()) {
                        result.next();
                        usuarioId = result.getLong(1);
                    }
                }
                String insertCliente = """
                        INSERT INTO clientes
                            (documento, tipo_documento, nombre, telefono, correo, direccion, usuario_id)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement statement = connection.prepareStatement(insertCliente)) {
                    statement.setString(1, cliente.getDocumento());
                    statement.setString(2, cliente.getTipoDocumento());
                    statement.setString(3, cliente.getNombre());
                    statement.setString(4, cliente.getTelefono());
                    statement.setString(5, cliente.getCorreo());
                    statement.setString(6, cliente.getDireccion());
                    statement.setLong(7, usuarioId);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        } catch (SQLException exception) {
            throw new DataAccessException(
                    "No se pudo registrar la cuenta. Verifica que el correo o documento no estén registrados.",
                    exception);
        }
    }

    public List<CuentaUsuario> listarTodas() {
        String sql = """
                SELECT u.nombre_usuario, u.nombre_completo, u.password_hash, u.rol, u.correo, u.activo, c.documento
                FROM usuarios u LEFT JOIN clientes c ON c.usuario_id = u.id
                ORDER BY u.rol, u.nombre_completo
                """;
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            List<CuentaUsuario> cuentas = new ArrayList<>();
            while (result.next()) {
                Usuario cuenta = mapearUsuario(result);
                cuentas.add(new CuentaUsuario(cuenta, result.getBoolean("activo")));
            }
            return cuentas;
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo consultar la lista de usuarios.", exception);
        }
    }

    public void cambiarEstado(String nombreUsuario, boolean activo) {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "UPDATE usuarios SET activo = ? WHERE nombre_usuario = ? AND rol <> 'ADMINISTRADOR'")) {
            statement.setBoolean(1, activo);
            statement.setString(2, nombreUsuario);
            if (statement.executeUpdate() == 0) {
                throw new DataAccessException("No existe la cuenta o no se permite desactivar administradores.", null);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo actualizar el estado de la cuenta.", exception);
        }
    }

    public void guardarTokenRecuperacion(String correo, String tokenHash, LocalDateTime vence) {
        String sql = """
                INSERT INTO tokens_recuperacion (usuario_id, token_hash, vence_en)
                SELECT id, ?, ? FROM usuarios
                WHERE LOWER(nombre_usuario) = LOWER(?) AND activo = TRUE
                ON CONFLICT (usuario_id) DO UPDATE SET token_hash = EXCLUDED.token_hash,
                    vence_en = EXCLUDED.vence_en
                """;
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tokenHash);
            statement.setTimestamp(2, Timestamp.valueOf(vence));
            statement.setString(3, correo);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo solicitar la recuperación de contraseña.", exception);
        }
    }

    public boolean restablecerPassword(String tokenHash, String nuevoHash) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String update = """
                    WITH token AS (
                        DELETE FROM tokens_recuperacion
                        WHERE token_hash = ? AND vence_en > CURRENT_TIMESTAMP
                        RETURNING usuario_id
                    )
                    UPDATE usuarios SET password_hash = ?
                    FROM token WHERE usuarios.id = token.usuario_id AND usuarios.activo = TRUE
                    """;
            try (PreparedStatement statement = connection.prepareStatement(update)) {
                statement.setString(1, tokenHash);
                statement.setString(2, nuevoHash);
                return statement.executeUpdate() == 1;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo restablecer la contraseña.", exception);
        }
    }

    private static Usuario mapearUsuario(ResultSet result) throws SQLException {
        String usuario = result.getString("nombre_usuario");
        String nombre = result.getString("nombre_completo");
        String hash = result.getString("password_hash");
        String correo = result.getString("correo");
        return switch (result.getString("rol")) {
            case "ADMINISTRADOR" -> new Administrador(usuario, nombre, hash, correo);
            case "VENDEDOR" -> new Vendedor(usuario, nombre, hash, correo);
            case "CLIENTE" -> {
                String documento = result.getString("documento");
                if (documento == null) {
                    throw new DataAccessException("No existe el perfil asociado a la cuenta de cliente.", null);
                }
                yield new ClienteUsuario(correo == null ? usuario : correo, nombre, hash, documento);
            }
            default -> throw new DataAccessException("El usuario tiene un rol no reconocido.", null);
        };
    }

    private static void rollback(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }
}
