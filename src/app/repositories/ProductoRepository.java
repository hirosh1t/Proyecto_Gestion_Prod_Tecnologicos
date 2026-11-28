package app.repositories;

import app.data.DatabaseConnection;
import app.models.Producto;
import app.models.Pagina;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ProductoRepository implements CrudRepository<Producto, String> {

    private static final String SELECT_PRODUCTOS = """
            SELECT p.codigo, p.nombre, p.especificacion, c.nombre AS categoria,
                   p.precio, p.stock, p.stock_minimo
            FROM productos p JOIN categorias c ON c.id = p.categoria_id
            """;

    @Override
    public List<Producto> listar() {
        String sql = SELECT_PRODUCTOS + " WHERE p.activo = TRUE ORDER BY p.nombre";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            List<Producto> productos = new ArrayList<>();
            while (result.next()) {
                productos.add(mapear(result));
            }
            return productos;
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo consultar el catálogo de productos.", exception);
        }
    }

    public List<Producto> buscar(String texto) {
        String sql = SELECT_PRODUCTOS
                + " WHERE p.activo = TRUE AND (LOWER(p.codigo) LIKE LOWER(?)"
                + " OR LOWER(p.nombre) LIKE LOWER(?) OR LOWER(c.nombre) LIKE LOWER(?))"
                + " ORDER BY p.nombre";
        String filtro = "%" + texto.trim() + "%";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, filtro);
            statement.setString(2, filtro);
            statement.setString(3, filtro);
            try (ResultSet result = statement.executeQuery()) {
                List<Producto> productos = new ArrayList<>();
                while (result.next()) {
                    productos.add(mapear(result));
                }
                return productos;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo buscar en el catálogo.", exception);
        }
    }

    public Pagina<Producto> listarPagina(String texto, String categoria, String orden,
            int numeroPagina, int tamanoPagina) {
        if (numeroPagina < 1 || tamanoPagina < 1 || tamanoPagina > 100) {
            throw new IllegalArgumentException("La página o su tamaño no son válidos.");
        }
        String filtro = texto == null ? "" : texto.trim();
        String categoriaFiltro = categoria == null ? "" : categoria.trim();
        String orderBy = switch (orden == null ? "NOMBRE" : orden) {
            case "PRECIO_ASC" -> "p.precio ASC, p.nombre ASC";
            case "PRECIO_DESC" -> "p.precio DESC, p.nombre ASC";
            case "STOCK_DESC" -> "p.stock DESC, p.nombre ASC";
            default -> "p.nombre ASC";
        };
        String where = """
                FROM productos p JOIN categorias c ON c.id = p.categoria_id
                WHERE p.activo = TRUE AND (LOWER(p.codigo) LIKE LOWER(?)
                    OR LOWER(p.nombre) LIKE LOWER(?) OR LOWER(p.especificacion) LIKE LOWER(?))
                    AND (? = '' OR c.nombre = ?)
                """;
        try (Connection connection = DatabaseConnection.getConnection()) {
            long total;
            try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) " + where)) {
                completarFiltros(statement, filtro, categoriaFiltro);
                try (ResultSet result = statement.executeQuery()) {
                    result.next();
                    total = result.getLong(1);
                }
            }
            int paginas = (int) Math.max(1, (total + tamanoPagina - 1) / tamanoPagina);
            int pagina = Math.min(numeroPagina, paginas);
            String sql = """
                    SELECT p.codigo, p.nombre, p.especificacion, c.nombre AS categoria,
                           p.precio, p.stock, p.stock_minimo
                    """ + where + " ORDER BY " + orderBy + " LIMIT ? OFFSET ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                completarFiltros(statement, filtro, categoriaFiltro);
                statement.setInt(4, tamanoPagina);
                statement.setInt(5, (pagina - 1) * tamanoPagina);
                try (ResultSet result = statement.executeQuery()) {
                    List<Producto> productos = new ArrayList<>();
                    while (result.next()) {
                        productos.add(mapear(result));
                    }
                    return new Pagina<>(productos, pagina, paginas, total);
                }
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo consultar la página del catálogo.", exception);
        }
    }

    public List<String> listarCategorias() {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement("SELECT nombre FROM categorias ORDER BY nombre");
                ResultSet result = statement.executeQuery()) {
            List<String> categorias = new ArrayList<>();
            while (result.next()) {
                categorias.add(result.getString(1));
            }
            return categorias;
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudieron consultar las categorías.", exception);
        }
    }

    public void crearCategoria(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de categoría es obligatorio.");
        }
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO categorias (nombre) VALUES (?)")) {
            statement.setString(1, nombre.trim());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo crear la categoría; verifica que no esté repetida.", exception);
        }
    }

    public void guardarImagen(String codigo, byte[] imagen, String tipo) {
        if (imagen == null || imagen.length == 0
                || !("image/jpeg".equals(tipo) || "image/png".equals(tipo))) {
            throw new IllegalArgumentException("La imagen debe ser JPG o PNG.");
        }
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "UPDATE productos SET imagen = ?, imagen_tipo = ? WHERE codigo = ? AND activo = TRUE")) {
            statement.setBytes(1, imagen);
            statement.setString(2, tipo);
            statement.setString(3, codigo);
            if (statement.executeUpdate() == 0) {
                throw new DataAccessException("El producto no existe o está inactivo.", null);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo guardar la imagen del producto.", exception);
        }
    }

    public byte[] obtenerImagen(String codigo) {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT imagen FROM productos WHERE codigo = ? AND activo = TRUE")) {
            statement.setString(1, codigo);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getBytes(1) : null;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo cargar la imagen del producto.", exception);
        }
    }

    @Override
    public Optional<Producto> buscarPorId(String codigo) {
        String sql = SELECT_PRODUCTOS + " WHERE p.codigo = ? AND p.activo = TRUE";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, codigo);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapear(result)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo consultar el producto.", exception);
        }
    }

    @Override
    public void crear(Producto producto) {
        String sql = """
                INSERT INTO productos (codigo, nombre, especificacion, categoria_id, precio, stock, stock_minimo)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long categoriaId = obtenerOCrearCategoria(connection, producto.getCategoria());
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    completar(statement, producto, categoriaId);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                revertir(connection, exception);
                throw exception;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo registrar el producto. Verifica que el código no esté repetido.", exception);
        }
    }

    @Override
    public void actualizar(Producto producto) {
        String sql = """
                UPDATE productos
                SET nombre = ?, especificacion = ?, categoria_id = ?, precio = ?, stock = ?, stock_minimo = ?
                WHERE codigo = ? AND activo = TRUE
                """;
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long categoriaId = obtenerOCrearCategoria(connection, producto.getCategoria());
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, producto.getNombre());
                    statement.setString(2, producto.getEspecificacion());
                    statement.setLong(3, categoriaId);
                    statement.setBigDecimal(4, producto.getPrecio());
                    statement.setInt(5, producto.getStock());
                    statement.setInt(6, producto.getStockMinimo());
                    statement.setString(7, producto.getCodigo());
                    if (statement.executeUpdate() == 0) {
                        throw new DataAccessException("El producto no existe o está inactivo.", null);
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                revertir(connection, exception);
                throw exception;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo actualizar el producto.", exception);
        }
    }

    @Override
    public void eliminar(String codigo) {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "UPDATE productos SET activo = FALSE WHERE codigo = ? AND activo = TRUE")) {
            statement.setString(1, codigo);
            if (statement.executeUpdate() == 0) {
                throw new DataAccessException("El producto no existe o ya está inactivo.", null);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("No se pudo inactivar el producto.", exception);
        }
    }

    private static void completar(PreparedStatement statement, Producto producto, long categoriaId)
            throws SQLException {
        statement.setString(1, producto.getCodigo());
        statement.setString(2, producto.getNombre());
        statement.setString(3, producto.getEspecificacion());
        statement.setLong(4, categoriaId);
        statement.setBigDecimal(5, producto.getPrecio());
        statement.setInt(6, producto.getStock());
        statement.setInt(7, producto.getStockMinimo());
    }

    private static void completarFiltros(PreparedStatement statement, String filtro, String categoria)
            throws SQLException {
        String comodin = "%" + filtro + "%";
        statement.setString(1, comodin);
        statement.setString(2, comodin);
        statement.setString(3, comodin);
        statement.setString(4, categoria);
        statement.setString(5, categoria);
    }

    private static long obtenerOCrearCategoria(Connection connection, String nombre) throws SQLException {
        String sql = """
                INSERT INTO categorias (nombre) VALUES (?)
                ON CONFLICT (nombre) DO UPDATE SET nombre = EXCLUDED.nombre
                RETURNING id
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nombre);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getLong(1);
            }
        }
    }

    private static Producto mapear(ResultSet result) throws SQLException {
        return new Producto(result.getString("codigo"), result.getString("nombre"),
                result.getString("especificacion"), result.getString("categoria"),
                result.getBigDecimal("precio"), result.getInt("stock"), result.getInt("stock_minimo"));
    }

    private static void revertir(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }
}
