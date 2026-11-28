package app.models;

import java.math.BigDecimal;

public record ResumenCliente(Cliente cliente, long cantidadCompras, BigDecimal totalComprado) {
}
