package app.services;

import app.models.RegistroVenta;
import app.models.Producto;
import app.models.ProductoVendido;
import app.models.ResumenCliente;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public final class ExportadorCsv implements ExportadorReporte {

    @Override
    public void exportarVentas(List<RegistroVenta> ventas, Path destino) throws IOException {
        escribir(destino, "Numero de venta,Cliente,Fecha,Total",
                ventas.stream().map(venta -> csv(venta.numeroVenta()) + "," + csv(venta.cliente()) + ","
                        + csv(venta.fecha().toString()) + "," + venta.total().toPlainString()).toList());
    }

    @Override
    public void exportarInventario(List<Producto> productos, Path destino) throws IOException {
        escribir(destino, "Codigo,Producto,Categoria,Especificacion,Precio,Stock,Stock minimo",
                productos.stream().map(producto -> csv(producto.getCodigo()) + ","
                        + csv(producto.getNombre()) + "," + csv(producto.getCategoria()) + ","
                        + csv(producto.getEspecificacion()) + "," + producto.getPrecio().toPlainString()
                        + "," + producto.getStock() + "," + producto.getStockMinimo()).toList());
    }

    @Override
    public void exportarProductosVendidos(List<ProductoVendido> productos, Path destino) throws IOException {
        escribir(destino, "Codigo,Producto,Unidades vendidas,Importe",
                productos.stream().map(producto -> csv(producto.codigo()) + ","
                        + csv(producto.nombre()) + "," + producto.unidades() + ","
                        + producto.importe().toPlainString()).toList());
    }

    @Override
    public void exportarClientes(List<ResumenCliente> clientes, Path destino) throws IOException {
        escribir(destino, "Documento,Nombre,Correo,Telefono,Cantidad compras,Total comprado",
                clientes.stream().map(resumen -> csv(resumen.cliente().getDocumento()) + ","
                        + csv(resumen.cliente().getNombre()) + ","
                        + csv(resumen.cliente().getCorreo() == null ? "" : resumen.cliente().getCorreo()) + ","
                        + csv(resumen.cliente().getTelefono()) + "," + resumen.cantidadCompras() + ","
                        + resumen.totalComprado().toPlainString()).toList());
    }

    private static void escribir(Path destino, String encabezado, List<String> filas) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(destino, StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write(encabezado);
            writer.newLine();
            for (String fila : filas) {
                writer.write(fila);
                writer.newLine();
            }
        }
    }

    private static String csv(String value) {
        String seguro = value.stripLeading().matches("^[=+\\-@].*") ? "'" + value : value;
        return "\"" + seguro.replace("\"", "\"\"") + "\"";
    }
}
