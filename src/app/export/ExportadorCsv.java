package app.export;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

final class ExportadorCsv {

    private static final String MARCA_UTF8 = "﻿";
    private static final String FIN_DE_LINEA = "\r\n";
    private static final Pattern INICIO_DE_FORMULA = Pattern.compile("^[=+\\-@\\t\\r]");
    private static final Pattern TELEFONO = Pattern.compile("\\+?[0-9() -]+");

    private ExportadorCsv() {
    }

    static byte[] generar(Tabla tabla) {
        StringBuilder contenido = new StringBuilder(MARCA_UTF8).append(linea(tabla.columnas()));
        tabla.filas().forEach(fila -> contenido.append(linea(fila)));
        return contenido.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static String linea(List<String> celdas) {
        return celdas.stream().map(ExportadorCsv::celda).collect(Collectors.joining(",", "", FIN_DE_LINEA));
    }

    private static String celda(String valor) {
        boolean ejecutable = INICIO_DE_FORMULA.matcher(valor).find() && !TELEFONO.matcher(valor).matches();
        String seguro = ejecutable ? "'" + valor : valor;
        return '"' + seguro.replace("\"", "\"\"") + '"';
    }
}
