package app.ui;

import app.models.RegistroVenta;
import app.models.ProductoVendido;
import app.models.Producto;
import app.models.ResumenCliente;
import app.repositories.ClienteRepository;
import app.repositories.ProductoRepository;
import app.repositories.VentaRepository;
import app.services.ExportadorCsv;
import app.services.ExportadorReporte;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class ReportePanel extends JPanel {

    private final VentaRepository ventas;
    private final ClienteRepository clientes;
    private final ProductoRepository productos;
    private final ExportadorReporte exportador = new ExportadorCsv();
    private final JTextField desde = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField hasta = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<String> tipoReporte = new JComboBox<>(
            new String[]{"Ventas", "Inventario", "Productos más vendidos", "Clientes y consumo"});
    private final JLabel resumen = new JLabel("Ventas: 0 | Total: 0.00");
    private final TablaNoEditable modelo = new TablaNoEditable(
            new Object[]{"Número", "Cliente", "Fecha", "Total"});
    private final TablaNoEditable modeloProductos = new TablaNoEditable(
            new Object[]{"Código", "Producto", "Unidades vendidas", "Importe"});
    private final JTable tablaVentas = new JTable(modelo);
    private final JTable tablaProductos = new JTable(modeloProductos);
    private List<RegistroVenta> registros = List.of();
    private List<ProductoVendido> productosVendidos = List.of();
    private List<Producto> inventario = List.of();
    private List<ResumenCliente> resumenClientes = List.of();

    public ReportePanel(VentaRepository ventas, ClienteRepository clientes, ProductoRepository productos) {
        super(new BorderLayout(10, 10));
        this.ventas = ventas;
        this.clientes = clientes;
        this.productos = productos;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.add(new JLabel("Desde (AAAA-MM-DD)"));
        filtros.add(desde);
        filtros.add(new JLabel("Hasta"));
        filtros.add(hasta);
        filtros.add(tipoReporte);
        JButton consultar = new JButton("Consultar");
        JButton exportar = new JButton("Exportar CSV");
        consultar.addActionListener(event -> consultar());
        exportar.addActionListener(event -> exportar());
        filtros.add(consultar);
        filtros.add(exportar);
        add(filtros, BorderLayout.NORTH);
        JTabbedPane resultados = new JTabbedPane();
        resultados.addTab("Ventas", new JScrollPane(tablaVentas));
        resultados.addTab("Productos más vendidos", new JScrollPane(tablaProductos));
        tablaVentas.setAutoCreateRowSorter(true);
        tablaProductos.setAutoCreateRowSorter(true);
        add(resultados, BorderLayout.CENTER);
        add(resumen, BorderLayout.SOUTH);
        consultar();
    }

    private void consultar() {
        try {
            LocalDate fechaDesde = LocalDate.parse(desde.getText().trim());
            LocalDate fechaHasta = LocalDate.parse(hasta.getText().trim());
            registros = ventas.listarPorPeriodo(fechaDesde, fechaHasta);
            modelo.setRowCount(0);
            modeloProductos.setRowCount(0);
            BigDecimal total = BigDecimal.ZERO;
            for (RegistroVenta registro : registros) {
                modelo.addRow(new Object[]{registro.numeroVenta(), registro.cliente(),
                        registro.fecha(), registro.total()});
                total = total.add(registro.total());
            }
            productosVendidos = ventas.listarProductosMasVendidos(fechaDesde, fechaHasta);
            for (ProductoVendido producto : productosVendidos) {
                modeloProductos.addRow(new Object[]{producto.codigo(), producto.nombre(),
                        producto.unidades(), producto.importe()});
            }
            inventario = productos.listar();
            resumenClientes = clientes.listarResumenCompras();
            resumen.setText("Ventas: " + registros.size() + " | Total: " + total.toPlainString());
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "No se pudo consultar el reporte", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportar() {
        JFileChooser selector = new JFileChooser();
        String base = switch (tipoReporte.getSelectedIndex()) {
            case 1 -> "reporte_inventario.csv";
            case 2 -> "reporte_productos_mas_vendidos.csv";
            case 3 -> "reporte_clientes.csv";
            default -> "reporte_ventas.csv";
        };
        selector.setSelectedFile(new java.io.File(base));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            switch (tipoReporte.getSelectedIndex()) {
                case 1 -> exportador.exportarInventario(inventario, selector.getSelectedFile().toPath());
                case 2 -> exportador.exportarProductosVendidos(productosVendidos,
                        selector.getSelectedFile().toPath());
                case 3 -> exportador.exportarClientes(resumenClientes, selector.getSelectedFile().toPath());
                default -> exportador.exportarVentas(registros, selector.getSelectedFile().toPath());
            }
            JOptionPane.showMessageDialog(this, "Reporte exportado correctamente.");
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar el archivo: " + exception.getMessage(),
                    "Error de exportación", JOptionPane.ERROR_MESSAGE);
        }
    }
}
