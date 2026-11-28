package app.ui;

import app.models.Cliente;
import app.models.DetalleVenta;
import app.models.Permiso;
import app.models.Producto;
import app.models.Usuario;
import app.models.Venta;
import app.repositories.ClienteRepository;
import app.repositories.CarritoRepository;
import app.repositories.ProductoRepository;
import app.services.ServicioVenta;
import app.services.ConfiguracionEnvio;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class VentaPanel extends JPanel {

    private final ClienteRepository clientes;
    private final ProductoRepository productos;
    private final ServicioVenta servicioVenta;
    private final CarritoRepository carritoRepository = new CarritoRepository();
    private final JComboBox<Cliente> cliente = new JComboBox<>();
    private final JComboBox<Producto> producto = new JComboBox<>();
    private final JTextField cantidad = new JTextField("1");
    private final JTextField direccionEnvio = new JTextField();
    private final JTextField costoEnvio = new JTextField(ConfiguracionEnvio.costoEnvio().toPlainString());
    private final JLabel total = new JLabel("Total: 0.00");
    private final TablaNoEditable modelo = new TablaNoEditable(
            new Object[]{"Código", "Producto", "Cantidad", "Precio unitario", "Subtotal"});
    private final JTable tabla = new JTable(modelo);
    private final Map<String, Integer> carrito = new LinkedHashMap<>();
    private final String usuarioSesion;
    private final JButton agregar = new JButton("Agregar al carrito");
    private final JButton quitar = new JButton("Quitar línea");
    private final JButton vaciar = new JButton("Vaciar carrito");
    private final JButton confirmar = new JButton("Registrar venta");

    public VentaPanel(ClienteRepository clientes, ProductoRepository productos,
            ServicioVenta servicioVenta, Usuario usuario) {
        super(new BorderLayout(10, 10));
        this.clientes = clientes;
        this.productos = productos;
        this.servicioVenta = servicioVenta;
        this.usuarioSesion = usuario.getNombreUsuario();
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel selector = new JPanel(new GridLayout(0, 2, 8, 8));
        selector.setBorder(BorderFactory.createTitledBorder("Nueva venta"));
        selector.add(new JLabel("Cliente"));
        selector.add(cliente);
        selector.add(new JLabel("Producto"));
        selector.add(producto);
        selector.add(new JLabel("Cantidad"));
        selector.add(cantidad);
        selector.add(new JLabel("Dirección de envío"));
        selector.add(direccionEnvio);
        selector.add(new JLabel("Costo de envío"));
        selector.add(costoEnvio);
        agregar.addActionListener(event -> agregarAlCarrito());
        quitar.addActionListener(event -> quitarLinea());
        vaciar.addActionListener(event -> vaciarCarrito());
        JButton actualizarCatalogo = new JButton("Actualizar catálogo");
        actualizarCatalogo.addActionListener(event -> refrescarCatalogos());
        selector.add(agregar);
        selector.add(quitar);
        selector.add(vaciar);
        selector.add(actualizarCatalogo);

        JPanel pie = new JPanel(new BorderLayout());
        pie.add(total, BorderLayout.WEST);
        confirmar.addActionListener(event -> registrarVenta());
        pie.add(confirmar, BorderLayout.EAST);
        add(selector, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);

        DefaultListCellRenderer renderizador = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Cliente item) {
                    setText(item.getNombre() + " (" + item.getDocumento() + ")");
                } else if (value instanceof Producto item) {
                    setText(item.getNombre() + " | stock " + item.getStock() + " | " + item.getPrecio());
                }
                return this;
            }
        };
        cliente.setRenderer(renderizador);
        producto.setRenderer(renderizador);
        cliente.addActionListener(event -> {
            if (cliente.getSelectedItem() instanceof Cliente elegido) {
                direccionEnvio.setText(elegido.getDireccion());
            }
        });
        boolean permitido = usuario.tienePermiso(Permiso.REGISTRAR_VENTAS);
        agregar.setEnabled(permitido);
        quitar.setEnabled(permitido);
        vaciar.setEnabled(permitido);
        confirmar.setEnabled(permitido);
        try {
            carrito.putAll(carritoRepository.cargar(usuarioSesion));
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
        refrescarCatalogos();
        actualizarTabla();
    }

    private void refrescarCatalogos() {
        try {
            cliente.removeAllItems();
            for (Cliente item : clientes.listar()) {
                cliente.addItem(item);
            }
            producto.removeAllItems();
            for (Producto item : productos.listar()) {
                producto.addItem(item);
            }
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void agregarAlCarrito() {
        Producto seleccionado = (Producto) producto.getSelectedItem();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Registra o selecciona un producto disponible.");
            return;
        }
        try {
            int unidades = Integer.parseInt(cantidad.getText().trim());
            if (unidades <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
            }
            int acumulado = carrito.getOrDefault(seleccionado.getCodigo(), 0) + unidades;
            if (acumulado > seleccionado.getStock()) {
                throw new IllegalArgumentException("No hay stock suficiente. Disponible: "
                        + seleccionado.getStock());
            }
            carrito.put(seleccionado.getCodigo(), acumulado);
            guardarCarrito();
            actualizarTabla();
            cantidad.setText("1");
        } catch (NumberFormatException exception) {
            mostrarError(new IllegalArgumentException("Ingresa una cantidad entera válida."));
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void quitarLinea() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una línea del carrito.");
            return;
        }
        carrito.remove(modelo.getValueAt(fila, 0).toString());
        guardarCarrito();
        actualizarTabla();
    }

    private void vaciarCarrito() {
        carrito.clear();
        guardarCarrito();
        actualizarTabla();
    }

    private void actualizarTabla() {
        modelo.setRowCount(0);
        BigDecimal suma = BigDecimal.ZERO;
        try {
            for (Map.Entry<String, Integer> linea : carrito.entrySet()) {
                Producto item = productos.buscarPorId(linea.getKey()).orElse(null);
                if (item == null) {
                    modelo.addRow(new Object[]{linea.getKey(), "Producto no disponible",
                            linea.getValue(), "-", "No disponible"});
                    continue;
                }
                BigDecimal subtotal = item.getPrecio().multiply(BigDecimal.valueOf(linea.getValue()));
                suma = suma.add(subtotal);
                modelo.addRow(new Object[]{item.getCodigo(), item.getNombre(), linea.getValue(),
                        item.getPrecio(), subtotal});
            }
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
        try {
            BigDecimal envio = new BigDecimal(costoEnvio.getText().trim()).setScale(2, RoundingMode.HALF_UP);
            if (envio.signum() < 0) {
                throw new IllegalArgumentException("El costo de envío no puede ser negativo.");
            }
            suma = suma.add(envio);
            total.setText("Total (incluye envío): " + suma.toPlainString());
        } catch (NumberFormatException exception) {
            total.setText("Costo de envío inválido");
        } catch (RuntimeException exception) {
            total.setText(exception.getMessage());
        }
    }

    private void registrarVenta() {
        Cliente seleccionado = (Cliente) cliente.getSelectedItem();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Registra o selecciona un cliente.");
            return;
        }
        try {
            BigDecimal costo = new BigDecimal(costoEnvio.getText().trim()).setScale(2, RoundingMode.HALF_UP);
            if (costo.signum() < 0) {
                throw new IllegalArgumentException("El costo de envío no puede ser negativo.");
            }
            if (direccionEnvio.getText().isBlank()) {
                throw new IllegalArgumentException("Ingresa la dirección de envío.");
            }
            Venta venta = servicioVenta.registrar(seleccionado.getDocumento(), carrito,
                    direccionEnvio.getText(), costo);
            StringBuilder comprobante = new StringBuilder("Venta: ")
                    .append(venta.getNumeroVenta()).append("\nCliente: ")
                    .append(venta.getCliente().getNombre()).append("\n\n");
            for (DetalleVenta detalle : venta.getDetalles()) {
                comprobante.append(detalle.getProducto().getNombre()).append(" x ")
                        .append(detalle.getCantidad()).append(" = ")
                        .append(detalle.getSubtotal()).append('\n');
            }
            comprobante.append("Envío: ").append(venta.getCostoEnvio()).append('\n')
                    .append("Dirección: ").append(venta.getDireccionEnvio()).append('\n');
            comprobante.append("\nTotal: ").append(venta.getTotalPagar());
            JOptionPane.showMessageDialog(this, comprobante.toString(),
                    "Comprobante de venta", JOptionPane.INFORMATION_MESSAGE);
            carrito.clear();
            guardarCarrito();
            actualizarTabla();
            refrescarCatalogos();
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void guardarCarrito() {
        try {
            carritoRepository.guardar(usuarioSesion, carrito);
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void mostrarError(RuntimeException exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(),
                "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
    }
}
