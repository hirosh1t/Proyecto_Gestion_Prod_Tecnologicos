package app.ui.pages.ventas;

import app.models.Cliente;
import app.models.Venta;
import app.repositories.ProductoRepository;
import app.services.ConfiguracionEnvio;
import app.services.ServicioVenta;
import app.ui.components.Botones;
import app.ui.components.CampoFormulario;
import app.ui.components.Columna;
import app.ui.components.Consulta;
import app.ui.components.Dialogos;
import app.ui.components.Icono;
import app.ui.components.Notificaciones;
import app.ui.components.Paneles;
import app.ui.components.TablaDatos;
import app.ui.components.Tarea;
import app.ui.components.Tarjeta;
import app.ui.components.Textos;
import app.ui.components.Validaciones;
import app.ui.pages.compra.Carrito;
import app.ui.pages.compra.ComprobanteDialogo;
import app.ui.pages.compra.LineaCarrito;
import app.ui.pages.compra.Totales;

import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

final class BoletaPanel extends Tarjeta {

    private static final int ANCHO = 360;

    private final Carrito carrito;
    private final ProductoRepository productos;
    private final ServicioVenta servicioVenta;
    private final boolean permitido;
    private final Runnable alVender;
    private final Consulta consulta = new Consulta();
    private final JComboBox<Cliente> cliente = new JComboBox<>();
    private final CampoFormulario direccion = CampoFormulario.texto("Dirección de envío", "Dirección de entrega");
    private final CampoFormulario costo = CampoFormulario.texto("Costo de envío", "0.00");
    private final TablaDatos<LineaCarrito> tabla = new TablaDatos<>("Agrega productos a la boleta.",
            Columna.texto("Producto", 190, LineaCarrito::nombre),
            Columna.entero("Cant.", 50, linea -> (long) linea.cantidad()),
            Columna.importe("Subtotal", 80, LineaCarrito::subtotal));
    private final Totales totales = new Totales();
    private final JButton quitar = Botones.secundario("Quitar línea", Icono.ELIMINAR);
    private final JButton vaciar = Botones.peligro("Vaciar", Icono.CERRAR);
    private final JButton registrar = Botones.primario("Registrar venta", Icono.GUARDAR);
    private List<LineaCarrito> lineas = List.of();
    private boolean actualizando;
    private boolean procesando;

