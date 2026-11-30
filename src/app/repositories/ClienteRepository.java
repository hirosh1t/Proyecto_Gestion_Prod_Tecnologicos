package app.repositories;

import app.data.DatabaseConnection;
import app.models.Cliente;
import app.models.ResumenCliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ClienteRepository implements CrudRepository<Cliente, String> {

    @Override
    public List<Cliente> listar() {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT documento, tipo_documento, nombre, telefono, correo, direccion FROM clientes ORDER BY nombre");
                ResultSet result = statement.executeQuery()) {
            List<Cliente> clientes = new ArrayList<>();
            while (result.next()) {
                clientes.add(mapear(result));
            }
            return clientes;
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo consultar el registro de clientes.", exception);
        }
    }

    @Override
    public Optional<Cliente> buscarPorId(String documento) {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT documento, tipo_documento, nombre, telefono, correo, direccion FROM clientes WHERE documento = ?")) {
            statement.setString(1, documento);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapear(result)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo consultar el cliente.", exception);
        }
    }

    public Optional<Cliente> buscarPorCorreo(String correo) {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement("""
                        SELECT documento, tipo_documento, nombre, telefono, correo, direccion
                        FROM clientes WHERE LOWER(correo) = LOWER(?)
                        """)) {
            statement.setString(1, correo);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapear(result)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo consultar el perfil del cliente.", exception);
        }
    }

    public List<ResumenCliente> listarResumenCompras() {
        String sql = """
                SELECT c.documento, c.tipo_documento, c.nombre, c.telefono, c.correo, c.direccion,
                       COUNT(v.id) AS compras, COALESCE(SUM(v.total), 0) AS total_comprado
                FROM clientes c LEFT JOIN ventas v ON v.cliente_documento = c.documento
                GROUP BY c.documento, c.tipo_documento, c.nombre, c.telefono, c.correo, c.direccion
                ORDER BY total_comprado DESC, c.nombre
                """;
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            List<ResumenCliente> resumen = new ArrayList<>();
            while (result.next()) {
                resumen.add(new ResumenCliente(mapear(result), result.getLong("compras"),
                        result.getBigDecimal("total_comprado")));
            }
            return resumen;
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo consultar el resumen de consumo de los clientes.", exception);
        }
    }

    @Override
    public void crear(Cliente cliente) {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement("""
                        INSERT INTO clientes (documento, tipo_documento, nombre, telefono, correo, direccion)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """)) {
            completar(statement, cliente);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo registrar el cliente. Verifica que el documento y el correo no estén repetidos.", exception);
        }
    }

    @Override
    public void actualizar(Cliente cliente) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement cuenta = connection.prepareStatement(
                        "SELECT usuario_id FROM clientes WHERE documento = ?")) {
                    cuenta.setString(1, cliente.getDocumento());
                    try (ResultSet result = cuenta.executeQuery()) {
                        if (!result.next()) {
                            throw new DataAccessException("El cliente no existe.", null);
                        }
                        long usuarioId = result.getLong(1);
                        if (!result.wasNull()) {
                            if (cliente.getCorreo() == null) {
                                throw new IllegalArgumentException("La cuenta asociada requiere un correo electrónico.");
                            }
                            try (PreparedStatement actualizarUsuario = connection.prepareStatement(
                                    "UPDATE usuarios SET nombre_usuario = ?, nombre_completo = ?, correo = ? WHERE id = ?")) {
                                actualizarUsuario.setString(1, cliente.getCorreo());
                                actualizarUsuario.setString(2, cliente.getNombre());
                                actualizarUsuario.setString(3, cliente.getCorreo());
                                actualizarUsuario.setLong(4, usuarioId);
                                actualizarUsuario.executeUpdate();
                            }
                        }
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement("""
                        UPDATE clientes SET tipo_documento = ?, nombre = ?, telefono = ?, correo = ?, direccion = ?
                        WHERE documento = ?
                        """)) {
                    statement.setString(1, cliente.getTipoDocumento());
                    statement.setString(2, cliente.getNombre());
                    statement.setString(3, cliente.getTelefono());
                    statement.setString(4, cliente.getCorreo());
                    statement.setString(5, cliente.getDireccion());
                    statement.setString(6, cliente.getDocumento());
                    if (statement.executeUpdate() == 0) {
                        throw new DataAccessException("El cliente no existe.", null);
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo actualizar el cliente.", exception);
        }
    }

    @Override
    public void eliminar(String documento) {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM clientes WHERE documento = ? AND usuario_id IS NULL")) {
            statement.setString(1, documento);
            if (statement.executeUpdate() == 0) {
                throw new DataAccessException("El cliente no existe o tiene una cuenta asociada.", null);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo eliminar el cliente. Puede tener ventas asociadas.", exception);
        }
    }

    private static void completar(PreparedStatement statement, Cliente cliente) throws SQLException {
        statement.setString(1, cliente.getDocumento());
        statement.setString(2, cliente.getTipoDocumento());
        statement.setString(3, cliente.getNombre());
        statement.setString(4, cliente.getTelefono());
        statement.setString(5, cliente.getCorreo());
        statement.setString(6, cliente.getDireccion());
    }

    private static Cliente mapear(ResultSet result) throws SQLException {
        return new Cliente(result.getString("documento"), result.getString("tipo_documento"),
                result.getString("nombre"), result.getString("telefono"), result.getString("correo"),
                result.getString("direccion"));
    }

    private static void rollback(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }
}
