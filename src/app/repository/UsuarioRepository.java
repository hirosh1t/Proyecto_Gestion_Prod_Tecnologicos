package app.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import app.model.Credencial;
import app.model.Permiso;
import app.model.Usuario;

public class UsuarioRepository {

    public void bloquearCambios(Connection conexion) throws SQLException {
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("LOCK TABLE usuarios IN EXCLUSIVE MODE");
        }
    }

    public boolean existeConPermiso(Connection conexion, Permiso permiso) throws SQLException {
        String sql = """
                SELECT 1
                FROM usuarios u
                JOIN rol_permisos p ON p.rol_id = u.rol_id
                WHERE p.permiso = ?
                LIMIT 1
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, permiso.name());
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next();
            }
        }
    }

    public boolean existeConRol(Connection conexion, int rolId) throws SQLException {
        String sql = "SELECT 1 FROM usuarios WHERE rol_id = ? LIMIT 1";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, rolId);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next();
            }
        }
    }

    public OptionalInt insertar(Connection conexion, String correo, String claveCifrada, int rolId)
            throws SQLException {
        String sql = """
                INSERT INTO usuarios (correo, password_hash, rol_id)
                VALUES (?, ?, ?)
                ON CONFLICT (correo) DO NOTHING
                RETURNING id
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, correo);
            consulta.setString(2, claveCifrada);
            consulta.setInt(3, rolId);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next() ? OptionalInt.of(filas.getInt("id")) : OptionalInt.empty();
            }
        }
    }

    public boolean cambiarRol(Connection conexion, String correo, int rolId) throws SQLException {
        String sql = "UPDATE usuarios SET rol_id = ? WHERE correo = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, rolId);
            consulta.setString(2, correo);
            return consulta.executeUpdate() == 1;
        }
    }

    public void cambiarClave(Connection conexion, int usuarioId, String claveCifrada) throws SQLException {
        String sql = "UPDATE usuarios SET password_hash = ? WHERE id = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, claveCifrada);
            consulta.setInt(2, usuarioId);
            consulta.executeUpdate();
        }
    }

    public Optional<Credencial> buscarCredencial(Connection conexion, String correo) throws SQLException {
        String sql = "SELECT id, password_hash FROM usuarios WHERE correo = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, correo);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next()
                        ? Optional.of(new Credencial(filas.getInt("id"), filas.getString("password_hash")))
                        : Optional.empty();
            }
        }
    }

    public List<Usuario> listar(Connection conexion) throws SQLException {
        String sql = """
                SELECT u.correo, r.nombre AS rol, c.documento IS NOT NULL AS es_cliente
                FROM usuarios u
                JOIN roles r ON r.id = u.rol_id
                LEFT JOIN clientes c ON c.usuario_id = u.id
                ORDER BY u.correo
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet filas = consulta.executeQuery()) {
            List<Usuario> usuarios = new ArrayList<>();
            while (filas.next()) {
                usuarios.add(new Usuario(
                        filas.getString("correo"), filas.getString("rol"), filas.getBoolean("es_cliente")));
            }
            return usuarios;
        }
    }
}
