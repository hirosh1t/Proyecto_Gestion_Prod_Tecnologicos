package app.ui.pages.productos;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

record ArchivoImagen(byte[] contenido, String tipo) {

    private static final long PESO_MAXIMO = 5_000_000;
    private static final long PIXELES_MAXIMOS = 20_000_000L;

    static ArchivoImagen leer(File archivo) {
        try {
            if (Files.size(archivo.toPath()) > PESO_MAXIMO) {
                throw new IllegalArgumentException("La imagen debe pesar 5 MB o menos.");
            }
            BufferedImage imagen = ImageIO.read(archivo);
            if (imagen == null) {
                throw new IllegalArgumentException("El archivo seleccionado no es una imagen JPG o PNG válida.");
            }
            if ((long) imagen.getWidth() * imagen.getHeight() > PIXELES_MAXIMOS) {
                throw new IllegalArgumentException("La imagen excede el límite de 20 megapíxeles.");
            }
            byte[] contenido = Files.readAllBytes(archivo.toPath());
            return new ArchivoImagen(contenido, tipoDe(contenido));
        } catch (IOException exception) {
            throw new IllegalArgumentException("No se pudo leer la imagen: " + exception.getMessage(), exception);
        }
    }

    private static String tipoDe(byte[] contenido) {
        if (contenido.length >= 8 && (contenido[0] & 0xff) == 0x89
                && contenido[1] == 0x50 && contenido[2] == 0x4e && contenido[3] == 0x47) {
            return "image/png";
        }
        if (contenido.length >= 3 && (contenido[0] & 0xff) == 0xff
                && (contenido[1] & 0xff) == 0xd8 && (contenido[2] & 0xff) == 0xff) {
            return "image/jpeg";
        }
        return null;
    }
}
