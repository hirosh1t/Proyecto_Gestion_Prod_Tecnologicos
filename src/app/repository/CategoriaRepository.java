package app.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import app.model.Categoria;
import app.model.CategoriaResumen;

public class CategoriaRepository {

    public List<CategoriaResumen> listar(Connection conexion) throws SQLException {
        String sql = """
                SELECT c.id, c.nombre, count(p.id) AS productos
                FROM categorias c
                LEFT JOIN productos p ON p.categoria_id = c.id
                GROUP BY c.id, c.nombre
                ORDER BY c.nombre
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet filas = consulta.executeQuery()) {
            List<CategoriaResumen> categorias = new ArrayList<>();
            while (filas.next()) {
                categorias.add(new CategoriaResumen(
                        filas.getInt("id"), filas.getString("nombre"), filas.getInt("productos")));
            }
            return categorias;
        }
    }

    public Optional<Categoria> buscar(Connection conexion, int id) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(
                "SELECT id, nombre FROM categorias WHERE id = ?")) {
            consulta.setInt(1, id);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next()
                        ? Optional.of(new Categoria(filas.getInt("id"), filas.getString("nombre")))
                        : Optional.empty();
            }
        }
    }

    public boolean existeOtraConNombre(Connection conexion, String nombre, int idExcluido) throws SQLException {
        String sql = "SELECT 1 FROM categorias WHERE lower(nombre) = lower(?) AND id <> ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombre);
            consulta.setInt(2, idExcluido);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next();
            }
        }
    }

    public boolean insertar(Connection conexion, String nombre) throws SQLException {
        String sql = "INSERT INTO categorias (nombre) VALUES (?) ON CONFLICT DO NOTHING";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombre);
            return consulta.executeUpdate() == 1;
        }
    }

    public void renombrar(Connection conexion, int id, String nombre) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(
                "UPDATE categorias SET nombre = ? WHERE id = ?")) {
            consulta.setString(1, nombre);
            consulta.setInt(2, id);
            consulta.executeUpdate();
        }
    }

    public boolean eliminarSiEstaLibre(Connection conexion, int id) throws SQLException {
        String sql = """
                DELETE FROM categorias c
                WHERE c.id = ? AND NOT EXISTS (SELECT 1 FROM productos p WHERE p.categoria_id = c.id)
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, id);
            return consulta.executeUpdate() == 1;
        }
    }
}
