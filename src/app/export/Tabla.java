package app.export;

import java.util.List;

public record Tabla(String archivo, String titulo, List<String> resumen, List<String> columnas,
        List<List<String>> filas) {
}
