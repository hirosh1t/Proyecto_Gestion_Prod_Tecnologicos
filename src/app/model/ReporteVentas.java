package app.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReporteVentas(LocalDate desde, LocalDate hasta, List<VentaResumen> ventas) {

    public int pedidos() {
        return ventas.size();
    }

    public BigDecimal ingresos() {
        return ventas.stream()
                .map(VentaResumen::total)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
    }
}
