package app.model;

import java.math.BigDecimal;

public record ProductoVendido(int puesto, String codigo, String nombre, long unidades, BigDecimal ingresos) {
}
