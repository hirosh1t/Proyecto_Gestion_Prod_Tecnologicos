package app.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import app.model.Cliente;
import app.model.DetalleVenta;
import app.model.Importes;
import app.model.LineaPedido;
import app.model.Pedido;
import app.model.TipoDocumento;
import app.model.Venta;

public class VentaRepository {

    private static final String SELECCION = """
            SELECT v.numero, v.fecha AT TIME ZONE 'America/Lima' AS fecha_local, v.estado,
                   v.documento, v.tipo_documento, v.cliente_nombre, v.cliente_email, v.cliente_telefono,
                   v.cliente_direccion, v.base, v.igv, v.total,
                   d.codigo, d.nombre, d.precio_unitario, d.cantidad, d.subtotal
            FROM ventas v
            JOIN detalle_ventas d ON d.venta_id = v.id
            WHERE v.documento = ?
            """;

    private static final String ORDEN = " ORDER BY v.correlativo DESC, lower(d.nombre), d.codigo";

    public int reservarCorrelativo(Connection conexion) throws SQLException {
        String bloqueo = "SELECT pg_advisory_xact_lock(hashtext('ventas.correlativo'))";
        try (PreparedStatement consulta = conexion.prepareStatement(bloqueo)) {
            consulta.execute();
        }
        String siguiente = "SELECT COALESCE(max(correlativo), 0) + 1 FROM ventas";
        try (PreparedStatement consulta = conexion.prepareStatement(siguiente);
             ResultSet filas = consulta.executeQuery()) {
            filas.next();
            return filas.getInt(1);
        }
    }

    public void insertar(Connection conexion, int correlativo, Venta venta, String estado) throws SQLException {
        insertarDetalles(conexion, insertarCabecera(conexion, correlativo, venta, estado), venta.getDetalles());
    }

    public List<Pedido> listar(Connection conexion, String documento) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(SELECCION + ORDEN)) {
            consulta.setString(1, documento);
            return leer(consulta);
        }
    }

    public Optional<Pedido> buscar(Connection conexion, String documento, String numero) throws SQLException {
        String sql = SELECCION + " AND v.numero = ?" + ORDEN;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, documento);
            consulta.setString(2, numero);
            return leer(consulta).stream().findFirst();
        }
    }

    private static int insertarCabecera(Connection conexion, int correlativo, Venta venta, String estado)
            throws SQLException {
        String sql = """
                INSERT INTO ventas (correlativo, numero, documento, tipo_documento, cliente_nombre, cliente_email,
                                    cliente_telefono, cliente_direccion, estado, base, igv, total)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        Cliente cliente = venta.getCliente();
        Importes importes = venta.getImportes();
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, correlativo);
            consulta.setString(2, venta.getNumeroVenta());
            consulta.setString(3, cliente.getDocumento());
            consulta.setString(4, cliente.getTipoDocumento() == null ? null : cliente.getTipoDocumento().name());
            consulta.setString(5, cliente.getNombre());
            consulta.setString(6, cliente.getEmail());
            consulta.setString(7, cliente.getTelefono());
            consulta.setString(8, cliente.getDireccion());
            consulta.setString(9, estado);
            consulta.setBigDecimal(10, importes.base());
            consulta.setBigDecimal(11, importes.igv());
            consulta.setBigDecimal(12, importes.total());
            try (ResultSet filas = consulta.executeQuery()) {
                filas.next();
                return filas.getInt("id");
            }
        }
    }

    private static void insertarDetalles(Connection conexion, int ventaId, List<DetalleVenta> detalles)
            throws SQLException {
        String sql = """
                INSERT INTO detalle_ventas (venta_id, producto_id, codigo, nombre, precio_unitario, cantidad, subtotal)
                SELECT ?, id, codigo, nombre, ?, ?, ? FROM productos WHERE codigo = ?
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            for (DetalleVenta detalle : detalles) {
                consulta.setInt(1, ventaId);
                consulta.setBigDecimal(2, detalle.getPrecioUnitario());
                consulta.setInt(3, detalle.getCantidad());
                consulta.setBigDecimal(4, detalle.getSubtotal());
                consulta.setString(5, detalle.getProducto().getCodigo());
                consulta.addBatch();
            }
            consulta.executeBatch();
        }
    }

    private static List<Pedido> leer(PreparedStatement consulta) throws SQLException {
        try (ResultSet filas = consulta.executeQuery()) {
            Map<String, Pedido> pedidos = new LinkedHashMap<>();
            while (filas.next()) {
                String numero = filas.getString("numero");
                Pedido pedido = pedidos.get(numero);
                if (pedido == null) {
                    pedido = cabecera(filas);
                    pedidos.put(numero, pedido);
                }
                pedido.lineas().add(new LineaPedido(
                        filas.getString("codigo"),
                        filas.getString("nombre"),
                        filas.getBigDecimal("precio_unitario"),
                        filas.getInt("cantidad"),
                        filas.getBigDecimal("subtotal")));
            }
            return List.copyOf(pedidos.values());
        }
    }

    private static Pedido cabecera(ResultSet filas) throws SQLException {
        Cliente cliente = new Cliente(
                filas.getString("documento"),
                filas.getString("cliente_nombre"),
                filas.getString("cliente_telefono"));
        String tipo = filas.getString("tipo_documento");
        cliente.setTipoDocumento(tipo == null ? null : TipoDocumento.valueOf(tipo));
        cliente.setEmail(filas.getString("cliente_email"));
        cliente.setDireccion(filas.getString("cliente_direccion"));
        return new Pedido(
                filas.getString("numero"),
                filas.getObject("fecha_local", LocalDateTime.class),
                filas.getString("estado"),
                cliente,
                new Importes(filas.getBigDecimal("base"), filas.getBigDecimal("igv"), filas.getBigDecimal("total")),
                new ArrayList<>());
    }
}
