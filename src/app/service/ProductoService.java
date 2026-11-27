package app.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import app.config.DatabaseConfig;
import app.exception.NotFoundException;
import app.model.Categoria;
import app.model.OrdenCatalogo;
import app.model.Pagina;
import app.model.Permiso;
import app.model.Producto;
import app.model.Sesion;
import app.repository.CategoriaRepository;
import app.repository.ProductoRepository;
import app.storage.ImagenStorage;

public class ProductoService {

    private static final String CODIGO_REPETIDO = "El código SKU ya pertenece a otro producto registrado";
    private static final String NO_EXISTE = "El producto no existe";
    private static final int PALABRAS_MAXIMAS = 8;
    private static final int PRODUCTOS_POR_PAGINA = 12;

    @FunctionalInterface
    private interface Cambio<T> {
        T aplicar(Connection conexion, String rutaImagen) throws SQLException;
    }

    private final DatabaseConfig database;
    private final AuthService autenticacion;
    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final ImagenStorage imagenes;

    public ProductoService(DatabaseConfig database, AuthService autenticacion, ProductoRepository productos,
            CategoriaRepository categorias, ImagenStorage imagenes) {
        this.database = database;
        this.autenticacion = autenticacion;
        this.productos = productos;
        this.categorias = categorias;
        this.imagenes = imagenes;
    }

    public Pagina<Producto> catalogo(String texto, Integer categoriaId, OrdenCatalogo orden, Integer pagina) {
        List<String> palabras = palabrasDe(texto);
        return database.transaccion(c -> {
            int total = productos.contarActivos(c, palabras, categoriaId);
            int paginas = Math.max(1, Math.ceilDiv(total, PRODUCTOS_POR_PAGINA));
            int numero = pagina == null ? 1 : Math.clamp(pagina, 1, paginas);
            long desplazamiento = (long) (numero - 1) * PRODUCTOS_POR_PAGINA;
            return new Pagina<>(
                    productos.buscarActivos(c, palabras, categoriaId, orden, PRODUCTOS_POR_PAGINA, desplazamiento),
                    total, numero, paginas);
        });
    }

    public Producto ficha(String codigo) {
        return database.transaccion(c -> productos.buscar(c, Producto.normalizarCodigo(codigo)))
                .filter(Producto::isActivo)
                .orElseThrow(() -> new NotFoundException(NO_EXISTE));
    }

    public List<Producto> listar(Sesion sesion) {
        return database.transaccion(c -> {
            exigirGestion(c, sesion);
            return productos.listar(c);
        });
    }

    public void registrar(Sesion sesion, Producto producto, Integer categoriaId, byte[] imagen) {
        conImagen(sesion, imagen, (c, ruta) -> {
            producto.setCategoria(categoria(c, categoriaId));
            producto.setImagen(ruta);
            if (!productos.insertar(c, producto))
                throw new IllegalArgumentException(CODIGO_REPETIDO);
            return null;
        });
    }

    public void actualizar(Sesion sesion, Producto cambios, Integer categoriaId, byte[] imagen) {
        String reemplazada = conImagen(sesion, imagen, (c, ruta) -> {
            Producto actual = existente(c, cambios.getCodigo());
            cambios.setCategoria(categoria(c, categoriaId));
            cambios.setImagen(ruta == null ? actual.getImagen() : ruta);
            productos.actualizar(c, cambios);
            return ruta == null ? null : actual.getImagen();
        });
        imagenes.eliminar(reemplazada);
    }

    public void ajustarStock(Sesion sesion, String codigo, Integer stock) {
        if (stock == null)
            throw new IllegalArgumentException("El stock es obligatorio");
        database.transaccion(c -> {
            exigirGestion(c, sesion);
            Producto producto = existente(c, Producto.normalizarCodigo(codigo));
            producto.setStock(stock);
            productos.cambiarStock(c, producto.getCodigo(), producto.getStock());
            return null;
        });
    }

    public void cambiarEstado(Sesion sesion, String codigo, Boolean activo) {
        if (activo == null)
            throw new IllegalArgumentException("Indique el estado del producto");
        database.transaccion(c -> {
            exigirGestion(c, sesion);
            if (!productos.cambiarEstado(c, Producto.normalizarCodigo(codigo), activo))
                throw new NotFoundException(NO_EXISTE);
            return null;
        });
    }

    private <T> T conImagen(Sesion sesion, byte[] imagen, Cambio<T> cambio) {
        database.transaccion(c -> {
            exigirGestion(c, sesion);
            return null;
        });
        String ruta = imagen == null ? null : imagenes.guardar(imagen);
        try {
            return database.transaccion(c -> {
                exigirGestion(c, sesion);
                return cambio.aplicar(c, ruta);
            });
        } catch (RuntimeException e) {
            imagenes.eliminar(ruta);
            throw e;
        }
    }

    private void exigirGestion(Connection c, Sesion sesion) throws SQLException {
        autenticacion.exigirPermiso(c, sesion, Permiso.GESTIONAR_CATALOGO);
    }

    private Producto existente(Connection c, String codigo) throws SQLException {
        return productos.buscar(c, codigo).orElseThrow(() -> new NotFoundException(NO_EXISTE));
    }

    private Categoria categoria(Connection c, Integer categoriaId) throws SQLException {
        if (categoriaId == null)
            throw new IllegalArgumentException("Elija una categoría");
        return categorias.buscar(c, categoriaId)
                .orElseThrow(() -> new IllegalArgumentException("La categoría no existe"));
    }

    private static List<String> palabrasDe(String texto) {
        if (texto == null || texto.isBlank())
            return List.of();
        String normalizado = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
        return Arrays.stream(normalizado.split("\\s+")).limit(PALABRAS_MAXIMAS).toList();
    }
}
