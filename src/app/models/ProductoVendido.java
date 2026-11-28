package app.models;

import java.math.BigDecimal;

public record ProductoVendido(String codigo, String nombre, long unidades, BigDecimal importe) {
}
