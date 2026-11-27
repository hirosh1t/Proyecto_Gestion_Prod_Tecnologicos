package app.dto;

import java.util.List;

import app.model.Pagina;
import app.model.Producto;

public record CatalogoResponse(List<ProductoResponse> productos, int total, int pagina, int paginas) {

    public static CatalogoResponse desde(Pagina<Producto> pagina) {
        return new CatalogoResponse(
                pagina.elementos().stream().map(ProductoResponse::desde).toList(),
                pagina.total(),
                pagina.numero(),
                pagina.paginas());
    }
}
