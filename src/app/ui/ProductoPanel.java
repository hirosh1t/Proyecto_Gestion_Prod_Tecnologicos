package app.ui;

import app.models.Producto;
import app.repositories.ProductoRepository;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.imageio.ImageIO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class ProductoPanel extends JPanel {

    private final ProductoRepository productos;
    private final boolean editable;
    private final JTextField codigo = new JTextField();
    private final JTextField nombre = new JTextField();
    private final JTextField categoria = new JTextField("General");
    private final JTextField precio = new JTextField();
    private final JTextField stock = new JTextField();
    private final JTextField stockMinimo = new JTextField("5");
    private final JTextField especificacion = new JTextField();
    private final JTextField busqueda = new JTextField();
    private final JComboBox<String> categoriaFiltro = new JComboBox<>();
    private final JComboBox<String> orden = new JComboBox<>(new String[]{
            "Nombre", "Precio: menor a mayor", "Precio: mayor a menor", "Mayor stock"});
    private final JLabel estadoPagina = new JLabel();
    private int paginaActual = 1;
    private final TablaNoEditable modelo = new TablaNoEditable(
            new Object[]{"Código", "Producto", "Categoría", "Precio", "Stock", "Mínimo", "Disponibilidad"});
    private final JTable tabla = new JTable(modelo);
    private String codigoSeleccionado;

    public ProductoPanel(ProductoRepository productos, boolean editable) {
        super(new BorderLayout(10, 10));
        this.productos = productos;
        this.editable = editable;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel encabezado = new JPanel(new GridLayout(0, 4, 8, 5));
        encabezado.add(new JLabel("Buscar"));
        encabezado.add(busqueda);
        encabezado.add(new JLabel("Categoría"));
        encabezado.add(categoriaFiltro);
        encabezado.add(new JLabel("Ordenar"));
        encabezado.add(orden);
        JButton anterior = new JButton("Anterior");
        JButton siguiente = new JButton("Siguiente");
        anterior.addActionListener(event -> cambiarPagina(-1));
        siguiente.addActionListener(event -> cambiarPagina(1));
        encabezado.add(anterior);
        encabezado.add(estadoPagina);
        encabezado.add(siguiente);
        add(encabezado, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(crearFormulario(), BorderLayout.EAST);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                    boolean focus, int row, int column) {
                super.getTableCellRendererComponent(table, value, selected, focus, row, column);
                int modelRow = table.convertRowIndexToModel(row);
                boolean agotado = "Agotado".equals(modelo.getValueAt(modelRow, 6));
                boolean bajo = "Stock bajo".equals(modelo.getValueAt(modelRow, 6));
                setForeground(selected ? table.getSelectionForeground()
                        : agotado || bajo ? new Color(180, 35, 35) : table.getForeground());
                return this;
            }
        });
        tabla.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                cargarSeleccion();
            }
        });
        busqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { reiniciarYRefrescar(); }
            @Override public void removeUpdate(DocumentEvent event) { reiniciarYRefrescar(); }
            @Override public void changedUpdate(DocumentEvent event) { reiniciarYRefrescar(); }
        });
        categoriaFiltro.addActionListener(event -> reiniciarYRefrescar());
        orden.addActionListener(event -> reiniciarYRefrescar());
        cargarCategorias();
        refrescar();
    }

    private JPanel crearFormulario() {
        JPanel formulario = new JPanel(new GridLayout(0, 2, 5, 5));
        formulario.setBorder(BorderFactory.createTitledBorder("Ficha del producto"));
        agregarCampo(formulario, "Código", codigo);
        agregarCampo(formulario, "Nombre", nombre);
        agregarCampo(formulario, "Categoría", categoria);
        agregarCampo(formulario, "Precio", precio);
        agregarCampo(formulario, "Stock", stock);
        agregarCampo(formulario, "Stock mínimo", stockMinimo);
        agregarCampo(formulario, "Especificación", especificacion);

        JButton guardar = new JButton("Guardar");
        JButton inactivar = new JButton("Inactivar");
        JButton imagen = new JButton("Cargar imagen");
        JButton ficha = new JButton("Ver ficha técnica");
        JButton nuevaCategoria = new JButton("Crear categoría");
        JButton limpiar = new JButton("Limpiar");
        guardar.setEnabled(editable);
        inactivar.setEnabled(editable);
        imagen.setEnabled(editable);
        nuevaCategoria.setEnabled(editable);
        guardar.addActionListener(event -> guardar());
        inactivar.addActionListener(event -> inactivar());
        imagen.addActionListener(event -> cargarImagen());
        ficha.addActionListener(event -> verFicha());
        nuevaCategoria.addActionListener(event -> crearCategoria());
        limpiar.addActionListener(event -> limpiar());
        formulario.add(guardar);
        formulario.add(inactivar);
        formulario.add(imagen);
        formulario.add(ficha);
        formulario.add(nuevaCategoria);
        formulario.add(limpiar);
        if (!editable) {
            codigo.setEditable(false);
            nombre.setEditable(false);
            categoria.setEditable(false);
            precio.setEditable(false);
            stock.setEditable(false);
            stockMinimo.setEditable(false);
            especificacion.setEditable(false);
        }
        return formulario;
    }

    private static void agregarCampo(JPanel panel, String etiqueta, JTextField campo) {
        panel.add(new JLabel(etiqueta));
        panel.add(campo);
    }

    private void refrescar() {
        try {
            modelo.setRowCount(0);
            String categoriaSeleccionada = (String) categoriaFiltro.getSelectedItem();
            String claveOrden = switch (orden.getSelectedIndex()) {
                case 1 -> "PRECIO_ASC";
                case 2 -> "PRECIO_DESC";
                case 3 -> "STOCK_DESC";
                default -> "NOMBRE";
            };
            var pagina = productos.listarPagina(busqueda.getText(),
                    categoriaSeleccionada == null || "Todas".equals(categoriaSeleccionada) ? "" : categoriaSeleccionada,
                    claveOrden, paginaActual, 12);
            paginaActual = pagina.paginaActual();
            estadoPagina.setText("Página " + paginaActual + " / " + pagina.totalPaginas()
                    + " (" + pagina.totalElementos() + " productos)");
            for (Producto producto : pagina.elementos()) {
                modelo.addRow(new Object[]{producto.getCodigo(), producto.getNombre(),
                        producto.getCategoria(), producto.getPrecio(), producto.getStock(),
                        producto.getStockMinimo(), disponibilidad(producto)});
            }
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void cargarSeleccion() {
        int fila = tabla.convertRowIndexToModel(tabla.getSelectedRow());
        codigoSeleccionado = modelo.getValueAt(fila, 0).toString();
        try {
            Producto producto = productos.buscarPorId(codigoSeleccionado)
                    .orElseThrow(() -> new IllegalArgumentException("El producto seleccionado ya no está disponible."));
            codigo.setText(producto.getCodigo());
            codigo.setEditable(false);
            nombre.setText(producto.getNombre());
            categoria.setText(producto.getCategoria());
            precio.setText(producto.getPrecio().toPlainString());
            stock.setText(Integer.toString(producto.getStock()));
            stockMinimo.setText(Integer.toString(producto.getStockMinimo()));
            especificacion.setText(producto.getEspecificacion());
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void guardar() {
        try {
            Producto producto = new Producto(codigo.getText(), nombre.getText(), especificacion.getText(),
                    categoria.getText(), new BigDecimal(precio.getText().trim()),
                    Integer.parseInt(stock.getText().trim()),
                    Integer.parseInt(stockMinimo.getText().trim()));
            if (codigoSeleccionado == null) {
                productos.crear(producto);
            } else {
                productos.actualizar(producto);
            }
            cargarCategorias();
            limpiar();
            refrescar();
            JOptionPane.showMessageDialog(this, "Producto guardado.");
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void inactivar() {
        if (codigoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto de la lista.");
            return;
        }
        int confirmar = JOptionPane.showConfirmDialog(this, "¿Inactivar el producto seleccionado?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmar == JOptionPane.YES_OPTION) {
            try {
                productos.eliminar(codigoSeleccionado);
                limpiar();
                refrescar();
            } catch (RuntimeException exception) {
                mostrarError(exception);
            }
        }
    }

    private void limpiar() {
        codigoSeleccionado = null;
        tabla.clearSelection();
        codigo.setText("");
        codigo.setEditable(editable);
        nombre.setText("");
        categoria.setText("General");
        precio.setText("");
        stock.setText("");
        stockMinimo.setText("5");
        especificacion.setText("");
    }

    private void cargarCategorias() {
        try {
            List<String> opciones = new ArrayList<>();
            opciones.add("Todas");
            opciones.addAll(productos.listarCategorias());
            String seleccionada = (String) categoriaFiltro.getSelectedItem();
            categoriaFiltro.setModel(new DefaultComboBoxModel<>(opciones.toArray(String[]::new)));
            if (seleccionada != null) {
                categoriaFiltro.setSelectedItem(opciones.contains(seleccionada) ? seleccionada : "Todas");
            }
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void crearCategoria() {
        String nombreCategoria = JOptionPane.showInputDialog(this, "Nombre de la nueva categoría:");
        if (nombreCategoria == null) {
            return;
        }
        try {
            productos.crearCategoria(nombreCategoria);
            categoria.setText(nombreCategoria.trim());
            cargarCategorias();
            categoriaFiltro.setSelectedItem(nombreCategoria.trim());
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void cargarImagen() {
        if (codigoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Guarda y selecciona primero un producto.");
            return;
        }
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Imágenes JPG o PNG", "jpg", "jpeg", "png"));
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        try {
            if (Files.size(archivo.toPath()) > 5_000_000) {
                throw new IllegalArgumentException("La imagen debe pesar 5 MB o menos.");
            }
            BufferedImage imagen = ImageIO.read(archivo);
            if (imagen == null) {
                throw new IllegalArgumentException("El archivo seleccionado no es una imagen JPG o PNG válida.");
            }
            if ((long) imagen.getWidth() * imagen.getHeight() > 20_000_000L) {
                throw new IllegalArgumentException("La imagen excede el límite de 20 megapíxeles.");
            }
            byte[] contenido = Files.readAllBytes(archivo.toPath());
            String mime = contenido.length >= 8 && (contenido[0] & 0xff) == 0x89
                    && contenido[1] == 0x50 && contenido[2] == 0x4e && contenido[3] == 0x47
                    ? "image/png"
                    : contenido.length >= 3 && (contenido[0] & 0xff) == 0xff
                            && (contenido[1] & 0xff) == 0xd8 && (contenido[2] & 0xff) == 0xff
                                    ? "image/jpeg" : null;
            productos.guardarImagen(codigoSeleccionado, contenido, mime);
            JOptionPane.showMessageDialog(this, "Imagen guardada en PostgreSQL.");
        } catch (Exception exception) {
            mostrarError(exception instanceof RuntimeException runtime ? runtime
                    : new IllegalArgumentException("No se pudo leer la imagen: " + exception.getMessage(), exception));
        }
    }

    private void verFicha() {
        if (codigoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto de la lista.");
            return;
        }
        try {
            Producto item = productos.buscarPorId(codigoSeleccionado)
                    .orElseThrow(() -> new IllegalArgumentException("El producto ya no está disponible."));
            JPanel ficha = new JPanel(new BorderLayout(8, 8));
            ficha.add(new JLabel("<html><b>" + escapar(item.getNombre()) + "</b><br>"
                    + "Código: " + escapar(item.getCodigo()) + "<br>"
                    + "Categoría: " + escapar(item.getCategoria()) + "<br>"
                    + "Precio: " + item.getPrecio() + "<br>"
                    + "Disponibilidad: " + disponibilidad(item) + "<br><br>"
                    + escapar(item.getEspecificacion()).replace("\n", "<br>") + "</html>"),
                    BorderLayout.CENTER);
            byte[] datosImagen = productos.obtenerImagen(item.getCodigo());
            if (datosImagen != null) {
                BufferedImage imagen = ImageIO.read(new ByteArrayInputStream(datosImagen));
                if (imagen != null) {
                    ficha.add(new JLabel(new ImageIcon(imagen.getScaledInstance(180, 180,
                            java.awt.Image.SCALE_SMOOTH))), BorderLayout.WEST);
                }
            }
            JOptionPane.showMessageDialog(this, ficha, "Ficha técnica", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception exception) {
            mostrarError(exception instanceof RuntimeException runtime ? runtime
                    : new IllegalArgumentException("No se pudo mostrar la ficha: " + exception.getMessage(), exception));
        }
    }

    private void cambiarPagina(int delta) {
        paginaActual = Math.max(1, paginaActual + delta);
        refrescar();
    }

    private void reiniciarYRefrescar() {
        paginaActual = 1;
        refrescar();
    }

    private static String disponibilidad(Producto producto) {
        if (producto.getStock() == 0) {
            return "Agotado";
        }
        return producto.getStock() <= producto.getStockMinimo() ? "Stock bajo" : "Disponible";
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void mostrarError(RuntimeException exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(),
                "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
    }
}
