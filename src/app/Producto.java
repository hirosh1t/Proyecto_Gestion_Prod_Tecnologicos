package app;

import java.math.BigDecimal;
import java.util.Objects;

public class Producto {

    private String codigo;
    private String nombre;
    private String especificacion;
    private BigDecimal precio;
    private int stock;

    public Producto(String codigo, String nombre, String especificacion, BigDecimal precio, int stock) {
        setCodigo(codigo);
        setNombre(nombre);
        setEspecificacion(especificacion);
        setPrecio(precio);
        setStock(stock);
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getEspecificacion() { return especificacion; }
    public BigDecimal getPrecio() { return precio; }
    public int getStock() { return stock; }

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

    public void setPrecio(BigDecimal precio) {
        if (precio == null || precio.signum() <= 0)
            throw new IllegalArgumentException("Precio inválido");
        this.precio = precio;
    }

    public void setStock(int stock) {
        if (stock < 0)
            throw new IllegalArgumentException("Stock inválido");
        this.stock = stock;
    }


    public void aumentarStock(int cantidad) {
        if (cantidad <= 0)
            throw new IllegalArgumentException("Cantidad inválida");
        this.stock += cantidad;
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
