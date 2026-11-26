package app.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

import app.model.Permiso;
import app.model.Rol;

public class RolRepository {

    public OptionalInt buscarId(Connection conexion, String nombre) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement("SELECT id FROM roles WHERE nombre = ?")) {
            consulta.setString(1, nombre);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next() ? OptionalInt.of(filas.getInt("id")) : OptionalInt.empty();
            }
        }
    }

    public Optional<Integer> insertar(Connection conexion, String nombre) throws SQLException {
        String sql = "INSERT INTO roles (nombre) VALUES (?) ON CONFLICT (nombre) DO NOTHING RETURNING id";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombre);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next() ? Optional.of(filas.getInt("id")) : Optional.empty();
            }
        }
    }

    public void agregarPermisos(Connection conexion, int rolId, Set<Permiso> permisos) throws SQLException {
        String sql = "INSERT INTO rol_permisos (rol_id, permiso) VALUES (?, ?)";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            for (Permiso permiso : permisos) {
                consulta.setInt(1, rolId);
                consulta.setString(2, permiso.name());
                consulta.addBatch();
            }
            consulta.executeBatch();
        }
    }

    public void eliminar(Connection conexion, int rolId) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement("DELETE FROM roles WHERE id = ?")) {
            consulta.setInt(1, rolId);
            consulta.executeUpdate();
        }
    }

    public List<Rol> listar(Connection conexion) throws SQLException {
        String sql = """
                SELECT r.nombre, p.permiso
                FROM roles r
                LEFT JOIN rol_permisos p ON p.rol_id = r.id
                ORDER BY r.nombre, p.permiso
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet filas = consulta.executeQuery()) {
            Map<String, Set<Permiso>> permisosPorRol = new LinkedHashMap<>();
            while (filas.next()) {
                Set<Permiso> permisos = permisosPorRol.computeIfAbsent(
                        filas.getString("nombre"), nombre -> EnumSet.noneOf(Permiso.class));
                String permiso = filas.getString("permiso");
                if (permiso != null)
                    permisos.add(Permiso.valueOf(permiso));
            }
            List<Rol> roles = new ArrayList<>();
            permisosPorRol.forEach((nombre, permisos) -> roles.add(new Rol(nombre, permisos)));
            return roles;
        }
    }
}
