package app.export;

import java.util.Arrays;
import java.util.function.Function;

public enum Formato {
    CSV("csv", "text/csv; charset=utf-8", ExportadorCsv::generar),
    PDF("pdf", "application/pdf", ExportadorPdf::generar);

    private final String extension;
    private final String tipo;
    private final Function<Tabla, byte[]> generador;

    Formato(String extension, String tipo, Function<Tabla, byte[]> generador) {
        this.extension = extension;
        this.tipo = tipo;
        this.generador = generador;
    }

    public static Formato desde(String extension) {
        return Arrays.stream(values())
                .filter(formato -> formato.extension.equals(extension))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Elija el formato CSV o PDF"));
    }

    public String nombreDe(Tabla tabla) {
        return tabla.archivo() + "." + extension;
    }

    public String tipo() {
        return tipo;
    }

    public byte[] generar(Tabla tabla) {
        return generador.apply(tabla);
    }
}
