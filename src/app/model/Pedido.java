package app.model;

import java.time.LocalDateTime;
import java.util.List;

public record Pedido(String numero, LocalDateTime fecha, String estado, Cliente cliente, Importes importes,
        List<LineaPedido> lineas) {
}
