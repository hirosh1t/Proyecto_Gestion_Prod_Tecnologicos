package app.dto;

import java.math.BigDecimal;

public record ProductoRequest(String codigo, String nombre, String especificacion, BigDecimal precio,
        Integer stock, Integer categoriaId, String imagen) {
}
