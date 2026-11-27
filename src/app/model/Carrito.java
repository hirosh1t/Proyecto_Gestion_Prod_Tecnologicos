package app.model;

import java.math.BigDecimal;
import java.util.List;

public record Carrito(List<DetalleVenta> detalles) {

    public Importes importes() {
        BigDecimal total = detalles.stream()
                .map(DetalleVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Importes.desdeTotal(total);
    }

    public int unidades() {
        return detalles.stream().mapToInt(DetalleVenta::getCantidad).sum();
    }
}
