package app.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class RecuperacionRepository {

    public void reemplazar(Connection conexion, int usuarioId, String resumen, int minutosDeVigencia)
            throws SQLException {
        String anteriores = "DELETE FROM tokens_recuperacion WHERE usuario_id = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(anteriores)) {
            consulta.setInt(1, usuarioId);
            consulta.executeUpdate();
        }
        String sql = """
                INSERT INTO tokens_recuperacion (token_hash, usuario_id, expira_en)
                VALUES (?, ?, now() + make_interval(mins => ?))
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, resumen);
            consulta.setInt(2, usuarioId);
            consulta.setInt(3, minutosDeVigencia);
            consulta.executeUpdate();
        }
    }

    public Optional<Integer> consumir(Connection conexion, String resumen) throws SQLException {
        String sql = """
                UPDATE tokens_recuperacion
                SET usado_en = now()
                WHERE token_hash = ? AND usado_en IS NULL AND expira_en > now()
                RETURNING usuario_id
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, resumen);
            try (ResultSet filas = consulta.executeQuery()) {
                return filas.next() ? Optional.of(filas.getInt("usuario_id")) : Optional.empty();
            }
        }
    }
}
