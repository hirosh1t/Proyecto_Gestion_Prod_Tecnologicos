package app.model;

import java.util.List;

public record Pagina<T>(List<T> elementos, int total, int numero, int paginas) {
}
