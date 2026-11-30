package app.ui.pages.compra;

import app.models.Producto;

import java.math.BigDecimal;

public record LineaCarrito(String codigo, Producto producto, int cantidad) {

    public boolean disponible() {
        return producto != null;
    }

    public String nombre() {
        return disponible() ? producto.getNombre() : "Producto no disponible (" + codigo + ")";
    }

    public BigDecimal subtotal() {
        return disponible() ? producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)) : BigDecimal.ZERO;
    }
}
