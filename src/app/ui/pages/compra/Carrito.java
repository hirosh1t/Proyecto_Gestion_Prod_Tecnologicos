package app.ui.pages.compra;

import app.models.Producto;
import app.repositories.CarritoRepository;
import app.repositories.ProductoRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Carrito {

    private final CarritoRepository repositorio = new CarritoRepository();
    private final String usuario;
    private final Map<String, Integer> items = new LinkedHashMap<>();

    public Carrito(String usuario) {
        this.usuario = usuario;
    }

    public void cargar() {
        Map<String, Integer> guardados = repositorio.cargar(usuario);
        items.clear();
        items.putAll(guardados);
    }

    public int cantidad(String codigo) {
        return items.getOrDefault(codigo, 0);
    }

    public boolean estaVacio() {
        return items.isEmpty();
    }

    public Map<String, Integer> copia() {
        return new LinkedHashMap<>(items);
    }

    public void agregar(Producto producto, int unidades) {
        if (unidades <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        cambiar(producto, cantidad(producto.getCodigo()) + unidades);
    }

    public void cambiar(Producto producto, int unidades) {
        if (unidades <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        if (unidades > producto.getStock()) {
            throw new IllegalArgumentException("No hay stock suficiente. Disponible: " + producto.getStock() + ".");
        }
        Map<String, Integer> nuevos = copia();
        nuevos.put(producto.getCodigo(), unidades);
        guardar(nuevos);
    }

    public void quitar(String codigo) {
        Map<String, Integer> nuevos = copia();
        nuevos.remove(codigo);
        guardar(nuevos);
    }

    public void vaciar() {
        guardar(new LinkedHashMap<>());
    }

    public static List<LineaCarrito> detallar(Map<String, Integer> contenido, ProductoRepository productos) {
        List<LineaCarrito> lineas = new ArrayList<>();
        contenido.forEach((codigo, cantidad) -> lineas.add(
                new LineaCarrito(codigo, productos.buscarPorId(codigo).orElse(null), cantidad)));
        return lineas;
    }

    public static BigDecimal subtotal(List<LineaCarrito> lineas) {
        return lineas.stream().map(LineaCarrito::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void guardar(Map<String, Integer> nuevos) {
        repositorio.guardar(usuario, nuevos);
        items.clear();
        items.putAll(nuevos);
    }
}
