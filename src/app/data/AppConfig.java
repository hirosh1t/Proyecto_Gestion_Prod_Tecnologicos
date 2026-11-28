package app.data;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AppConfig {

    private static final Properties PROPERTIES = cargar();

    private AppConfig() {
    }

    public static String get(String environmentVariable, String property, String defaultValue) {
        String env = System.getenv(environmentVariable);
        if (env != null && !env.isBlank()) {
            return env;
        }
        String value = PROPERTIES.getProperty(property);
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    public static String getRequired(String environmentVariable, String property) {
        String value = get(environmentVariable, property, null);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Configura " + environmentVariable
                    + " en el entorno o la propiedad " + property + " en config.properties.");
        }
        return value;
    }

    public static Path findProjectFile(String relativePath) throws IOException {
        Path current = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve(relativePath);
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IOException("No se encontró " + relativePath
                + ". Ejecuta desde la carpeta raíz del proyecto.");
    }

    private static Properties cargar() {
        Properties properties = new Properties();
        String configuredPath = System.getenv("APP_CONFIG");
        Path configPath = configuredPath == null || configuredPath.isBlank()
                ? Path.of(System.getProperty("user.dir"), "config.properties")
                : Path.of(configuredPath);
        if (Files.isRegularFile(configPath)) {
            try (InputStream input = Files.newInputStream(configPath)) {
                properties.load(input);
            } catch (IOException exception) {
                throw new ExceptionInInitializerError(
                        "No se pudo leer " + configPath + ": " + exception.getMessage());
            }
        }
        return properties;
    }
}
