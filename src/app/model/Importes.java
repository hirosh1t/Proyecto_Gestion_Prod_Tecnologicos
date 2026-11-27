package app.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Importes(BigDecimal base, BigDecimal igv, BigDecimal total) {

    private static final BigDecimal TASA_IGV = new BigDecimal("0.18");

    public static Importes desdeTotal(BigDecimal total) {
        BigDecimal base = total.divide(BigDecimal.ONE.add(TASA_IGV), 2, RoundingMode.HALF_UP);
        BigDecimal redondeado = total.setScale(2, RoundingMode.HALF_UP);
        return new Importes(base, redondeado.subtract(base), redondeado);
    }
}
