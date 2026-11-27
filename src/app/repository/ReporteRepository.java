package app.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import app.model.ClienteConsumo;
import app.model.ProductoVendido;
import app.model.TipoDocumento;
import app.model.VentaResumen;

public class ReporteRepository {

    public List<VentaResumen> ventas(Connection conexion, LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = """
                SELECT numero, fecha AT TIME ZONE 'America/Lima' AS fecha_local, cliente_nombre, total
                FROM ventas
                WHERE fecha >= ?::timestamp AT TIME ZONE 'America/Lima'
                  AND fecha < ?::timestamp AT TIME ZONE 'America/Lima'
                ORDER BY correlativo
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, desde.atStartOfDay());
            consulta.setObject(2, hasta.plusDays(1).atStartOfDay());
            try (ResultSet filas = consulta.executeQuery()) {
                List<VentaResumen> ventas = new ArrayList<>();
                while (filas.next())
                    ventas.add(new VentaResumen(
                            filas.getString("numero"),
                            filas.getObject("fecha_local", LocalDateTime.class),
                            filas.getString("cliente_nombre"),
                            filas.getBigDecimal("total")));
                return ventas;
            }
        }
    }

    public List<ProductoVendido> masVendidos(Connection conexion) throws SQLException {
        String sql = """
                SELECT p.codigo, p.nombre, sum(d.cantidad) AS unidades, sum(d.subtotal) AS ingresos
                FROM detalle_ventas d
                JOIN productos p ON p.id = d.producto_id
                GROUP BY p.id
                ORDER BY unidades DESC, ingresos DESC, p.codigo
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet filas = consulta.executeQuery()) {
            List<ProductoVendido> productos = new ArrayList<>();
            while (filas.next())
                productos.add(new ProductoVendido(
                        productos.size() + 1,
                        filas.getString("codigo"),
                        filas.getString("nombre"),
                        filas.getLong("unidades"),
                        filas.getBigDecimal("ingresos")));
            return productos;
        }
    }

    public List<ClienteConsumo> consumoPorCliente(Connection conexion) throws SQLException {
        String sql = """
                SELECT c.documento, c.tipo_documento, c.nombre, c.email, c.telefono,
                       count(v.id) AS pedidos, COALESCE(sum(v.total), 0.00) AS consumo
                FROM clientes c
                LEFT JOIN ventas v ON v.documento = c.documento
                GROUP BY c.documento
                ORDER BY c.nombre
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet filas = consulta.executeQuery()) {
            List<ClienteConsumo> clientes = new ArrayList<>();
            while (filas.next()) {
                String tipo = filas.getString("tipo_documento");
                clientes.add(new ClienteConsumo(
                        filas.getString("documento"),
                        tipo == null ? null : TipoDocumento.valueOf(tipo),
                        filas.getString("nombre"),
                        filas.getString("email"),
                        filas.getString("telefono"),
                        filas.getLong("pedidos"),
                        filas.getBigDecimal("consumo")));
            }
            return clientes;
        }
    }
}
