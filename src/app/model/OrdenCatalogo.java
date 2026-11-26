package app.model;

import java.util.Locale;

public enum OrdenCatalogo {
    NOMBRE,
    NOMBRE_DESC,
    PRECIO,
    PRECIO_DESC;

    public static OrdenCatalogo desde(String valor) {
        if (valor == null || valor.isBlank())
            return NOMBRE;
        try {
            return valueOf(valor.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Criterio de orden inválido");
        }
    }
}