    BoletaPanel(Carrito carrito, ProductoRepository productos, ServicioVenta servicioVenta, boolean permitido,
            Runnable alVender) {
        super(new BorderLayout(0, 8));
        this.carrito = carrito;
        this.productos = productos;
        this.servicioVenta = servicioVenta;
        this.permitido = permitido;
        this.alVender = alVender;
        setPreferredSize(new Dimension(ANCHO, 0));

        cliente.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                    boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
                if (valor instanceof Cliente elegido) {
                    setText(elegido.getNombre() + " (" + elegido.getDocumento() + ")");
                }
                return this;
            }
        });
        cliente.getAccessibleContext().setAccessibleName("Cliente");
        cliente.addActionListener(event -> {
            if (!actualizando && cliente.getSelectedItem() instanceof Cliente elegido) {
                direccion.escribir(elegido.getDireccion());
            }
        });
        costo.alCambiar(this::actualizarTotales);
        costo.setPreferredSize(new Dimension(120, costo.getPreferredSize().height));

        quitar.addActionListener(event -> tabla.seleccionado().ifPresent(this::quitarLinea));
        vaciar.addActionListener(event -> vaciarBoleta());
        registrar.addActionListener(event -> registrarVenta());

        add(Paneles.columna(4, Textos.subtitulo("Boleta"), Textos.destacado("Cliente"), cliente,
                Paneles.expandido(direccion, costo)), BorderLayout.NORTH);
        add(tabla, BorderLayout.CENTER);
        JPanel pie = Paneles.columna(8, Paneles.extremos(Paneles.fila(quitar, vaciar), null), totales, registrar);
        add(pie, BorderLayout.SOUTH);

        try {
            costo.escribir(ConfiguracionEnvio.costoEnvio().toPlainString());
        } catch (IllegalStateException error) {
            costo.exigir(false, error.getMessage());
        }
        tabla.alSeleccionar(this::actualizarAcciones);
        refrescarLineas();
    }

    void mostrarClientes(List<Cliente> clientes) {
        Cliente anterior = (Cliente) cliente.getSelectedItem();
        actualizando = true;
        cliente.setModel(new DefaultComboBoxModel<>(clientes.toArray(Cliente[]::new)));
        boolean conservado = anterior != null && clientes.contains(anterior);
        if (conservado) {
            cliente.setSelectedItem(clientes.get(clientes.indexOf(anterior)));
        }
        actualizando = false;
        if (!conservado && cliente.getSelectedItem() instanceof Cliente elegido) {
            direccion.escribir(elegido.getDireccion());
        }
    }

    void refrescarLineas() {
        Map<String, Integer> contenido = carrito.copia();
        consulta.solicitar(() -> Carrito.detallar(contenido, productos), resultado -> {
            lineas = resultado;
            tabla.mostrar(resultado);
            actualizarTotales();
        }, error -> {
            tabla.fallar();
            Notificaciones.error(this, error.getMessage());
        });
    }

    private void actualizarTotales() {
        totales.mostrar(Carrito.subtotal(lineas), costoIngresado());
        actualizarAcciones();
    }

    private BigDecimal costoIngresado() {
        String valor = costo.valor();
        return valor.matches("\\d{1,9}([.,]\\d{1,2})?") ? Validaciones.decimal(valor) : null;
    }

    private void actualizarAcciones() {
        boolean libre = permitido && !procesando;
        quitar.setEnabled(libre && tabla.seleccionado().isPresent());
        vaciar.setEnabled(libre && !lineas.isEmpty());
        registrar.setEnabled(libre && !lineas.isEmpty());
    }

    private void quitarLinea(LineaCarrito linea) {
        try {
            carrito.quitar(linea.codigo());
            refrescarLineas();
        } catch (RuntimeException error) {
            Notificaciones.error(this, error.getMessage());
        }
    }

    private void vaciarBoleta() {
        if (!Dialogos.confirmar(this, "Vaciar boleta", "¿Quitar todos los productos de la boleta?", "Vaciar")) {
            return;
        }
        try {
            carrito.vaciar();
            refrescarLineas();
        } catch (RuntimeException error) {
            Notificaciones.error(this, error.getMessage());
        }
    }

    private void registrarVenta() {
        if (!(cliente.getSelectedItem() instanceof Cliente elegido)) {
            Notificaciones.error(this, "Registra o selecciona un cliente.");
            return;
        }
        if (!(direccion.exigir(!direccion.valor().isEmpty(), "Ingresa la dirección de envío.")
                & Validaciones.costo(costo))) {
            return;
        }
        Map<String, Integer> contenido = carrito.copia();
        String destino = direccion.valor();
        BigDecimal envio = Validaciones.decimal(costo.valor());
        ocupar(true);
        Tarea.ejecutar(() -> servicioVenta.registrar(elegido.getDocumento(), contenido, destino, envio),
                this::completar, error -> {
                    ocupar(false);
                    Notificaciones.error(this, error.getMessage());
                    alVender.run();
                });
    }

    private void completar(Venta venta) {
        try {
            carrito.vaciar();
        } catch (RuntimeException error) {
            Notificaciones.error(this, error.getMessage());
        }
        ocupar(false);
        refrescarLineas();
        alVender.run();
        Notificaciones.exito(this, "Venta registrada: " + venta.getNumeroVenta() + ".");
        ComprobanteDialogo.mostrar(this, "Comprobante de venta", venta);
    }

    private void ocupar(boolean activo) {
        procesando = activo;
        registrar.setText(activo ? "Registrando…" : "Registrar venta");
        actualizarAcciones();
    }
}
