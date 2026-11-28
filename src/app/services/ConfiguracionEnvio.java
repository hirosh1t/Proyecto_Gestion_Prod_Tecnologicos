package app.services;

import app.data.AppConfig;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class ConfiguracionEnvio {

    private ConfiguracionEnvio() {
    }

    public static BigDecimal costoEnvio() {
        try {
            BigDecimal costo = new BigDecimal(AppConfig.get("SHIPPING_COST", "shipping.cost", "0.00"))
                    .setScale(2, RoundingMode.HALF_UP);
            if (costo.signum() < 0) {
                throw new IllegalStateException("SHIPPING_COST no puede ser negativo.");
            }
            return costo;
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("SHIPPING_COST debe ser un monto decimal no negativo.", exception);
        }
    }
}
