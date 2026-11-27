package app.dto;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

import app.model.ReporteVentas;
import app.model.VentaResumen;

public record ReporteVentasResponse(String desde, String hasta, int pedidos, BigDecimal ingresos,
        List<Venta> ventas) {

    public record Venta(String numero, String fecha, String cliente, BigDecimal total) {

        private static Venta desde(VentaResumen venta) {
            return new Venta(
                    venta.numero(),
                    DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(venta.fecha().withNano(0)),
                    venta.cliente(),
                    venta.total());
        }
    }

    public static ReporteVentasResponse desde(ReporteVentas reporte) {
        return new ReporteVentasResponse(
                reporte.desde().toString(),
                reporte.hasta().toString(),
                reporte.pedidos(),
                reporte.ingresos(),
                reporte.ventas().stream().map(Venta::desde).toList());
    }
}
