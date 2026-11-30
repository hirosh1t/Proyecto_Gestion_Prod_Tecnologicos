package app.ui.pages.catalogo;

import app.models.Pagina;
import app.models.Producto;
import app.repositories.ProductoRepository;
import app.ui.components.Atajos;
import app.ui.components.Consulta;
import app.ui.components.Imagenes;
import app.ui.components.Notificaciones;
import app.ui.components.Paginador;
import app.ui.components.Paneles;
import app.ui.components.Refrescable;
import app.ui.components.Tarea;
import app.ui.components.Textos;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class CatalogoVista extends JPanel implements Refrescable {

    private static final int TAMANO_PAGINA = 12;

    private record Vista(List<String> categorias, Pagina<Producto> pagina) {
    }

    private final ProductoRepository productos;
    private final Consumer<Producto> alAgregar;
    private final Predicate<Producto> puedeAgregar;
    private final Consumer<Producto> alVer;
    private final Consulta consulta = new Consulta();
    private final FiltrosCatalogo filtros = new FiltrosCatalogo(this::reiniciar);
    private final RejillaTarjetas rejilla = new RejillaTarjetas();
    private final JScrollPane desplazamiento = new JScrollPane(rejilla);
    private final JLabel estado = Textos.secundario("Cargando…");
    private final Paginador paginador = new Paginador(this::cambiarPagina);
    private final List<TarjetaProducto> tarjetas = new ArrayList<>();
    private int paginaActual = 1;

    public CatalogoVista(ProductoRepository productos, Consumer<Producto> alVer,
            Consumer<Producto> alAgregar, Predicate<Producto> puedeAgregar) {
        super(new BorderLayout(0, 10));
        this.productos = productos;
        this.alVer = alVer;
        this.alAgregar = alAgregar;
        this.puedeAgregar = puedeAgregar;
        setOpaque(false);

        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        desplazamiento.getViewport().setOpaque(false);
        desplazamiento.setOpaque(false);
        add(Paneles.columna(8, filtros.busqueda(), Paneles.extremos(filtros.selectores(), null), estado),
                BorderLayout.NORTH);
        add(desplazamiento, BorderLayout.CENTER);
        add(paginador, BorderLayout.SOUTH);

        Atajos.buscar(this, filtros.busqueda());
        Atajos.escape(this, () -> filtros.busqueda().setText(""));
        refrescar();
    }

    @Override
    public void refrescar() {
        String texto = filtros.busqueda().texto();
        String categoria = filtros.categoria();
        String orden = filtros.orden();
        int numero = paginaActual;
        consulta.solicitar(() -> new Vista(productos.listarCategorias(),
                productos.listarPagina(texto, categoria, orden, numero, TAMANO_PAGINA)), this::mostrar,
                error -> {
                    avisar("No se pudieron cargar los productos.");
                    Notificaciones.error(this, error.getMessage());
                });
    }

    public void actualizarBotones() {
        tarjetas.forEach(TarjetaProducto::actualizar);
    }

    private void mostrar(Vista vista) {
        filtros.mostrarCategorias(vista.categorias());
        paginaActual = vista.pagina().paginaActual();
        paginador.mostrar(vista.pagina(), "productos");
        tarjetas.clear();
        rejilla.removeAll();
        for (Producto producto : vista.pagina().elementos()) {
            TarjetaProducto tarjeta = new TarjetaProducto(producto, alVer, alAgregar, puedeAgregar);
            tarjetas.add(tarjeta);
            rejilla.add(tarjeta);
            cargarImagen(tarjeta);
        }
        avisar(tarjetas.isEmpty() ? "No hay productos que coincidan." : null);
        rejilla.revalidate();
        rejilla.repaint();
        desplazamiento.getVerticalScrollBar().setValue(0);
    }

    private void avisar(String mensaje) {
        estado.setText(mensaje);
        estado.setVisible(mensaje != null);
    }

    private void cargarImagen(TarjetaProducto tarjeta) {
        Tarea.ejecutar(() -> Imagenes.ajustar(productos.obtenerImagen(tarjeta.producto().getCodigo()),
                TarjetaProducto.ANCHO_IMAGEN, TarjetaProducto.ALTO_IMAGEN),
                imagen -> imagen.ifPresent(tarjeta::mostrarImagen), error -> { });
    }

    private void cambiarPagina(int delta) {
        paginaActual = Math.max(1, paginaActual + delta);
        refrescar();
    }

    private void reiniciar() {
        paginaActual = 1;
        refrescar();
    }
}
