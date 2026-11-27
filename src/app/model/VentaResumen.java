package app.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VentaResumen(String numero, LocalDateTime fecha, String cliente, BigDecimal total) {
}
