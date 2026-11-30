package app.ui.pages.tienda;

import app.models.Cliente;
import app.models.Venta;
import app.repositories.ClienteRepository;
import app.repositories.ProductoRepository;
import app.services.ConfiguracionEnvio;
import app.services.ServicioVenta;
import app.ui.components.Botones;
import app.ui.components.CampoFormulario;
import app.ui.components.Consulta;
import app.ui.components.Dialogos;
import app.ui.components.Formatos;
import app.ui.components.Icono;
import app.ui.components.Notificaciones;
import app.ui.components.Paneles;
import app.ui.components.Tarea;
import app.ui.components.Tarjeta;
import app.ui.components.Textos;
import app.ui.components.Validaciones;
import app.ui.pages.compra.Carrito;
import app.ui.pages.compra.ComprobanteDialogo;
import app.ui.pages.compra.LineaCarrito;
import app.ui.pages.compra.Totales;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class CarritoLateral extends Tarjeta {

    private static final int ANCHO = 300;
    private static final int ANCHO_NOMBRE = 170;
    private static final int ANCHO_CANTIDAD = 80;

    private final Carrito carrito;
    private final String documento;
    private final ClienteRepository clientes;
    private final ProductoRepository productos;
    private final ServicioVenta servicioVenta;
    private final Runnable alCambiar;
    private final Runnable alComprar;
    private final Consulta consulta = new Consulta();
    private final ListaLineas lista = new ListaLineas();
    private final CampoFormulario direccion = CampoFormulario.texto("Dirección de envío", "Dirección de entrega");
    private final Totales totales = new Totales();
    private final JButton confirmar = Botones.primario("Confirmar compra", Icono.GUARDAR);
    private final JButton vaciar = Botones.enlacePeligro("Vaciar carrito", this::vaciarCarrito);
    private final List<LineaCarrito> lineas = new ArrayList<>();
    private BigDecimal costoEnvio;
    private boolean procesando;

    CarritoLateral(Carrito carrito, String documento, ClienteRepository clientes, ProductoRepository productos,
            ServicioVenta servicioVenta, Runnable alCambiar, Runnable alComprar) {
        super(new BorderLayout(0, 10));
        this.carrito = carrito;
        this.documento = documento;
        this.clientes = clientes;
        this.productos = productos;
        this.servicioVenta = servicioVenta;
        this.alCambiar = alCambiar;
        this.alComprar = alComprar;
        setPreferredSize(new Dimension(ANCHO, 0));

        JScrollPane desplazamiento = new JScrollPane(lista);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        desplazamiento.getViewport().setOpaque(false);
        desplazamiento.setOpaque(false);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(16);

        direccion.conAccion(Botones.enlace("Usar la del perfil", this::cargarDireccion));
        confirmar.addActionListener(event -> confirmarCompra());
        JPanel pie = Paneles.columna(4, direccion, totales, confirmar);

        add(Paneles.extremos(Textos.subtitulo("Tu carrito"), vaciar), BorderLayout.NORTH);
        add(desplazamiento, BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);

        try {
            costoEnvio = ConfiguracionEnvio.costoEnvio();
        } catch (IllegalStateException error) {
            direccion.exigir(false, error.getMessage());
        }
        cargarDireccion();
        refrescar();
    }

    void refrescar() {
        Map<String, Integer> contenido = carrito.copia();
        consulta.solicitar(() -> Carrito.detallar(contenido, productos), this::mostrar,
                error -> Notificaciones.error(this, error.getMessage()));
    }

    private void mostrar(List<LineaCarrito> nuevas) {
        lineas.clear();
        lineas.addAll(nuevas);
        lista.vaciar();
        if (lineas.isEmpty()) {
            lista.agregar(Textos.secundario("Agrega productos del catálogo."));
        }
        for (int i = 0; i < lineas.size(); i++) {
            lista.agregar(crearLinea(i));
        }
        lista.revalidate();
        lista.repaint();
        actualizarTotales();
    }

    private JPanel crearLinea(int indice) {
        LineaCarrito linea = lineas.get(indice);
        JButton quitar = Botones.soloIcono(Icono.ELIMINAR, "Quitar " + linea.nombre());
        quitar.addActionListener(event -> quitar(linea.codigo()));
        JLabel nombre = new JLabel(Textos.ajustado(linea.nombre(), ANCHO_NOMBRE));
        JPanel encabezado = Paneles.expandido(nombre, quitar);
        JPanel bloque;
        if (linea.disponible()) {
            JLabel subtotal = Textos.destacado(Formatos.importe(linea.subtotal()));
            int maximo = Math.max(linea.producto().getStock(), linea.cantidad());
            JSpinner cantidad = new JSpinner(new SpinnerNumberModel(linea.cantidad(), 1, maximo, 1));
            cantidad.getAccessibleContext().setAccessibleName("Cantidad de " + linea.nombre());
            cantidad.setPreferredSize(new Dimension(ANCHO_CANTIDAD, cantidad.getPreferredSize().height));
            cantidad.addChangeListener(event -> cambiar(indice, cantidad, subtotal));
            JLabel precio = Textos.secundario("× " + Formatos.importe(linea.producto().getPrecio()));
            bloque = Paneles.columna(4, encabezado,
                    Paneles.extremos(Paneles.fila(cantidad, precio), subtotal));
        } else {
            bloque = Paneles.columna(4, encabezado);
        }
        bloque.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 4));
        return bloque;
    }

    private void cambiar(int indice, JSpinner cantidad, JLabel subtotal) {
        LineaCarrito linea = lineas.get(indice);
        int unidades = (Integer) cantidad.getValue();
        if (unidades == linea.cantidad()) {
            return;
        }
        try {
            carrito.cambiar(linea.producto(), unidades);
        } catch (RuntimeException error) {
            Notificaciones.error(this, error.getMessage());
            cantidad.setValue(linea.cantidad());
            return;
        }
        LineaCarrito actualizada = new LineaCarrito(linea.codigo(), linea.producto(), unidades);
        lineas.set(indice, actualizada);
        subtotal.setText(Formatos.importe(actualizada.subtotal()));
        actualizarTotales();
        alCambiar.run();
    }

    private void quitar(String codigo) {
        try {
            carrito.quitar(codigo);
            refrescar();
            alCambiar.run();
        } catch (RuntimeException error) {
            Notificaciones.error(this, error.getMessage());
        }
    }

    private void vaciarCarrito() {
        if (!Dialogos.confirmar(this, "Vaciar carrito", "¿Vaciar el carrito completo?", "Vaciar")) {
            return;
        }
        try {
            carrito.vaciar();
            refrescar();
            alCambiar.run();
        } catch (RuntimeException error) {
            Notificaciones.error(this, error.getMessage());
        }
    }

    private void actualizarTotales() {
        totales.mostrar(Carrito.subtotal(lineas), costoEnvio);
        confirmar.setEnabled(!procesando && !lineas.isEmpty() && costoEnvio != null);
        vaciar.setEnabled(!procesando && !lineas.isEmpty());
    }

    private void cargarDireccion() {
        Tarea.ejecutar(() -> clientes.buscarPorId(documento).map(Cliente::getDireccion).orElse(""),
                direccion::escribir, error -> Notificaciones.error(this, error.getMessage()));
    }

    private void confirmarCompra() {
        if (!Validaciones.obligatorio(direccion)) {
            direccion.enfocar();
            return;
        }
        Map<String, Integer> contenido = carrito.copia();
        String destino = direccion.valor();
        ocupar(true);
        Tarea.ejecutar(() -> servicioVenta.registrar(documento, contenido, destino, costoEnvio),
                this::completar, error -> {
                    ocupar(false);
                    Notificaciones.error(this, error.getMessage());
                    refrescar();
                });
    }

    private void completar(Venta venta) {
        try {
            carrito.vaciar();
        } catch (RuntimeException error) {
            Notificaciones.error(this, error.getMessage());
        }
        ocupar(false);
        refrescar();
        alComprar.run();
        Notificaciones.exito(this, "Compra registrada: " + venta.getNumeroVenta() + ".");
        ComprobanteDialogo.mostrar(this, "Comprobante de compra", venta);
    }

    private void ocupar(boolean activo) {
        procesando = activo;
        confirmar.setText(activo ? "Procesando…" : "Confirmar compra");
        actualizarTotales();
    }
}
