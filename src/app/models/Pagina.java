package app.models;

import java.util.List;

public record Pagina<T>(List<T> elementos, int paginaActual, int totalPaginas, long totalElementos) {
    public Pagina {
        elementos = List.copyOf(elementos);
    }
}
