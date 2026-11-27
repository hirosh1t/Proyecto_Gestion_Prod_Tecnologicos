package app.export;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

import app.model.ClienteConsumo;
import app.model.Producto;
import app.model.ProductoVendido;
import app.model.ReporteVentas;

public final class Tablas {

    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MOMENTO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Tablas() {
    }

    public static Tabla ventas(ReporteVentas reporte) {
        return new Tabla(
                "ventas-" + reporte.desde() + "-a-" + reporte.hasta(),
                "Reporte de ventas",
                List.of(
                        "Periodo: " + DIA.format(reporte.desde()) + " al " + DIA.format(reporte.hasta()),
                        "Pedidos: " + reporte.pedidos(),
                        "Ingresos: S/ " + monto(reporte.ingresos())),
                List.of("Pedido", "Fecha", "Cliente", "Total (S/)"),
                reporte.ventas().stream()
                        .map(venta -> List.of(
                                venta.numero(),
                                MOMENTO.format(venta.fecha()),
                                venta.cliente(),
                                monto(venta.total())))
                        .toList());
    }

    public static Tabla masVendidos(List<ProductoVendido> productos) {
        return new Tabla(
                "productos-mas-vendidos",
                "Productos más vendidos",
                List.of("Ordenados por unidades vendidas"),
                List.of("Puesto", "Código SKU", "Producto", "Unidades", "Ingresos (S/)"),
                productos.stream()
                        .map(producto -> List.of(
                                String.valueOf(producto.puesto()),
                                producto.codigo(),
                                producto.nombre(),
                                String.valueOf(producto.unidades()),
                                monto(producto.ingresos())))
                        .toList());
    }

    public static Tabla clientes(List<ClienteConsumo> clientes) {
        return new Tabla(
                "clientes",
                "Clientes y consumo acumulado",
                List.of("Clientes registrados: " + clientes.size()),
                List.of("Tipo", "Documento", "Nombre", "Correo", "Teléfono", "Pedidos", "Total comprado (S/)"),
                clientes.stream()
                        .map(cliente -> List.of(
                                Objects.toString(cliente.tipoDocumento(), ""),
                                cliente.documento(),
                                cliente.nombre(),
                                Objects.toString(cliente.email(), ""),
                                cliente.telefono(),
                                String.valueOf(cliente.pedidos()),
                                monto(cliente.consumo())))
                        .toList());
    }

    public static Tabla inventario(List<Producto> productos) {
        return new Tabla(
                "inventario",
                "Inventario de productos",
                List.of("Productos: " + productos.size()),
                List.of("Código SKU", "Producto", "Categoría", "Precio (S/)", "Stock", "Estado"),
                productos.stream()
                        .map(producto -> List.of(
                                producto.getCodigo(),
                                producto.getNombre(),
                                producto.getCategoria().nombre(),
                                monto(producto.getPrecio()),
                                String.valueOf(producto.getStock()),
                                producto.isActivo() ? "Activo" : "Inactivo"))
                        .toList());
    }

    private static String monto(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
