package app.repositories;

import app.data.DatabaseConnection;
import app.models.DetalleVenta;
import app.models.ProductoVendido;
import app.models.RegistroVenta;
import app.models.Venta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class VentaRepository {

    public String siguienteNumeroVenta() {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT 'V-' || LPAD(nextval('venta_numero_seq')::TEXT, 4, '0')");
                ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getString(1);
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo generar el correlativo de la venta.", exception);
        }
    }

    public void registrar(Venta venta) {
        if (venta.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("No se puede registrar una venta sin productos.");
        }
        String insertVenta = """
                INSERT INTO ventas (numero_venta, cliente_documento, fecha, total, direccion_envio, costo_envio)
                VALUES (?, ?, ?, ?, ?, ?) RETURNING id
                """;
        String actualizarStock = """
                UPDATE productos SET stock = stock - ?
                WHERE codigo = ? AND activo = TRUE AND stock >= ?
                """;
        String insertDetalle = """
                INSERT INTO detalle_venta
                    (venta_id, producto_codigo, nombre_producto, cantidad, precio_unitario, subtotal)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long ventaId;
                try (PreparedStatement statement = connection.prepareStatement(insertVenta)) {
                    statement.setString(1, venta.getNumeroVenta());
                    statement.setString(2, venta.getCliente().getDocumento());
                    statement.setTimestamp(3, java.sql.Timestamp.valueOf(venta.getFecha()));
                    statement.setBigDecimal(4, venta.getTotalPagar());
                    statement.setString(5, venta.getDireccionEnvio());
                    statement.setBigDecimal(6, venta.getCostoEnvio());
                    try (ResultSet result = statement.executeQuery()) {
                        result.next();
                        ventaId = result.getLong(1);
                    }
                }

                for (DetalleVenta detalle : venta.getDetalles()) {
                    try (PreparedStatement statement = connection.prepareStatement(actualizarStock)) {
                        statement.setInt(1, detalle.getCantidad());
                        statement.setString(2, detalle.getProducto().getCodigo());
                        statement.setInt(3, detalle.getCantidad());
                        if (statement.executeUpdate() != 1) {
                            throw new SQLException("Stock insuficiente o producto inactivo: "
                                    + detalle.getProducto().getNombre());
                        }
                    }
                    try (PreparedStatement statement = connection.prepareStatement(insertDetalle)) {
                        statement.setLong(1, ventaId);
                        statement.setString(2, detalle.getProducto().getCodigo());
                        statement.setString(3, detalle.getProducto().getNombre());
                        statement.setInt(4, detalle.getCantidad());
                        statement.setBigDecimal(5, detalle.getPrecioUnitario());
                        statement.setBigDecimal(6, detalle.getSubtotal());
                        statement.executeUpdate();
                    }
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
            throw new DataAccessException("No se pudo completar la venta; se revirtieron sus cambios.", exception);
        }
    }

    public List<RegistroVenta> listarPorPeriodo(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new IllegalArgumentException("El rango de fechas no es válido.");
        }
        String sql = """
                SELECT v.numero_venta, c.nombre AS cliente, v.fecha, v.total
                FROM ventas v JOIN clientes c ON c.documento = v.cliente_documento
                WHERE v.fecha >= ? AND v.fecha < ?
                ORDER BY v.fecha DESC
                """;
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, java.sql.Timestamp.valueOf(desde.atStartOfDay()));
            statement.setTimestamp(2, java.sql.Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));
            try (ResultSet result = statement.executeQuery()) {
                List<RegistroVenta> ventas = new ArrayList<>();
                while (result.next()) {
                    ventas.add(new RegistroVenta(result.getString("numero_venta"),
                            result.getString("cliente"), result.getTimestamp("fecha").toLocalDateTime(),
                            result.getBigDecimal("total")));
                }
                return ventas;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo consultar el reporte de ventas.", exception);
        }
    }

    public List<RegistroVenta> listarHistorialCliente(String documento) {
        String sql = """
                SELECT v.numero_venta, c.nombre AS cliente, v.fecha, v.total
                FROM ventas v JOIN clientes c ON c.documento = v.cliente_documento
                WHERE v.cliente_documento = ?
                ORDER BY v.fecha DESC
                """;
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, documento);
            try (ResultSet result = statement.executeQuery()) {
                List<RegistroVenta> historial = new ArrayList<>();
                while (result.next()) {
                    historial.add(new RegistroVenta(result.getString("numero_venta"),
                            result.getString("cliente"), result.getTimestamp("fecha").toLocalDateTime(),
                            result.getBigDecimal("total")));
                }
                return historial;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo consultar el historial del cliente.", exception);
        }
    }

    public List<ProductoVendido> listarProductosMasVendidos(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new IllegalArgumentException("El rango de fechas no es válido.");
        }
        String sql = """
                SELECT d.producto_codigo, d.nombre_producto,
                       SUM(d.cantidad) AS unidades, SUM(d.subtotal) AS importe
                FROM detalle_venta d JOIN ventas v ON v.id = d.venta_id
                WHERE v.fecha >= ? AND v.fecha < ?
                GROUP BY d.producto_codigo, d.nombre_producto
                ORDER BY unidades DESC, importe DESC
                """;
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, java.sql.Timestamp.valueOf(desde.atStartOfDay()));
            statement.setTimestamp(2, java.sql.Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));
            try (ResultSet result = statement.executeQuery()) {
                List<ProductoVendido> productos = new ArrayList<>();
                while (result.next()) {
                    productos.add(new ProductoVendido(result.getString("producto_codigo"),
                            result.getString("nombre_producto"), result.getLong("unidades"),
                            result.getBigDecimal("importe")));
                }
                return productos;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo consultar el reporte de productos vendidos.", exception);
        }
    }
}
