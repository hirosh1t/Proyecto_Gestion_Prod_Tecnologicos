package app.dto;

import java.math.BigDecimal;
import java.util.List;

import app.model.Carrito;
import app.model.DetalleVenta;
import app.model.Importes;
import app.model.Producto;

public record CarritoResponse(List<Item> items, int unidades, BigDecimal base, BigDecimal igv, BigDecimal total,
        boolean listo) {

    public record Item(String codigo, String nombre, String imagen, BigDecimal precio, int cantidad,
            BigDecimal subtotal, int stock, String problema) {

        private static Item desde(DetalleVenta detalle) {
            Producto producto = detalle.getProducto();
            return new Item(
                    producto.getCodigo(),
                    producto.getNombre(),
                    producto.getImagen(),
                    detalle.getPrecioUnitario(),
                    detalle.getCantidad(),
                    detalle.getSubtotal(),
                    producto.getStock(),
                    problemaDe(producto, detalle.getCantidad()));
        }

        private static String problemaDe(Producto producto, int cantidad) {
            if (!producto.isActivo())
                return "Ya no está disponible. Quítelo del carrito.";
            if (producto.getStock() == 0)
                return "Agotado. Quítelo del carrito.";
            return cantidad > producto.getStock() ? "Solo quedan " + producto.getStock() + " unidades." : null;
        }
    }

    public static CarritoResponse desde(Carrito carrito) {
        List<Item> items = carrito.detalles().stream().map(Item::desde).toList();
        Importes importes = carrito.importes();
        boolean listo = !items.isEmpty() && items.stream().allMatch(item -> item.problema() == null);
        return new CarritoResponse(
                items, carrito.unidades(), importes.base(), importes.igv(), importes.total(), listo);
    }
}
