package app.models;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class Producto {

    private String codigo;
    private String nombre;
    private String especificacion;
    private String categoria;
    private BigDecimal precio;
    private int stock;
    private int stockMinimo;

    public Producto(String codigo, String nombre, String especificacion, BigDecimal precio, int stock) {
        this(codigo, nombre, especificacion, "General", precio, stock, 5);
    }

    public Producto(String codigo, String nombre, String especificacion, String categoria,
            BigDecimal precio, int stock, int stockMinimo) {
        setCodigo(codigo);
        setNombre(nombre);
        setEspecificacion(especificacion);
        setCategoria(categoria);
        setPrecio(precio);
        setStock(stock);
        setStockMinimo(stockMinimo);
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getEspecificacion() { return especificacion; }
    public String getCategoria() { return categoria; }
    public BigDecimal getPrecio() { return precio; }
    public int getStock() { return stock; }
    public int getStockMinimo() { return stockMinimo; }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank())
            throw new IllegalArgumentException("Código del producto vacío");
        this.codigo = codigo.trim();
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("Nombre del producto vacío");
        this.nombre = nombre.trim();
    }

    public void setEspecificacion(String especificacion) {
        if (especificacion == null || especificacion.isBlank())
            throw new IllegalArgumentException("Especificación del producto vacía");
        this.especificacion = especificacion.trim();
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.isBlank())
            throw new IllegalArgumentException("Categoría del producto vacía");
        this.categoria = categoria.trim();
    }

    public void setPrecio(BigDecimal precio) {
        if (precio == null || precio.signum() <= 0)
            throw new IllegalArgumentException("Precio inválido");
        BigDecimal precioRedondeado = precio.setScale(2, RoundingMode.HALF_UP);
        if (precioRedondeado.signum() <= 0) {
            throw new IllegalArgumentException("El precio debe ser al menos 0.01.");
        }
        this.precio = precioRedondeado;
    }

    public void setStock(int stock) {
        if (stock < 0)
            throw new IllegalArgumentException("Stock inválido");
        this.stock = stock;
    }

    public void setStockMinimo(int stockMinimo) {
        if (stockMinimo < 0)
            throw new IllegalArgumentException("Stock mínimo inválido");
        this.stockMinimo = stockMinimo;
    }


    public void aumentarStock(int cantidad) {
        if (cantidad <= 0)
            throw new IllegalArgumentException("Cantidad inválida");
        this.stock = Math.addExact(this.stock, cantidad);
    }

    public void reducirStock(int cantidad) {
        if (cantidad <= 0)
            throw new IllegalArgumentException("Cantidad inválida");
        if (cantidad > stock)
            throw new IllegalArgumentException("Stock insuficiente");
        this.stock -= cantidad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Producto)) return false;
        return codigo.equals(((Producto) o).codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return "Producto{codigo='" + codigo + "', nombre='" + nombre
                + "', precio=" + precio + ", stock=" + stock + "}";
    }
}
