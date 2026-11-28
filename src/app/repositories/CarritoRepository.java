package app.repositories;

import app.data.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public final class CarritoRepository {

    public Map<String, Integer> cargar(String nombreUsuario) {
        String sql = """
                SELECT ci.producto_codigo, ci.cantidad
                FROM carrito_items ci JOIN usuarios u ON u.id = ci.usuario_id
                WHERE u.nombre_usuario = ? AND u.activo = TRUE
                ORDER BY ci.producto_codigo
                """;
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nombreUsuario);
            try (ResultSet result = statement.executeQuery()) {
                Map<String, Integer> items = new LinkedHashMap<>();
                while (result.next()) {
                    items.put(result.getString(1), result.getInt(2));
                }
                return items;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo recuperar el carrito guardado.", exception);
        }
    }

    public void guardar(String nombreUsuario, Map<String, Integer> items) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long usuarioId;
                try (PreparedStatement buscar = connection.prepareStatement(
                        "SELECT id FROM usuarios WHERE nombre_usuario = ? AND activo = TRUE")) {
                    buscar.setString(1, nombreUsuario);
                    try (ResultSet result = buscar.executeQuery()) {
                        if (!result.next()) {
                            throw new DataAccessException("No se encontró la cuenta de usuario para guardar el carrito.", null);
                        }
                        usuarioId = result.getLong(1);
                    }
                }
                try (PreparedStatement delete = connection.prepareStatement(
                        "DELETE FROM carrito_items WHERE usuario_id = ?")) {
                    delete.setLong(1, usuarioId);
                    delete.executeUpdate();
                }
                try (PreparedStatement insert = connection.prepareStatement("""
                        INSERT INTO carrito_items (usuario_id, producto_codigo, cantidad)
                        VALUES (?, ?, ?)
                        """)) {
                    for (Map.Entry<String, Integer> item : items.entrySet()) {
                        if (item.getValue() <= 0) {
                            throw new IllegalArgumentException("La cantidad del carrito debe ser positiva.");
                        }
                        insert.setLong(1, usuarioId);
                        insert.setString(2, item.getKey());
                        insert.setInt(3, item.getValue());
                        insert.addBatch();
                    }
                    insert.executeBatch();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    exception.addSuppressed(rollbackError);
                }
                throw exception;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo guardar el carrito.", exception);
        }
    }
}
