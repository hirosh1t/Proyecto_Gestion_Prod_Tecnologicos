package app.model;

import java.util.Locale;

public record Usuario(String correo, String rol, boolean esCliente) {

    private static final String FORMATO_CORREO = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
    private static final int LONGITUD_MAXIMA_CORREO = 100;

    public static String normalizarCorreo(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase(Locale.ROOT);
    }

    public static String validarCorreo(String correo) {
        String normalizado = normalizarCorreo(correo);
        if (normalizado.length() > LONGITUD_MAXIMA_CORREO || !normalizado.matches(FORMATO_CORREO))
            throw new IllegalArgumentException("Correo inválido. Ejemplo: nombre@dominio.com");
        return normalizado;
    }
}
