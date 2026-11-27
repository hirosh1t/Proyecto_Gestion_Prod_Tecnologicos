package app.controller;

import java.util.Base64;
import java.util.List;

import app.dto.CatalogoResponse;
import app.dto.EstadoProductoRequest;
import app.dto.ProductoRequest;
import app.dto.ProductoResponse;
import app.dto.StockRequest;
import app.model.OrdenCatalogo;
import app.model.Producto;
import app.model.Sesion;
import app.service.AuthService;
import app.service.ProductoService;
import app.web.Request;
import app.web.Response;
import app.web.Router;

public class ProductoController {

    private static final int TAMANO_MAXIMO_CON_IMAGEN = 3 * 1024 * 1024;

    private final AuthService auth;
    private final ProductoService productos;

    public ProductoController(AuthService auth, ProductoService productos) {
        this.auth = auth;
        this.productos = productos;
    }

    public void registrarRutas(Router router) {
        router.get("/api/catalogo", this::catalogo);
        router.get("/api/catalogo/{codigo}", this::ficha);
        router.get("/api/productos", this::listar);
        router.post("/api/productos", this::registrar);
        router.put("/api/productos/{codigo}", this::actualizar);
        router.put("/api/productos/{codigo}/stock", this::ajustarStock);
        router.put("/api/productos/{codigo}/estado", this::cambiarEstado);
    }

    private Response catalogo(Request request) {
        return Response.ok(CatalogoResponse.desde(productos.catalogo(
                request.consulta("q"),
                request.consultaEntera("categoria"),
                OrdenCatalogo.desde(request.consulta("orden")),
                request.consultaEntera("pagina"))));
    }

    private Response ficha(Request request) {
        return Response.ok(ProductoResponse.desde(productos.ficha(request.parametro("codigo"))));
    }

    private Response listar(Request request) {
        List<Producto> inventario = productos.listar(auth.exigirSesion(request.sesionId()));
        return Response.ok(inventario.stream().map(ProductoResponse::desde).toList());
    }

    private Response registrar(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        ProductoRequest datos = request.cuerpo(ProductoRequest.class, TAMANO_MAXIMO_CON_IMAGEN);
        if (datos.stock() == null)
            throw new IllegalArgumentException("El stock es obligatorio");
        Producto producto = new Producto(
                datos.codigo(), datos.nombre(), datos.especificacion(), datos.precio(), datos.stock());
        productos.registrar(sesion, producto, datos.categoriaId(), decodificar(datos.imagen()));
        return Response.creado();
    }

    private Response actualizar(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        ProductoRequest datos = request.cuerpo(ProductoRequest.class, TAMANO_MAXIMO_CON_IMAGEN);
        Producto cambios = new Producto(
                request.parametro("codigo"), datos.nombre(), datos.especificacion(), datos.precio(), 0);
        productos.actualizar(sesion, cambios, datos.categoriaId(), decodificar(datos.imagen()));
        return Response.sinContenido();
    }

    private Response ajustarStock(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        productos.ajustarStock(sesion, request.parametro("codigo"), request.cuerpo(StockRequest.class).stock());
        return Response.sinContenido();
    }

    private Response cambiarEstado(Request request) {
        Sesion sesion = auth.exigirSesion(request.sesionId());
        Boolean activo = request.cuerpo(EstadoProductoRequest.class).activo();
        productos.cambiarEstado(sesion, request.parametro("codigo"), activo);
        return Response.sinContenido();
    }

    private static byte[] decodificar(String imagen) {
        if (imagen == null || imagen.isEmpty())
            return null;
        try {
            return Base64.getDecoder().decode(imagen);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("La imagen no se pudo leer", e);
        }
    }
}
