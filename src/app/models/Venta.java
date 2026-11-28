package app.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Venta {

    private final String numeroVenta;
    private final Cliente cliente;
    private final LocalDateTime fecha;
    private final String direccionEnvio;
    private final BigDecimal costoEnvio;
    private final List<DetalleVenta> detalles = new ArrayList<>();

    public Venta(String numeroVenta, Cliente cliente) {
        this(numeroVenta, cliente, "", BigDecimal.ZERO);
    }

    public Venta(String numeroVenta, Cliente cliente, String direccionEnvio, BigDecimal costoEnvio) {
        if (numeroVenta == null || numeroVenta.isBlank())
            throw new IllegalArgumentException("Número de venta vacío");
        if (cliente == null)
            throw new IllegalArgumentException("Cliente nulo");
        if (costoEnvio == null || costoEnvio.signum() < 0)
            throw new IllegalArgumentException("Costo de envío inválido");
        this.numeroVenta = numeroVenta.trim();
        this.cliente = cliente;
        this.fecha = LocalDateTime.now();
        this.direccionEnvio = direccionEnvio == null ? "" : direccionEnvio.trim();
        this.costoEnvio = costoEnvio;
    }

    public String getNumeroVenta() { return numeroVenta; }
    public Cliente getCliente() { return cliente; }
    public LocalDateTime getFecha() { return fecha; }
    public String getDireccionEnvio() { return direccionEnvio; }
    public BigDecimal getCostoEnvio() { return costoEnvio; }

    public List<DetalleVenta> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    public int getTotalDetalles() {
        return detalles.size();
    }

    public BigDecimal getTotalPagar() {
        return detalles.stream()
                .map(DetalleVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .add(costoEnvio);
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
