package app.dto;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

import app.model.Cliente;
import app.model.LineaPedido;
import app.model.Pedido;

public record PedidoResponse(String numero, String fecha, String estado, Cliente cliente, BigDecimal base,
        BigDecimal igv, BigDecimal total, List<LineaPedido> lineas) {

    public static PedidoResponse desde(Pedido pedido) {
        return new PedidoResponse(
                pedido.numero(),
                DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(pedido.fecha().withNano(0)),
                pedido.estado(),
                pedido.cliente(),
                pedido.importes().base(),
                pedido.importes().igv(),
                pedido.importes().total(),
                pedido.lineas());
    }
}
