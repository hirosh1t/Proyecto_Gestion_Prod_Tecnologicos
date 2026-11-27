package app.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import app.config.DatabaseConfig;
import app.exception.NotFoundException;
import app.model.Carrito;
import app.model.Cliente;
import app.model.DetalleVenta;
import app.model.Pedido;
import app.model.Producto;
import app.model.Sesion;
import app.model.Venta;
import app.repository.CarritoRepository;
import app.repository.ProductoRepository;
import app.repository.VentaRepository;

public class VentaService {

    private static final String PAGADO = "PAGADO";
    private static final String CARRITO_VACIO = "El carrito está vacío";
    private static final String CARRITO_CAMBIADO = "El carrito cambió. Revise los montos antes de confirmar";

    private final DatabaseConfig database;
    private final AuthService autenticacion;
    private final ProductoRepository productos;
    private final CarritoRepository carrito;
    private final VentaRepository ventas;

    public VentaService(DatabaseConfig database, AuthService autenticacion, ProductoRepository productos,
            CarritoRepository carrito, VentaRepository ventas) {
        this.database = database;
        this.autenticacion = autenticacion;
        this.productos = productos;
        this.carrito = carrito;
        this.ventas = ventas;
    }

    public String confirmar(Sesion sesion, BigDecimal totalRevisado) {
        return database.transaccion(c -> {
            Cliente cliente = autenticacion.exigirCliente(c, sesion);
            List<DetalleVenta> detalles = carrito.bloquear(c, sesion.id());
            validar(detalles, totalRevisado);

            int correlativo = ventas.reservarCorrelativo(c);
            Venta venta = new Venta(Venta.numeroDe(correlativo), cliente);
            detalles.forEach(detalle -> venta.agregarDetalle(detalle.getProducto(), detalle.getCantidad()));
            ventas.insertar(c, correlativo, venta, PAGADO);
            for (DetalleVenta detalle : venta.getDetalles()) {
                Producto producto = detalle.getProducto();
                productos.cambiarStock(c, producto.getCodigo(), producto.getStock());
            }
            carrito.vaciar(c, sesion.id());
            return venta.getNumeroVenta();
        });
    }

    public List<Pedido> pedidos(Sesion sesion) {
        return database.transaccion(c -> ventas.listar(c, autenticacion.exigirCliente(c, sesion).getDocumento()));
    }

    public Pedido pedido(Sesion sesion, String numero) {
        String normalizado = numero.trim().toUpperCase(Locale.ROOT);
        return database.transaccion(c -> ventas
                .buscar(c, autenticacion.exigirCliente(c, sesion).getDocumento(), normalizado)
                .orElseThrow(() -> new NotFoundException("El pedido no existe")));
    }

    private static void validar(List<DetalleVenta> detalles, BigDecimal totalRevisado) {
        if (detalles.isEmpty())
            throw new IllegalArgumentException(CARRITO_VACIO);
        for (DetalleVenta detalle : detalles) {
            Producto producto = detalle.getProducto();
            if (!producto.isActivo())
                throw new IllegalArgumentException(
                        "«" + producto.getNombre() + "» ya no está disponible. Quítelo del carrito");
            if (detalle.getCantidad() > producto.getStock())
                throw new IllegalArgumentException(CarritoService.SIN_STOCK + ": " + producto.getNombre());
        }
        if (totalRevisado == null || new Carrito(detalles).importes().total().compareTo(totalRevisado) != 0)
            throw new IllegalArgumentException(CARRITO_CAMBIADO);
    }
}
