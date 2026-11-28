package app.services;

import app.models.RegistroVenta;
import app.models.Producto;
import app.models.ProductoVendido;
import app.models.ResumenCliente;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface ExportadorReporte {
    void exportarVentas(List<RegistroVenta> ventas, Path destino) throws IOException;
    void exportarInventario(List<Producto> productos, Path destino) throws IOException;
    void exportarProductosVendidos(List<ProductoVendido> productos, Path destino) throws IOException;
    void exportarClientes(List<ResumenCliente> clientes, Path destino) throws IOException;
}
