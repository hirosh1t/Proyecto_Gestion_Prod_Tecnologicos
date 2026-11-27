package app.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public record MailConfig(String servidor, int puerto, String remitente, String urlAplicacion) {

    private static final String SERVIDOR_PREDETERMINADO = "localhost";
    private static final String PUERTO_PREDETERMINADO = "1025";
    private static final String REMITENTE_PREDETERMINADO = "no-responder@gestiontecnologica.local";

    public static MailConfig desdeArchivo(Path archivo, String urlPredeterminada) throws IOException {
        Properties propiedades = new Properties();
        if (Files.exists(archivo)) {
            try (Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
                propiedades.load(lector);
            }
        }
        return new MailConfig(
                propiedades.getProperty("mail.host", SERVIDOR_PREDETERMINADO).trim(),
                numero(propiedades.getProperty("mail.port", PUERTO_PREDETERMINADO)),
                propiedades.getProperty("mail.from", REMITENTE_PREDETERMINADO).trim(),
                propiedades.getProperty("app.url", urlPredeterminada).trim());
    }

    private static int numero(String puerto) throws IOException {
        try {
            return Integer.parseInt(puerto.trim());
        } catch (NumberFormatException e) {
            throw new IOException("La propiedad mail.port debe ser un número", e);
        }
    }
}
