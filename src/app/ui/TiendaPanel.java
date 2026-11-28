package app.ui;

import app.models.Cliente;
import app.models.ClienteUsuario;
import app.models.DetalleVenta;
import app.models.Pagina;
import app.models.Producto;
import app.models.RegistroVenta;
import app.models.Venta;
import app.repositories.CarritoRepository;
import app.repositories.ClienteRepository;
import app.repositories.ProductoRepository;
import app.repositories.VentaRepository;
import app.services.ServicioVenta;
import app.services.ConfiguracionEnvio;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TiendaPanel extends JPanel {

    private static final int TAMANO_PAGINA = 12;

    private final ClienteUsuario usuario;
    private final ClienteRepository clientes;
    private final ProductoRepository productos;
    private final VentaRepository ventas;
    private final ServicioVenta servicioVenta;
    private final CarritoRepository carritoRepository = new CarritoRepository();
    private final Map<String, Integer> carrito = new LinkedHashMap<>();
    private final JTextField busqueda = new JTextField();
    private final JComboBox<String> categoria = new JComboBox<>();
    private final JComboBox<String> orden = new JComboBox<>(new String[]{
            "Nombre", "Precio: menor a mayor", "Precio: mayor a menor", "Mayor stock"});
    private final JSpinner cantidad = new JSpinner(new SpinnerNumberModel(1, 1, 100_000, 1));
    private final JButton agregarAlCarritoBoton = new JButton("Agregar al carrito");
    private final JTextField direccion = new JTextField();
    private final JLabel paginaTexto = new JLabel();
    private final JLabel totalTexto = new JLabel("Total: 0.00");
    private final TablaNoEditable productosModelo = new TablaNoEditable(
            new Object[]{"Código", "Producto", "Categoría", "Precio", "Stock", "Estado"});
    private final TablaNoEditable carritoModelo = new TablaNoEditable(
            new Object[]{"Código", "Producto", "Cantidad", "Precio", "Subtotal"});
    private final JTable tablaProductos = new JTable(productosModelo);
    private final JTable tablaCarrito = new JTable(carritoModelo);
    private int paginaActual = 1;
    private String codigoSeleccionado;

    public TiendaPanel(ClienteUsuario usuario, ClienteRepository clientes,
            ProductoRepository productos, VentaRepository ventas) {
        super(new BorderLayout(8, 8));
        this.usuario = usuario;
        this.clientes = clientes;
        this.productos = productos;
        this.ventas = ventas;
        this.servicioVenta = new ServicioVenta(clientes, productos, ventas);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel catalogo = construirCatalogo();
        JPanel panelCarrito = construirCarrito();
        JTabbedPane areas = new JTabbedPane();
        areas.addTab("Catálogo", catalogo);
        areas.addTab("Carrito y compra", panelCarrito);
        areas.addTab("Mis pedidos", construirHistorial());
        add(areas, BorderLayout.CENTER);

        try {
            carrito.putAll(carritoRepository.cargar(usuario.getNombreUsuario()));
            cargarCategorias();
            refrescarCatalogo();
            refrescarCarrito();
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private JPanel construirCatalogo() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel filtros = new JPanel(new GridLayout(0, 4, 6, 6));
        filtros.add(new JLabel("Buscar por nombre, SKU o especificación"));
        filtros.add(busqueda);
        filtros.add(new JLabel("Categoría"));
        filtros.add(categoria);
        filtros.add(new JLabel("Ordenar"));
        filtros.add(orden);
        JButton anterior = new JButton("Anterior");
        JButton siguiente = new JButton("Siguiente");
        JButton ficha = new JButton("Ver ficha técnica");
        filtros.add(anterior);
        filtros.add(paginaTexto);
        filtros.add(siguiente);
        filtros.add(ficha);
        filtros.add(new JLabel("Cantidad"));
        filtros.add(cantidad);
        filtros.add(agregarAlCarritoBoton);
        anterior.addActionListener(event -> cambiarPagina(-1));
        siguiente.addActionListener(event -> cambiarPagina(1));
        ficha.addActionListener(event -> mostrarFicha());
        agregarAlCarritoBoton.setEnabled(false);
        agregarAlCarritoBoton.addActionListener(event -> agregarAlCarrito());
        busqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { reiniciarCatalogo(); }
            @Override public void removeUpdate(DocumentEvent event) { reiniciarCatalogo(); }
            @Override public void changedUpdate(DocumentEvent event) { reiniciarCatalogo(); }
        });
        categoria.addActionListener(event -> reiniciarCatalogo());
        orden.addActionListener(event -> reiniciarCatalogo());
        tablaProductos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tablaProductos.setAutoCreateRowSorter(true);
        tablaProductos.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && tablaProductos.getSelectedRow() >= 0) {
                codigoSeleccionado = productosModelo.getValueAt(
                        tablaProductos.convertRowIndexToModel(tablaProductos.getSelectedRow()), 0).toString();
                actualizarBotonCarrito();
            } else if (tablaProductos.getSelectedRow() < 0) {
                codigoSeleccionado = null;
                agregarAlCarritoBoton.setEnabled(false);
            }
        });
        panel.add(filtros, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirCarrito() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel checkout = new JPanel(new GridLayout(0, 2, 6, 6));
        checkout.setBorder(BorderFactory.createTitledBorder("Resumen de compra"));
        checkout.add(new JLabel("Dirección de envío"));
        checkout.add(direccion);
        checkout.add(new JLabel("Dirección guardada"));
        JButton cargarDireccion = new JButton("Usar dirección del perfil");
        cargarDireccion.addActionListener(event -> cargarDireccionPerfil());
        checkout.add(cargarDireccion);
        checkout.add(new JLabel("Costo de envío"));
        BigDecimal costoFlete = costoEnvio();
        checkout.add(new JLabel(costoFlete.toPlainString()));
        JButton modificar = new JButton("Modificar cantidad");
        JButton quitar = new JButton("Quitar producto");
        JButton vaciar = new JButton("Vaciar carrito");
        JButton confirmar = new JButton("Confirmar compra");
        modificar.addActionListener(event -> modificarCantidad());
        quitar.addActionListener(event -> quitarProducto());
        vaciar.addActionListener(event -> vaciarCarrito());
        confirmar.addActionListener(event -> confirmarCompra());
        checkout.add(modificar);
        checkout.add(quitar);
        checkout.add(vaciar);
        checkout.add(confirmar);
        checkout.add(totalTexto);
        checkout.add(new JLabel());
        try {
            direccion.setText(clientes.buscarPorId(usuario.getDocumento())
                    .map(Cliente::getDireccion).orElse(""));
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
        tablaCarrito.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);
        panel.add(checkout, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel construirHistorial() {
        TablaNoEditable modelo = new TablaNoEditable(new Object[]{"Número", "Fecha", "Total"});
        JPanel panel = new JPanel(new BorderLayout());
        JButton actualizar = new JButton("Actualizar historial");
        actualizar.addActionListener(event -> cargarHistorial(modelo));
        panel.add(actualizar, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);
        cargarHistorial(modelo);
        return panel;
    }

    private void cargarHistorial(TablaNoEditable modelo) {
        try {
            modelo.setRowCount(0);
            Cliente cliente = clientes.buscarPorId(usuario.getDocumento())
                    .orElseThrow(() -> new IllegalArgumentException("No se encontró el perfil del cliente."));
            for (RegistroVenta venta : ventas.listarHistorialCliente(cliente.getDocumento())) {
                modelo.addRow(new Object[]{venta.numeroVenta(), venta.fecha(), venta.total()});
            }
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void cargarDireccionPerfil() {
        try {
            direccion.setText(clientes.buscarPorId(usuario.getDocumento())
                    .map(Cliente::getDireccion).orElse(""));
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void cargarCategorias() {
        List<String> opciones = new ArrayList<>();
        opciones.add("Todas");
        opciones.addAll(productos.listarCategorias());
        categoria.setModel(new DefaultComboBoxModel<>(opciones.toArray(String[]::new)));
    }

    private void refrescarCatalogo() {
        try {
            productosModelo.setRowCount(0);
            String cat = categoria.getSelectedItem() == null || "Todas".equals(categoria.getSelectedItem())
                    ? "" : categoria.getSelectedItem().toString();
            String criterio = switch (orden.getSelectedIndex()) {
                case 1 -> "PRECIO_ASC";
                case 2 -> "PRECIO_DESC";
                case 3 -> "STOCK_DESC";
                default -> "NOMBRE";
            };
            Pagina<Producto> resultado = productos.listarPagina(busqueda.getText(), cat,
                    criterio, paginaActual, TAMANO_PAGINA);
            paginaActual = resultado.paginaActual();
            paginaTexto.setText("Página " + paginaActual + " / " + resultado.totalPaginas()
                    + " — " + resultado.totalElementos() + " productos");
            for (Producto item : resultado.elementos()) {
                String disponibilidad = item.getStock() == 0 ? "Agotado"
                        : item.getStock() <= item.getStockMinimo() ? "Stock bajo" : "Disponible";
                productosModelo.addRow(new Object[]{item.getCodigo(), item.getNombre(),
                        item.getCategoria(), item.getPrecio(), item.getStock(), disponibilidad});
            }
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void agregarAlCarrito() {
        if (codigoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto del catálogo.");
            return;
        }
        try {
            Producto item = productos.buscarPorId(codigoSeleccionado)
                    .orElseThrow(() -> new IllegalArgumentException("El producto ya no está disponible."));
            int nuevasUnidades = (Integer) cantidad.getValue();
            int acumulado = carrito.getOrDefault(item.getCodigo(), 0) + nuevasUnidades;
            if (item.getStock() == 0 || acumulado > item.getStock()) {
                throw new IllegalArgumentException("No hay existencias suficientes. Disponibles: " + item.getStock());
            }
            carrito.put(item.getCodigo(), acumulado);
            persistirCarrito();
            refrescarCarrito();
            actualizarBotonCarrito();
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void modificarCantidad() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto del carrito.");
            return;
        }
        int modeloFila = tablaCarrito.convertRowIndexToModel(fila);
        String codigo = carritoModelo.getValueAt(modeloFila, 0).toString();
        Producto item = productos.buscarPorId(codigo)
                .orElseThrow(() -> new IllegalArgumentException("El producto ya no está disponible."));
        Object valor = JOptionPane.showInputDialog(this, "Nueva cantidad (máximo "
                + item.getStock() + "):", "Modificar carrito", JOptionPane.QUESTION_MESSAGE,
                null, null, carrito.get(codigo));
        if (valor == null) {
            return;
        }
        try {
            int unidades = Integer.parseInt(valor.toString());
            if (unidades <= 0 || unidades > item.getStock()) {
                throw new IllegalArgumentException("La cantidad debe estar entre 1 y " + item.getStock() + ".");
            }
            carrito.put(codigo, unidades);
            persistirCarrito();
            refrescarCarrito();
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void quitarProducto() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto del carrito.");
            return;
        }
        carrito.remove(carritoModelo.getValueAt(tablaCarrito.convertRowIndexToModel(fila), 0).toString());
        persistirCarrito();
        refrescarCarrito();
    }

    private void vaciarCarrito() {
        if (JOptionPane.showConfirmDialog(this, "¿Vaciar el carrito completo?",
                "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            carrito.clear();
            persistirCarrito();
            refrescarCarrito();
        }
    }

    private void refrescarCarrito() {
        try {
            carritoModelo.setRowCount(0);
            BigDecimal suma = BigDecimal.ZERO;
            for (Map.Entry<String, Integer> linea : carrito.entrySet()) {
                Producto item = productos.buscarPorId(linea.getKey()).orElse(null);
                if (item == null) {
                    carritoModelo.addRow(new Object[]{linea.getKey(), "Producto no disponible",
                            linea.getValue(), "-", "-"});
                    continue;
                }
                BigDecimal subtotal = item.getPrecio().multiply(BigDecimal.valueOf(linea.getValue()));
                suma = suma.add(subtotal);
                carritoModelo.addRow(new Object[]{item.getCodigo(), item.getNombre(),
                        linea.getValue(), item.getPrecio(), subtotal});
            }
            totalTexto.setText("Total con envío: "
                    + suma.add(costoEnvio()).setScale(2, RoundingMode.HALF_UP).toPlainString());
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void confirmarCompra() {
        try {
            if (direccion.getText().isBlank()) {
                throw new IllegalArgumentException("Completa tu dirección de envío en el perfil o en esta pantalla.");
            }
            Venta venta = servicioVenta.registrar(usuario.getDocumento(), carrito,
                    direccion.getText(), costoEnvio());
            StringBuilder recibo = new StringBuilder("Orden: ").append(venta.getNumeroVenta())
                    .append("\nCliente: ").append(venta.getCliente().getNombre()).append("\n\n");
            for (DetalleVenta detalle : venta.getDetalles()) {
                recibo.append(detalle.getProducto().getNombre()).append(" × ")
                        .append(detalle.getCantidad()).append(" = ")
                        .append(detalle.getSubtotal()).append('\n');
            }
            recibo.append("Envío: ").append(venta.getCostoEnvio())
                    .append("\nDirección: ").append(venta.getDireccionEnvio())
                    .append("\n\nTotal: ").append(venta.getTotalPagar());
            JOptionPane.showMessageDialog(this, recibo.toString(), "Comprobante de compra",
                    JOptionPane.INFORMATION_MESSAGE);
            carrito.clear();
            persistirCarrito();
            refrescarCarrito();
            refrescarCatalogo();
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void mostrarFicha() {
        if (codigoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto del catálogo.");
            return;
        }
        try {
            Producto item = productos.buscarPorId(codigoSeleccionado).orElseThrow();
            String estado = item.getStock() == 0 ? "Agotado" : item.getStock() + " disponibles";
            JPanel ficha = new JPanel(new BorderLayout(8, 8));
            ficha.add(new JLabel("<html><b>" + escapar(item.getNombre()) + "</b><br>"
                    + "Código: " + escapar(item.getCodigo()) + "<br>Categoría: "
                    + escapar(item.getCategoria()) + "<br>Precio: " + item.getPrecio()
                    + "<br>Disponibilidad: " + estado + "<br><br>"
                    + escapar(item.getEspecificacion()).replace("\n", "<br>") + "</html>"),
                    BorderLayout.CENTER);
            byte[] imagen = productos.obtenerImagen(item.getCodigo());
            if (imagen != null) {
                var buffered = ImageIO.read(new ByteArrayInputStream(imagen));
                if (buffered != null) {
                    ficha.add(new JLabel(new ImageIcon(buffered.getScaledInstance(180, 180,
                            java.awt.Image.SCALE_SMOOTH))), BorderLayout.WEST);
                }
            }
            JOptionPane.showMessageDialog(this, ficha, "Ficha técnica", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception exception) {
            mostrarError(exception instanceof RuntimeException runtime ? runtime
                    : new IllegalArgumentException("No se pudo cargar la ficha técnica.", exception));
        }
    }

    private void persistirCarrito() {
        carritoRepository.guardar(usuario.getNombreUsuario(), carrito);
    }

    private void actualizarBotonCarrito() {
        if (codigoSeleccionado == null) {
            agregarAlCarritoBoton.setEnabled(false);
            return;
        }
        try {
            Producto item = productos.buscarPorId(codigoSeleccionado).orElse(null);
            agregarAlCarritoBoton.setEnabled(item != null && item.getStock() > 0
                    && carrito.getOrDefault(codigoSeleccionado, 0) < item.getStock());
        } catch (RuntimeException exception) {
            agregarAlCarritoBoton.setEnabled(false);
            mostrarError(exception);
        }
    }

    private void cambiarPagina(int delta) {
        paginaActual = Math.max(1, paginaActual + delta);
        refrescarCatalogo();
    }

    private void reiniciarCatalogo() {
        paginaActual = 1;
        refrescarCatalogo();
    }

    private BigDecimal costoEnvio() {
        return ConfiguracionEnvio.costoEnvio();
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void mostrarError(RuntimeException exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(),
                "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
    }
}
