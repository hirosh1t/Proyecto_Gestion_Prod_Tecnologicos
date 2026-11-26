package app.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import app.model.Cliente;
import app.model.TipoDocumento;

public class ClienteRepository {

    private static final String COLUMNAS =
            "c.documento, c.tipo_documento, c.nombre, c.email, c.telefono, c.direccion";

    public boolean existeDocumentoOCorreo(Connection conexion, String documento, String correo)
            throws SQLException {
        String sql = """
                SELECT 1 FROM clientes WHERE upper(documento) = upper(?) OR lower(email) = ?
                UNION ALL
                SELECT 1 FROM usuarios WHERE correo = ?
                LIMIT 1
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, documento);
            consulta.setString(2, correo);
            consulta.setString(3, correo);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next();
            }
        }
    }

    public void insertar(Connection conexion, Cliente cliente, int usuarioId, Integer registradoPor)
            throws SQLException {
        String sql = """
                INSERT INTO clientes (documento, tipo_documento, nombre, email, telefono, usuario_id, registrado_por)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, cliente.getDocumento());
            consulta.setString(2, cliente.getTipoDocumento().name());
            consulta.setString(3, cliente.getNombre());
            consulta.setString(4, cliente.getEmail());
            consulta.setString(5, cliente.getTelefono());
            consulta.setInt(6, usuarioId);
            consulta.setObject(7, registradoPor);
            consulta.executeUpdate();
        }
    }

    public Optional<Cliente> buscarPorCuenta(Connection conexion, String correo) throws SQLException {
        String sql = "SELECT " + COLUMNAS
                + " FROM clientes c JOIN usuarios u ON u.id = c.usuario_id WHERE u.correo = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, correo);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next() ? Optional.of(leer(filas)) : Optional.empty();
            }
        }
    }

    public void actualizar(Connection conexion, Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET nombre = ?, telefono = ?, direccion = ? WHERE documento = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, cliente.getNombre());
            consulta.setString(2, cliente.getTelefono());
            consulta.setString(3, cliente.getDireccion());
            consulta.setString(4, cliente.getDocumento());
            consulta.executeUpdate();
        }
    }

    public List<Cliente> listar(Connection conexion) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM clientes c ORDER BY c.nombre";
        try (PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet filas = consulta.executeQuery()) {
            List<Cliente> clientes = new ArrayList<>();
            while (filas.next())
                clientes.add(leer(filas));
            return clientes;
        }
    }

    private static Cliente leer(ResultSet filas) throws SQLException {
        Cliente cliente = new Cliente(
                filas.getString("documento"),
                filas.getString("nombre"),
                filas.getString("telefono"));
        String tipo = filas.getString("tipo_documento");
        cliente.setTipoDocumento(tipo == null ? null : TipoDocumento.valueOf(tipo));
        cliente.setEmail(filas.getString("email"));
        cliente.setDireccion(filas.getString("direccion"));
        return cliente;
    }
}
