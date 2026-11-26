package app.model;

import java.util.Locale;
import java.util.Set;

public record Rol(String nombre, Set<Permiso> permisos) {

    public static final String ADMIN = "ADMIN";
    public static final String CLIENTE = "CLIENTE";

    public static String normalizarNombre(String nombre) {
        return nombre == null ? "" : nombre.trim().toUpperCase(Locale.ROOT);
    }

    public static boolean esDelSistema(String nombre) {
        return ADMIN.equals(nombre) || CLIENTE.equals(nombre);
    }
}
