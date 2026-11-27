package app.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import app.model.Categoria;
import app.model.OrdenCatalogo;
import app.model.Producto;

public class ProductoRepository {

    static final String COLUMNAS = """
            p.codigo, p.nombre, p.especificacion, p.precio, p.stock, p.activo, p.imagen,
            c.id AS categoria_id, c.nombre AS categoria
            """;

    static final String ORIGEN = """
            FROM productos p
            JOIN categorias c ON c.id = p.categoria_id
            """;

    private static final String SELECCION = "SELECT " + COLUMNAS + ORIGEN;

    private static final String COINCIDE = """
             AND strpos(translate(lower(concat_ws(' ', p.codigo, p.nombre, p.especificacion, c.nombre)),
                                  'áéíóúüñ', 'aeiouun'), ?) > 0
            """;

    public List<Producto> listar(Connection conexion) throws SQLException {
        return consultar(conexion, SELECCION + " ORDER BY p.nombre", List.of());
    }

    public List<Producto> buscarActivos(Connection conexion, List<String> palabras, Integer categoriaId,
            OrdenCatalogo orden, int limite, long desplazamiento) throws SQLException {
        List<Object> valores = new ArrayList<>();
        String sql = SELECCION + filtro(palabras, categoriaId, valores)
                + " ORDER BY " + columnasDe(orden) + " LIMIT ? OFFSET ?";
        valores.add(limite);
        valores.add(desplazamiento);
        return consultar(conexion, sql, valores);
    }

    public int contarActivos(Connection conexion, List<String> palabras, Integer categoriaId) throws SQLException {
        List<Object> valores = new ArrayList<>();
        String sql = "SELECT count(*) " + ORIGEN + filtro(palabras, categoriaId, valores);
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            asignar(consulta, valores);
            try (ResultSet filas = consulta.executeQuery()) {
                filas.next();
                return filas.getInt(1);
            }
        }
    }

    public Optional<Producto> bloquear(Connection conexion, String codigo) throws SQLException {
        String sql = SELECCION + " WHERE p.codigo = ? FOR UPDATE OF p";
        return consultar(conexion, sql, List.of(codigo)).stream().findFirst();
    }

    public Optional<Producto> buscar(Connection conexion, String codigo) throws SQLException {
        return consultar(conexion, SELECCION + " WHERE p.codigo = ?", List.of(codigo)).stream().findFirst();
    }

    public boolean insertar(Connection conexion, Producto producto) throws SQLException {
        String sql = """
                INSERT INTO productos (codigo, nombre, especificacion, precio, stock, categoria_id, imagen)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (codigo) DO NOTHING
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, producto.getCodigo());
            consulta.setString(2, producto.getNombre());
            consulta.setString(3, producto.getEspecificacion());
            consulta.setBigDecimal(4, producto.getPrecio());
            consulta.setInt(5, producto.getStock());
            consulta.setInt(6, producto.getCategoria().id());
            consulta.setString(7, producto.getImagen());
            return consulta.executeUpdate() == 1;
        }
    }

    public void actualizar(Connection conexion, Producto producto) throws SQLException {
        String sql = """
                UPDATE productos
                SET nombre = ?, especificacion = ?, precio = ?, categoria_id = ?, imagen = ?, actualizado_en = now()
                WHERE codigo = ?
                """;
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, producto.getNombre());
            consulta.setString(2, producto.getEspecificacion());
            consulta.setBigDecimal(3, producto.getPrecio());
            consulta.setInt(4, producto.getCategoria().id());
            consulta.setString(5, producto.getImagen());
            consulta.setString(6, producto.getCodigo());
            consulta.executeUpdate();
        }
    }

    public void cambiarStock(Connection conexion, String codigo, int stock) throws SQLException {
        String sql = "UPDATE productos SET stock = ?, actualizado_en = now() WHERE codigo = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, stock);
            consulta.setString(2, codigo);
            consulta.executeUpdate();
        }
    }

    public boolean cambiarEstado(Connection conexion, String codigo, boolean activo) throws SQLException {
        String sql = "UPDATE productos SET activo = ?, actualizado_en = now() WHERE codigo = ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setBoolean(1, activo);
            consulta.setString(2, codigo);
            return consulta.executeUpdate() == 1;
        }
    }

    private static String filtro(List<String> palabras, Integer categoriaId, List<Object> valores) {
        StringBuilder sql = new StringBuilder(" WHERE p.activo");
        for (String palabra : palabras) {
            sql.append(COINCIDE);
            valores.add(palabra);
        }
        if (categoriaId != null) {
            sql.append(" AND c.id = ?");
            valores.add(categoriaId);
        }
        return sql.toString();
    }

    private static String columnasDe(OrdenCatalogo orden) {
        return switch (orden) {
            case NOMBRE -> "lower(p.nombre), p.codigo";
            case NOMBRE_DESC -> "lower(p.nombre) DESC, p.codigo";
            case PRECIO -> "p.precio, lower(p.nombre)";
            case PRECIO_DESC -> "p.precio DESC, lower(p.nombre)";
        };
    }

    private static List<Producto> consultar(Connection conexion, String sql, List<?> valores) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            asignar(consulta, valores);
            try (ResultSet filas = consulta.executeQuery()) {
                List<Producto> productos = new ArrayList<>();
                while (filas.next())
                    productos.add(leer(filas));
                return productos;
            }
        }
    }

    private static void asignar(PreparedStatement consulta, List<?> valores) throws SQLException {
        for (int i = 0; i < valores.size(); i++)
            consulta.setObject(i + 1, valores.get(i));
    }

    static Producto leer(ResultSet filas) throws SQLException {
        Producto producto = new Producto(
                filas.getString("codigo"),
                filas.getString("nombre"),
                filas.getString("especificacion"),
                filas.getBigDecimal("precio"),
                filas.getInt("stock"));
        producto.setCategoria(new Categoria(filas.getInt("categoria_id"), filas.getString("categoria")));
        producto.setActivo(filas.getBoolean("activo"));
        producto.setImagen(filas.getString("imagen"));
        return producto;
    }
}
