package app.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RegistroVenta(String numeroVenta, String cliente, LocalDateTime fecha, BigDecimal total) {
}
