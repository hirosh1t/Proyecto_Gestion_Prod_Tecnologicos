package app.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class Venta {

    private final String numeroVenta;
    private final Cliente cliente;
    private final LocalDateTime fecha;
    private final List<DetalleVenta> detalles = new ArrayList<>();

    public Venta(String numeroVenta, Cliente cliente) {
        if (numeroVenta == null || numeroVenta.isBlank())
            throw new IllegalArgumentException("Número de venta vacío");
        if (cliente == null)
            throw new IllegalArgumentException("Cliente nulo");
        this.numeroVenta = numeroVenta.trim();
        this.cliente = cliente;
        this.fecha = LocalDateTime.now();
    }

    public static String numeroDe(int correlativo) {
        return String.format(Locale.ROOT, "V-%04d", correlativo);
    }

    public String getNumeroVenta() { return numeroVenta; }
    public Cliente getCliente() { return cliente; }
    public LocalDateTime getFecha() { return fecha; }

    public List<DetalleVenta> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    public int getTotalDetalles() {
        return detalles.size();
    }

    public BigDecimal getTotalPagar() {
        return detalles.stream()
                .map(DetalleVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Importes getImportes() {
        return Importes.desdeTotal(getTotalPagar());
    }

    public void agregarDetalle(Producto producto, int cantidad) {
        if (producto == null)
            throw new IllegalArgumentException("Producto nulo");
        for (DetalleVenta existente : detalles) {
            if (existente.getProducto().equals(producto)) {
                producto.reducirStock(cantidad);
                existente.aumentarCantidad(cantidad);
                return;
            }
        }
        DetalleVenta detalle = new DetalleVenta(producto, cantidad);
        producto.reducirStock(cantidad);
        detalles.add(detalle);
    }

    @Override
    public String toString() {
        return "Venta{numeroVenta='" + numeroVenta + "', cliente=" + cliente.getNombre()
                + ", fecha=" + fecha + ", detalles=" + detalles.size()
                + ", total=" + getTotalPagar() + "}";
    }
}
