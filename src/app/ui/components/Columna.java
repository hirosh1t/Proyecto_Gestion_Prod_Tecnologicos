package app.ui.components;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.function.Function;

public record Columna<T>(String titulo, int ancho, Class<?> tipo, Function<T, ?> valor) {

    public static <T> Columna<T> texto(String titulo, int ancho, Function<T, String> valor) {
        return new Columna<>(titulo, ancho, String.class, valor);
    }

    public static <T> Columna<T> entero(String titulo, int ancho, Function<T, Long> valor) {
        return new Columna<>(titulo, ancho, Long.class, valor);
    }

    public static <T> Columna<T> importe(String titulo, int ancho, Function<T, BigDecimal> valor) {
        return new Columna<>(titulo, ancho, BigDecimal.class, valor);
    }

    public static <T> Columna<T> fecha(String titulo, int ancho, Function<T, LocalDateTime> valor) {
        return new Columna<>(titulo, ancho, LocalDateTime.class, valor);
    }

    public static <T> Columna<T> etiqueta(String titulo, int ancho, Function<T, Etiqueta> valor) {
        return new Columna<>(titulo, ancho, Etiqueta.class, valor);
    }
}
