package app.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import app.model.DetalleVenta;

public class CarritoRepository {

    private static final String SELECCION = "SELECT i.cantidad, " + ProductoRepository.COLUMNAS
            + ProductoRepository.ORIGEN
            + " JOIN carrito_items i ON i.producto_id = p.id WHERE i.sesion_id = ?";

    public List<DetalleVenta> listar(Connection conexion, UUID sesionId) throws SQLException {
        return consultar(conexion, SELECCION + " ORDER BY i.agregado_en, p.id", sesionId);
    }

    public List<DetalleVenta> bloquear(Connection conexion, UUID sesionId) throws SQLException {
        return consultar(conexion, SELECCION + " ORDER BY p.id FOR UPDATE OF i, p", sesionId);
    }

    public int cantidad(Connection conexion, UUID sesionId, String codigo) throws SQLException {
        String sql = """
                SELECT i.cantidad
                FROM carrito_items i
                JOIN productos p ON p.id = i.producto_id
                WHERE i.sesion_id = ? AND p.codigo = ?
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, sesionId);
            consulta.setString(2, codigo);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next() ? filas.getInt("cantidad") : 0;
            }
        }
    }

    public int unidades(Connection conexion, UUID sesionId) throws SQLException {
        String sql = "SELECT COALESCE(sum(cantidad), 0) FROM carrito_items WHERE sesion_id = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, sesionId);
            try (ResultSet filas = consulta.executeQuery()) {
                filas.next();
                return filas.getInt(1);
            }
        }
    }

    public void guardar(Connection conexion, UUID sesionId, String codigo, int cantidad) throws SQLException {
        String sql = """
                INSERT INTO carrito_items (sesion_id, producto_id, cantidad)
                SELECT ?, id, ? FROM productos WHERE codigo = ?
                ON CONFLICT (sesion_id, producto_id) DO UPDATE SET cantidad = EXCLUDED.cantidad
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, sesionId);
            consulta.setInt(2, cantidad);
            consulta.setString(3, codigo);
            consulta.executeUpdate();
        }
    }

    public void quitar(Connection conexion, UUID sesionId, String codigo) throws SQLException {
        String sql = """
                DELETE FROM carrito_items i
                USING productos p
                WHERE p.id = i.producto_id AND i.sesion_id = ? AND p.codigo = ?
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, sesionId);
            consulta.setString(2, codigo);
            consulta.executeUpdate();
        }
    }

    public void vaciar(Connection conexion, UUID sesionId) throws SQLException {
        String sql = "DELETE FROM carrito_items WHERE sesion_id = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, sesionId);
            consulta.executeUpdate();
        }
    }

    public void vaciarDelUsuario(Connection conexion, int usuarioId) throws SQLException {
        String sql = """
                DELETE FROM carrito_items i
                USING sesiones s
                WHERE s.id = i.sesion_id AND s.usuario_id = ?
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, usuarioId);
            consulta.executeUpdate();
        }
    }

    private static List<DetalleVenta> consultar(Connection conexion, String sql, UUID sesionId)
            throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, sesionId);
            try (ResultSet filas = consulta.executeQuery()) {
                List<DetalleVenta> detalles = new ArrayList<>();
                while (filas.next())
                    detalles.add(new DetalleVenta(ProductoRepository.leer(filas), filas.getInt("cantidad")));
                return detalles;
            }
        }
    }
}
