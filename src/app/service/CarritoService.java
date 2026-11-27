package app.service;

import java.sql.Connection;
import java.sql.SQLException;

import app.config.DatabaseConfig;
import app.exception.NotFoundException;
import app.model.Carrito;
import app.model.Producto;
import app.model.Sesion;
import app.repository.CarritoRepository;
import app.repository.ProductoRepository;

public class CarritoService {

    static final String SIN_STOCK = "No hay suficiente stock disponible";
    private static final String CANTIDAD_INVALIDA = "La cantidad debe ser un número mayor que cero";

    @FunctionalInterface
    private interface Cambio {
        void aplicar(Connection conexion) throws SQLException;
    }

    private final DatabaseConfig database;
    private final AuthService autenticacion;
    private final ProductoRepository productos;
    private final CarritoRepository carrito;

    public CarritoService(DatabaseConfig database, AuthService autenticacion, ProductoRepository productos,
            CarritoRepository carrito) {
        this.database = database;
        this.autenticacion = autenticacion;
        this.productos = productos;
        this.carrito = carrito;
    }

    public Carrito ver(Sesion sesion) {
        return modificar(sesion, c -> {
        });
    }

    public Carrito agregar(Sesion sesion, String codigo, Integer cantidad) {
        int unidades = exigirCantidad(cantidad);
        String normalizado = Producto.normalizarCodigo(codigo);
        return modificar(sesion, c -> {
            Producto producto = disponible(c, normalizado);
            long total = (long) carrito.cantidad(c, sesion.id(), normalizado) + unidades;
            guardarSiHayStock(c, sesion, producto, total);
        });
    }

    public Carrito cambiar(Sesion sesion, String codigo, Integer cantidad) {
        int unidades = exigirCantidad(cantidad);
        String normalizado = Producto.normalizarCodigo(codigo);
        return modificar(sesion, c -> {
            Producto producto = disponible(c, normalizado);
            if (carrito.cantidad(c, sesion.id(), normalizado) == 0)
                throw new NotFoundException("El producto no está en el carrito");
            guardarSiHayStock(c, sesion, producto, unidades);
        });
    }

    public Carrito quitar(Sesion sesion, String codigo) {
        return modificar(sesion, c -> carrito.quitar(c, sesion.id(), Producto.normalizarCodigo(codigo)));
    }

    public Carrito vaciar(Sesion sesion) {
        return modificar(sesion, c -> carrito.vaciar(c, sesion.id()));
    }

    public int unidades(Sesion sesion) {
        return database.transaccion(c -> carrito.unidades(c, sesion.id()));
    }

    private Carrito modificar(Sesion sesion, Cambio cambio) {
        return database.transaccion(c -> {
            autenticacion.exigirCliente(c, sesion);
            cambio.aplicar(c);
            return new Carrito(carrito.listar(c, sesion.id()));
        });
    }

    private Producto disponible(Connection c, String codigo) throws SQLException {
        return productos.bloquear(c, codigo)
                .filter(Producto::isActivo)
                .orElseThrow(() -> new NotFoundException("El producto ya no está disponible"));
    }

    private void guardarSiHayStock(Connection c, Sesion sesion, Producto producto, long cantidad)
            throws SQLException {
        if (cantidad > producto.getStock())
            throw new IllegalArgumentException(SIN_STOCK);
        carrito.guardar(c, sesion.id(), producto.getCodigo(), (int) cantidad);
    }

    private static int exigirCantidad(Integer cantidad) {
        if (cantidad == null || cantidad <= 0)
            throw new IllegalArgumentException(CANTIDAD_INVALIDA);
        return cantidad;
    }
}
