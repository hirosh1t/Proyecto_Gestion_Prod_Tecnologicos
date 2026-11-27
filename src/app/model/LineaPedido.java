package app.model;

import java.math.BigDecimal;

public record LineaPedido(String codigo, String nombre, BigDecimal precioUnitario, int cantidad,
        BigDecimal subtotal) {
}
