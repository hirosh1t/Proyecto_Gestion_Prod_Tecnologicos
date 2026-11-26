package app.dto;

import java.math.BigDecimal;

import app.model.Producto;

public record ProductoResponse(String codigo, String nombre, String especificacion, BigDecimal precio,
        int stock, int categoriaId, String categoria, boolean activo, String imagen, boolean stockCritico) {

    public static ProductoResponse desde(Producto producto) {
        return new ProductoResponse(
                producto.getCodigo(),
                producto.getNombre(),
                producto.getEspecificacion(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getCategoria().id(),
                producto.getCategoria().nombre(),
                producto.isActivo(),
                producto.getImagen(),
                producto.tieneStockCritico());
    }
}
