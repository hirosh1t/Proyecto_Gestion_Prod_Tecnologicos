package app.model;

import java.math.BigDecimal;

public record ClienteConsumo(String documento, TipoDocumento tipoDocumento, String nombre, String email,
        String telefono, long pedidos, BigDecimal consumo) {
}
