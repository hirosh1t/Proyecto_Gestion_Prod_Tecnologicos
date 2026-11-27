package app.export;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.stream.IntStream;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

final class ExportadorPdf {

    private static final float MARGEN = 36;
    private static final float ESPACIO = 12;
    private static final int ANCHO_MINIMO = 8;
    private static final int ANCHO_MAXIMO = 36;
    private static final Color FONDO_ENCABEZADO = new Color(241, 245, 249);
    private static final Font TITULO = new Font(Font.HELVETICA, 16, Font.BOLD);
    private static final Font ENCABEZADO = new Font(Font.HELVETICA, 9, Font.BOLD);
    private static final Font TEXTO = new Font(Font.HELVETICA, 9);
    private static final DateTimeFormatter MOMENTO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final ZoneId ZONA = ZoneId.of("America/Lima");

    private ExportadorPdf() {
    }

    static byte[] generar(Tabla tabla) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document documento = new Document(PageSize.A4.rotate(), MARGEN, MARGEN, MARGEN, MARGEN);
        PdfWriter.getInstance(documento, salida);
        documento.open();
        documento.add(new Paragraph(tabla.titulo(), TITULO));
        documento.add(new Paragraph("Generado: " + MOMENTO.format(LocalDateTime.now(ZONA)), TEXTO));
        tabla.resumen().forEach(linea -> documento.add(new Paragraph(linea, TEXTO)));
        documento.add(contenido(tabla));
        documento.close();
        return salida.toByteArray();
    }

    private static PdfPTable contenido(Tabla tabla) {
        PdfPTable cuadricula = new PdfPTable(tabla.columnas().size());
        cuadricula.setWidthPercentage(100);
        cuadricula.setSpacingBefore(ESPACIO);
        cuadricula.setHeaderRows(1);
        cuadricula.setWidths(anchos(tabla));
        for (String columna : tabla.columnas()) {
            PdfPCell celda = celda(columna, ENCABEZADO);
            celda.setBackgroundColor(FONDO_ENCABEZADO);
            cuadricula.addCell(celda);
        }
        tabla.filas().forEach(fila -> fila.forEach(valor -> cuadricula.addCell(celda(valor, TEXTO))));
        if (tabla.filas().isEmpty()) {
            PdfPCell vacia = celda("Sin datos para mostrar", TEXTO);
            vacia.setColspan(tabla.columnas().size());
            cuadricula.addCell(vacia);
        }
        return cuadricula;
    }

    private static float[] anchos(Tabla tabla) {
        float[] anchos = new float[tabla.columnas().size()];
        IntStream.range(0, anchos.length).forEach(columna -> {
            int largo = tabla.filas().stream()
                    .mapToInt(fila -> fila.get(columna).length())
                    .reduce(tabla.columnas().get(columna).length(), Math::max);
            anchos[columna] = Math.clamp(largo, ANCHO_MINIMO, ANCHO_MAXIMO);
        });
        return anchos;
    }

    private static PdfPCell celda(String valor, Font fuente) {
        PdfPCell celda = new PdfPCell(new Phrase(valor, fuente));
        celda.setPadding(5);
        return celda;
    }
}
