package app.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.UUID;

public class ImagenStorage {

    public static final String CARPETA_PUBLICA = "uploads";

    private static final int TAMANO_MAXIMO = 2 * 1024 * 1024;
    private static final byte[] FIRMA_PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final byte[] FIRMA_JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};

    private final Path carpeta;

    public ImagenStorage(Path carpeta) throws IOException {
        this.carpeta = Files.createDirectories(carpeta.toAbsolutePath().normalize());
    }

    public Path carpeta() {
        return carpeta;
    }

    public String guardar(byte[] contenido) {
        if (contenido.length > TAMANO_MAXIMO)
            throw new IllegalArgumentException("La imagen supera los 2 MB");
        String nombre = UUID.randomUUID() + "." + extensionDe(contenido);
        try {
            Files.write(carpeta.resolve(nombre), contenido);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return CARPETA_PUBLICA + "/" + nombre;
    }

    public void eliminar(String ruta) {
        if (ruta == null)
            return;
        try {
            Files.deleteIfExists(carpeta.resolve(Path.of(ruta).getFileName()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String extensionDe(byte[] contenido) {
        if (empiezaCon(contenido, FIRMA_PNG))
            return "png";
        if (empiezaCon(contenido, FIRMA_JPG))
            return "jpg";
        throw new IllegalArgumentException("Solo se admiten imágenes JPG o PNG");
    }

    private static boolean empiezaCon(byte[] contenido, byte[] firma) {
        return contenido.length >= firma.length
                && Arrays.equals(contenido, 0, firma.length, firma, 0, firma.length);
    }
}
