package app.ui.pages.reportes;

import app.models.Producto;
import app.models.ProductoVendido;
import app.models.RegistroVenta;
import app.models.ResumenCliente;
import app.repositories.ClienteRepository;
import app.repositories.ProductoRepository;
import app.repositories.VentaRepository;
import app.services.ExportadorCsv;
import app.services.ExportadorReporte;
import app.ui.components.Botones;
import app.ui.components.CampoFormulario;
import app.ui.components.Columna;
import app.ui.components.Consulta;
import app.ui.components.Dialogos;
import app.ui.components.Disponibilidad;
import app.ui.components.Formatos;
import app.ui.components.Icono;
import app.ui.components.Indicador;
import app.ui.components.Notificaciones;
import app.ui.components.Paneles;
import app.ui.components.Refrescable;
import app.ui.components.TablaDatos;
import app.ui.components.Tarea;
import app.ui.components.Tarjeta;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public final class ReportesPagina extends JPanel implements Refrescable {

    private static final int ANCHO_FECHA = 160;
    private static final String[] ARCHIVOS = {"reporte_ventas.csv", "reporte_productos_mas_vendidos.csv",
            "reporte_inventario.csv", "reporte_clientes.csv"};

    private record Datos(List<RegistroVenta> ventas, List<ProductoVendido> vendidos, List<Producto> inventario,
            List<ResumenCliente> clientes) {
    }

    @FunctionalInterface
    private interface Exportacion {
        void escribir(Path destino) throws IOException;
    }

    private final VentaRepository ventas;
    private final ClienteRepository clientes;
    private final ProductoRepository productos;
    private final ExportadorReporte exportador = new ExportadorCsv();
    private final Consulta consulta = new Consulta();
    private final CampoFormulario desde = CampoFormulario.texto("Desde", "AAAA-MM-DD");
    private final CampoFormulario hasta = CampoFormulario.texto("Hasta", "AAAA-MM-DD");
    private final Indicador cantidad = new Indicador("Ventas del periodo");
    private final Indicador total = new Indicador("Total vendido");
    private final Indicador unidades = new Indicador("Unidades vendidas");
    private final Indicador alertas = new Indicador("Stock bajo o agotado");
    private final TablaDatos<RegistroVenta> tablaVentas = new TablaDatos<>("No hay ventas en el periodo.",
            Columna.texto("Número", 110, RegistroVenta::numeroVenta),
            Columna.texto("Cliente", 220, RegistroVenta::cliente),
            Columna.fecha("Fecha", 150, RegistroVenta::fecha),
            Columna.importe("Total", 100, RegistroVenta::total));
    private final TablaDatos<ProductoVendido> tablaVendidos = new TablaDatos<>("No hay ventas en el periodo.",
            Columna.texto("Código", 100, ProductoVendido::codigo),
            Columna.texto("Producto", 260, ProductoVendido::nombre),
            Columna.entero("Unidades", 90, ProductoVendido::unidades),
            Columna.importe("Importe", 100, ProductoVendido::importe));
    private final TablaDatos<Producto> tablaInventario = new TablaDatos<>("No hay productos registrados.",
            Columna.texto("Código", 90, Producto::getCodigo),
            Columna.texto("Producto", 220, Producto::getNombre),
            Columna.texto("Categoría", 110, Producto::getCategoria),
            Columna.importe("Precio", 80, Producto::getPrecio),
            Columna.entero("Stock", 60, producto -> (long) producto.getStock()),
            Columna.etiqueta("Estado", 100, Disponibilidad::de));
    private final TablaDatos<ResumenCliente> tablaClientes = new TablaDatos<>("No hay clientes registrados.",
            Columna.texto("Documento", 100, fila -> fila.cliente().getDocumento()),
            Columna.texto("Cliente", 240, fila -> fila.cliente().getNombre()),
            Columna.entero("Compras", 80, ResumenCliente::cantidadCompras),
            Columna.importe("Total comprado", 130, ResumenCliente::totalComprado));
    private final JTabbedPane pestanas = new JTabbedPane();
    private final JButton exportar = Botones.secundario("Exportar CSV", Icono.EXPORTAR);
    private Datos datos;

    public ReportesPagina(VentaRepository ventas, ClienteRepository clientes, ProductoRepository productos) {
        super(new BorderLayout(0, 10));
        this.ventas = ventas;
        this.clientes = clientes;
        this.productos = productos;

        desde.escribir(LocalDate.now().withDayOfMonth(1).toString());
        hasta.escribir(LocalDate.now().toString());
        desde.alConfirmar(this::refrescar);
        hasta.alConfirmar(this::refrescar);
        JButton consultar = Botones.primario("Consultar", Icono.BUSCAR);
        consultar.addActionListener(event -> refrescar());
        JButton esteMes = Botones.enlace("Este mes", () -> periodo(LocalDate.now().withDayOfMonth(1)));
        JButton esteAnio = Botones.enlace("Este año", () -> periodo(LocalDate.now().withDayOfYear(1)));
        exportar.setEnabled(false);
        exportar.addActionListener(event -> exportar());

        desde.setPreferredSize(new Dimension(ANCHO_FECHA, desde.getPreferredSize().height));
        hasta.setPreferredSize(new Dimension(ANCHO_FECHA, hasta.getPreferredSize().height));
        JPanel filtros = Paneles.extremos(Paneles.fila(desde, hasta, consultar, esteMes, esteAnio), null);
        JPanel indicadores = Paneles.transparente(new GridLayout(1, 4, 10, 0));
        indicadores.add(cantidad);
        indicadores.add(total);
        indicadores.add(unidades);
        indicadores.add(alertas);
        add(Paneles.columna(6, filtros, indicadores), BorderLayout.NORTH);

        pestanas.addTab("Ventas", tablaVentas);
        pestanas.addTab("Productos más vendidos", tablaVendidos);
        pestanas.addTab("Inventario", tablaInventario);
        pestanas.addTab("Clientes y consumo", tablaClientes);
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.add(pestanas);
        add(tarjeta, BorderLayout.CENTER);
        add(Paneles.extremos(null, exportar), BorderLayout.SOUTH);
        refrescar();
    }

    @Override
    public void refrescar() {
        Optional<LocalDate> inicio = fecha(desde);
        Optional<LocalDate> fin = fecha(hasta);
        if (inicio.isEmpty() || fin.isEmpty()) {
            return;
        }
        if (!hasta.exigir(!fin.get().isBefore(inicio.get()), "No puede ser anterior a «Desde».")) {
            return;
        }
        consulta.solicitar(() -> new Datos(ventas.listarPorPeriodo(inicio.get(), fin.get()),
                ventas.listarProductosMasVendidos(inicio.get(), fin.get()), productos.listar(),
                clientes.listarResumenCompras()), this::mostrar,
                error -> Notificaciones.error(this, error.getMessage()));
    }

    private void periodo(LocalDate inicio) {
        desde.escribir(inicio.toString());
        hasta.escribir(LocalDate.now().toString());
        refrescar();
    }

    private void mostrar(Datos nuevos) {
        datos = nuevos;
        tablaVentas.mostrar(datos.ventas());
        tablaVendidos.mostrar(datos.vendidos());
        tablaInventario.mostrar(datos.inventario());
        tablaClientes.mostrar(datos.clientes());
        cantidad.mostrar(Integer.toString(datos.ventas().size()));
        total.mostrar(Formatos.importe(datos.ventas().stream().map(RegistroVenta::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add)));
        unidades.mostrar(Long.toString(datos.vendidos().stream().mapToLong(ProductoVendido::unidades).sum()));
        alertas.mostrar(Long.toString(datos.inventario().stream()
                .filter(producto -> producto.getStock() <= producto.getStockMinimo()).count()));
        exportar.setEnabled(true);
    }

    private void exportar() {
        int pestana = pestanas.getSelectedIndex();
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File(ARCHIVOS[pestana]));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        if (archivo.exists() && !Dialogos.confirmar(this, "Reemplazar archivo",
                "«" + archivo.getName() + "» ya existe. ¿Reemplazarlo?", "Reemplazar")) {
            return;
        }
        Datos vigentes = datos;
        Exportacion exportacion = switch (pestana) {
            case 1 -> destino -> exportador.exportarProductosVendidos(vigentes.vendidos(), destino);
            case 2 -> destino -> exportador.exportarInventario(vigentes.inventario(), destino);
            case 3 -> destino -> exportador.exportarClientes(vigentes.clientes(), destino);
            default -> destino -> exportador.exportarVentas(vigentes.ventas(), destino);
        };
        Tarea.realizar(() -> {
            try {
                exportacion.escribir(archivo.toPath());
            } catch (IOException exception) {
                throw new UncheckedIOException("No se pudo guardar el archivo: " + exception.getMessage(),
                        exception);
            }
        }, () -> Notificaciones.exito(this, "Reporte exportado correctamente."),
                error -> Notificaciones.error(this, error.getMessage()));
    }

    private static Optional<LocalDate> fecha(CampoFormulario campo) {
        try {
            LocalDate valor = LocalDate.parse(campo.valor());
            campo.limpiarError();
            return Optional.of(valor);
        } catch (DateTimeParseException exception) {
            campo.exigir(false, "Usa AAAA-MM-DD.");
            return Optional.empty();
        }
    }
}
