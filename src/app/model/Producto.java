package app.model;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

public class Producto {

    public static final int STOCK_CRITICO = 5;

    private static final String VALOR_NEGATIVO = "El valor no puede ser negativo";
    private static final String FORMATO_CODIGO = "[A-Z0-9][A-Z0-9_-]{2,29}";
    private static final BigDecimal PRECIO_MAXIMO = new BigDecimal("99999999.99");
    private static final int STOCK_MAXIMO = 1_000_000;
    private static final int NOMBRE_MAXIMO = 120;
    private static final int ESPECIFICACION_MAXIMA = 2000;

    private String codigo;
    private String nombre;
    private String especificacion;
    private BigDecimal precio;
    private int stock;
    private Categoria categoria;
    private boolean activo = true;
    private String imagen;

    public Producto(String codigo, String nombre, String especificacion, BigDecimal precio, int stock) {
        setCodigo(codigo);
        setNombre(nombre);
        setEspecificacion(especificacion);
        setPrecio(precio);
        setStock(stock);
    }

    public static String normalizarCodigo(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase(Locale.ROOT);
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getEspecificacion() { return especificacion; }
    public BigDecimal getPrecio() { return precio; }
    public int getStock() { return stock; }
    public Categoria getCategoria() { return categoria; }
    public boolean isActivo() { return activo; }
    public String getImagen() { return imagen; }

    public boolean tieneStockCritico() {
        return stock <= STOCK_CRITICO;
    }

    public void setCodigo(String codigo) {
        String normalizado = normalizarCodigo(codigo);
        if (normalizado.isEmpty())
            throw new IllegalArgumentException("Código del producto vacío");
        if (!normalizado.matches(FORMATO_CODIGO))
            throw new IllegalArgumentException(
                    "Código SKU inválido: 3 a 30 letras, números, guion o guion bajo");
        this.codigo = normalizado;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("Nombre del producto vacío");
        if (nombre.trim().length() > NOMBRE_MAXIMO)
            throw new IllegalArgumentException("Nombre: máximo " + NOMBRE_MAXIMO + " caracteres");
        this.nombre = nombre.trim();
    }

    public void setEspecificacion(String especificacion) {
        if (especificacion == null || especificacion.isBlank())
            throw new IllegalArgumentException("Especificación del producto vacía");
        if (especificacion.trim().length() > ESPECIFICACION_MAXIMA)
            throw new IllegalArgumentException(
                    "Especificación: máximo " + ESPECIFICACION_MAXIMA + " caracteres");
        this.especificacion = especificacion.trim();
    }

    public void setPrecio(BigDecimal precio) {
        if (precio == null)
            throw new IllegalArgumentException("El precio es obligatorio");
        if (precio.signum() < 0)
            throw new IllegalArgumentException(VALOR_NEGATIVO);
        if (precio.compareTo(PRECIO_MAXIMO) > 0)
            throw new IllegalArgumentException("El precio supera el máximo permitido");
        if (precio.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("El precio admite máximo 2 decimales");
        this.precio = precio;
    }

    public void setStock(int stock) {
        if (stock < 0)
            throw new IllegalArgumentException(VALOR_NEGATIVO);
        if (stock > STOCK_MAXIMO)
            throw new IllegalArgumentException("El stock supera el máximo permitido");
        this.stock = stock;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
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
