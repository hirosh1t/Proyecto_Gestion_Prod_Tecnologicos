package app.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import app.model.Permiso;
import app.model.Sesion;

public class SesionRepository {

    private static final String VIGENTE = "s.fin IS NULL AND s.inicio > now() - INTERVAL '8 hours'";

    public void abrir(Connection conexion, UUID sesionId, int usuarioId) throws SQLException {
        String sql = "INSERT INTO sesiones (id, usuario_id) VALUES (?, ?)";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, sesionId);
            consulta.setInt(2, usuarioId);
            consulta.executeUpdate();
        }
    }

    public boolean cerrar(Connection conexion, UUID sesionId) throws SQLException {
        String sql = "UPDATE sesiones SET fin = now() WHERE id = ? AND fin IS NULL";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, sesionId);
            return consulta.executeUpdate() == 1;
        }
    }

    public void cerrarDelUsuario(Connection conexion, int usuarioId) throws SQLException {
        String sql = "UPDATE sesiones SET fin = now() WHERE usuario_id = ? AND fin IS NULL";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, usuarioId);
            consulta.executeUpdate();
        }
    }

    public Optional<Sesion> buscarVigente(Connection conexion, UUID sesionId) throws SQLException {
        String sql = """
                SELECT u.correo
                FROM sesiones s
                JOIN usuarios u ON u.id = s.usuario_id
                WHERE s.id = ? AND\s""" + VIGENTE;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, sesionId);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next()
                        ? Optional.of(new Sesion(sesionId, filas.getString("correo")))
                        : Optional.empty();
            }
        }
    }

    public Set<Permiso> permisosVigentes(Connection conexion, UUID sesionId) throws SQLException {
        String sql = """
                SELECT p.permiso
                FROM sesiones s
                JOIN usuarios u ON u.id = s.usuario_id
                JOIN rol_permisos p ON p.rol_id = u.rol_id
                WHERE s.id = ? AND\s""" + VIGENTE;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, sesionId);
            try (ResultSet filas = consulta.executeQuery()) {
                Set<Permiso> permisos = EnumSet.noneOf(Permiso.class);
                while (filas.next())
                    permisos.add(Permiso.valueOf(filas.getString("permiso")));
                return permisos;
            }
        }
    }

    public Optional<Integer> buscarUsuarioAutorizado(Connection conexion, UUID sesionId, Permiso permiso)
            throws SQLException {
        String sql = """
                SELECT s.usuario_id
                FROM sesiones s
                JOIN usuarios u ON u.id = s.usuario_id
                JOIN rol_permisos p ON p.rol_id = u.rol_id
                WHERE p.permiso = ? AND s.id = ? AND\s""" + VIGENTE;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, permiso.name());
            consulta.setObject(2, sesionId);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next() ? Optional.of(filas.getInt("usuario_id")) : Optional.empty();
            }
        }
    }
}
