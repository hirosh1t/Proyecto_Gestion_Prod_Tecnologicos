package app.models;

import java.math.BigDecimal;
public class DetalleVenta {

    private final Producto producto;
    private int cantidad;
    private final BigDecimal precioUnitario;

    public DetalleVenta(Producto producto, int cantidad) {
        if (producto == null)
            throw new IllegalArgumentException("Producto nulo");
        if (cantidad <= 0)
            throw new IllegalArgumentException("Cantidad inválida");
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecio();
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }

    public void aumentarCantidad(int cantidad) {
        if (cantidad <= 0)
            throw new IllegalArgumentException("Cantidad inválida");
        this.cantidad = Math.addExact(this.cantidad, cantidad);
    }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    @Override
    public String toString() {
        return "DetalleVenta{producto=" + producto.getCodigo() + ", cantidad=" + cantidad
                + ", precioUnitario=" + precioUnitario + ", subtotal=" + getSubtotal() + "}";
    }
}
