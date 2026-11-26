package app.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import app.exception.DataAccessException;

public class DatabaseConfig {

    @FunctionalInterface
    public interface Trabajo<T> {
        T ejecutar(Connection conexion) throws SQLException;
    }

    private final String url;
    private final String usuario;
    private final String clave;

    private DatabaseConfig(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    public static DatabaseConfig desdeArchivo(Path archivo) throws IOException {
        Properties propiedades = new Properties();
        try (Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            propiedades.load(lector);
        }
        return new DatabaseConfig(
                requerida(propiedades, "db.url"),
                requerida(propiedades, "db.user"),
                requerida(propiedades, "db.password"));
    }

    private static String requerida(Properties propiedades, String llave) throws IOException {
        String valor = propiedades.getProperty(llave);
        if (valor == null)
            throw new IOException("Falta la propiedad " + llave);
        return valor;
    }

    public <T> T transaccion(Trabajo<T> trabajo) {
        try (Connection conexion = DriverManager.getConnection(url, usuario, clave)) {
            conexion.setAutoCommit(false);
            try {
                T resultado = trabajo.ejecutar(conexion);
                conexion.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }
}
