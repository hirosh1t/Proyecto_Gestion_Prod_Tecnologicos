package app.services;

import app.models.Cliente;
import app.models.Producto;
import app.models.Venta;
import app.repositories.ClienteRepository;
import app.repositories.ProductoRepository;
import app.repositories.VentaRepository;

import java.util.Map;
import java.math.BigDecimal;

public final class ServicioVenta {

    private final ClienteRepository clientes;
    private final ProductoRepository productos;
    private final VentaRepository ventas;

    public ServicioVenta(ClienteRepository clientes, ProductoRepository productos, VentaRepository ventas) {
        this.clientes = clientes;
        this.productos = productos;
        this.ventas = ventas;
    }

    public Venta registrar(String documentoCliente, Map<String, Integer> cantidades) {
        return registrar(documentoCliente, cantidades, "", BigDecimal.ZERO);
    }

    public Venta registrar(String documentoCliente, Map<String, Integer> cantidades,
            String direccionEnvio, BigDecimal costoEnvio) {
        if (cantidades == null || cantidades.isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un producto antes de confirmar la venta.");
        }
        Cliente cliente = clientes.buscarPorId(documentoCliente)
                .orElseThrow(() -> new IllegalArgumentException("El cliente seleccionado ya no existe."));
        Venta venta = new Venta(ventas.siguienteNumeroVenta(), cliente,
                direccionEnvio, costoEnvio);
        for (Map.Entry<String, Integer> linea : cantidades.entrySet()) {
            Producto producto = productos.buscarPorId(linea.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("El producto " + linea.getKey() + " ya no está disponible."));
            venta.agregarDetalle(producto, linea.getValue());
        }
        ventas.registrar(venta);
        return venta;
    }
}
