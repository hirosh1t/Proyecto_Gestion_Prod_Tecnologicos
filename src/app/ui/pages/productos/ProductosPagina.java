package app.ui.pages.productos;

import app.models.Pagina;
import app.models.Producto;
import app.repositories.ProductoRepository;
import app.ui.components.Atajos;
import app.ui.components.Botones;
import app.ui.components.CampoBusqueda;
import app.ui.components.CampoFormulario;
import app.ui.components.Columna;
import app.ui.components.Consulta;
import app.ui.components.DialogoFormulario;
import app.ui.components.Dialogos;
import app.ui.components.Disponibilidad;
import app.ui.components.Icono;
import app.ui.components.Notificaciones;
import app.ui.components.Paginador;
import app.ui.components.Paneles;
import app.ui.components.Refrescable;
import app.ui.components.TablaDatos;
import app.ui.components.Tarea;
import app.ui.components.Tarjeta;
import app.ui.components.Validaciones;
import app.ui.pages.catalogo.FichaProducto;
import app.ui.pages.catalogo.FiltrosCatalogo;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.io.File;
import java.util.List;
import java.util.Optional;

public final class ProductosPagina extends JPanel implements Refrescable {

    private static final int TAMANO_PAGINA = 12;

    private record Vista(List<String> categorias, Pagina<Producto> pagina) {
    }

    private record Edicion(List<String> categorias, Optional<Producto> producto) {
    }

    private final ProductoRepository productos;
    private final boolean editable;
    private final Consulta consulta = new Consulta();
    private final FiltrosCatalogo filtros = new FiltrosCatalogo(this::reiniciar);
    private final TablaDatos<Producto> tabla = new TablaDatos<>("No hay productos que coincidan.",
            Columna.texto("Código", 80, Producto::getCodigo),
            Columna.texto("Producto", 220, Producto::getNombre),
            Columna.texto("Categoría", 110, Producto::getCategoria),
            Columna.importe("Precio", 70, Producto::getPrecio),
            Columna.entero("Stock", 55, producto -> (long) producto.getStock()),
            Columna.entero("Mínimo", 60, producto -> (long) producto.getStockMinimo()),
            Columna.etiqueta("Disponibilidad", 110, Disponibilidad::de));
    private final Paginador paginador = new Paginador(this::cambiarPagina);
    private final JButton ficha = Botones.secundario("Ver ficha", Icono.FICHA);
    private final JButton editar = Botones.secundario("Editar", Icono.EDITAR);
    private final JButton imagen = Botones.secundario("Imagen", Icono.IMAGEN);
    private final JButton inactivar = Botones.peligro("Inactivar", Icono.ELIMINAR);
    private int paginaActual = 1;

    public ProductosPagina(ProductoRepository productos, boolean editable) {
        super(new BorderLayout(0, 10));
        this.productos = productos;
        this.editable = editable;

        JButton nuevo = Botones.primario("Nuevo producto", Icono.NUEVO);
        nuevo.setToolTipText("Nuevo producto (Ctrl+N)");
        JButton categoria = Botones.secundario("Nueva categoría", Icono.CATEGORIA);
        nuevo.addActionListener(event -> crear());
        categoria.addActionListener(event -> crearCategoria());
        JPanel acciones = editable ? Paneles.acciones(categoria, nuevo) : Paneles.fila();

        add(Paneles.columna(8, Paneles.expandido(filtros.busqueda(), acciones),
                Paneles.extremos(filtros.selectores(), null)), BorderLayout.NORTH);
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.add(tabla);
        add(tarjeta, BorderLayout.CENTER);

        ficha.addActionListener(event -> tabla.seleccionado().ifPresent(this::verFicha));
        editar.addActionListener(event -> tabla.seleccionado().ifPresent(this::editar));
        imagen.addActionListener(event -> tabla.seleccionado().ifPresent(this::cargarImagen));
        inactivar.addActionListener(event -> tabla.seleccionado().ifPresent(this::inactivar));
        JPanel seleccion = editable ? Paneles.fila(ficha, editar, imagen, inactivar) : Paneles.fila(ficha);
        add(Paneles.columna(8, Paneles.extremos(seleccion, null), paginador), BorderLayout.SOUTH);

        tabla.alSeleccionar(this::actualizarAcciones);
        tabla.alActivar(editable ? this::editar : this::verFicha);
        Atajos.buscar(this, filtros.busqueda());
        Atajos.escape(this, () -> {
            filtros.busqueda().setText("");
            tabla.limpiarSeleccion();
        });
        if (editable) {
            Atajos.nuevo(this, this::crear);
        }
        refrescar();
    }

    @Override
    public void refrescar() {
        String texto = filtros.busqueda().texto();
        String categoria = filtros.categoria();
        String orden = filtros.orden();
        int numero = paginaActual;
        consulta.solicitar(() -> new Vista(productos.listarCategorias(),
                productos.listarPagina(texto, categoria, orden, numero, TAMANO_PAGINA)), vista -> {
                    filtros.mostrarCategorias(vista.categorias());
                    paginaActual = vista.pagina().paginaActual();
                    tabla.mostrar(vista.pagina().elementos());
                    paginador.mostrar(vista.pagina(), "productos");
                }, error -> {
                    tabla.fallar();
                    Notificaciones.error(this, error.getMessage());
                });
    }

    private void actualizarAcciones() {
        boolean hay = tabla.seleccionado().isPresent();
        ficha.setEnabled(hay);
        editar.setEnabled(hay && editable);
        imagen.setEnabled(hay && editable);
        inactivar.setEnabled(hay && editable);
    }

    private void crear() {
        Tarea.ejecutar(productos::listarCategorias, categorias -> abrirFormulario(categorias, null),
                error -> Notificaciones.error(this, error.getMessage()));
    }

    private void editar(Producto elegido) {
        Tarea.ejecutar(() -> new Edicion(productos.listarCategorias(),
                productos.buscarPorId(elegido.getCodigo())), edicion -> edicion.producto().ifPresentOrElse(
                        actual -> abrirFormulario(edicion.categorias(), actual),
                        () -> {
                            Notificaciones.error(this, "El producto seleccionado ya no está disponible.");
                            refrescar();
                        }),
                error -> Notificaciones.error(this, error.getMessage()));
    }

    private void abrirFormulario(List<String> categorias, Producto existente) {
        ProductoDialogo.abrir(this, productos, categorias, existente, () -> completar("Producto guardado."));
    }

    private void verFicha(Producto producto) {
        FichaProducto.abrir(this, productos, producto.getCodigo(), null);
    }

    private void crearCategoria() {
        CampoFormulario nombre = CampoFormulario.texto("Nombre de la categoría", "Ej. Sensores");
        DialogoFormulario.abrir(this, "Nueva categoría", "Crear categoría", nombre, () -> {
            if (!Validaciones.obligatorio(nombre)) {
                return null;
            }
            String valor = nombre.valor();
            return () -> productos.crearCategoria(valor);
        }, () -> completar("Categoría creada."));
    }

    private void cargarImagen(Producto producto) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Imagen de " + producto.getNombre());
        selector.setFileFilter(new FileNameExtensionFilter("Imágenes JPG o PNG", "jpg", "jpeg", "png"));
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        Tarea.realizar(() -> {
            ArchivoImagen leida = ArchivoImagen.leer(archivo);
            productos.guardarImagen(producto.getCodigo(), leida.contenido(), leida.tipo());
        }, () -> completar("Imagen guardada."),
                error -> Notificaciones.error(this, error.getMessage()));
    }

    private void inactivar(Producto producto) {
        if (!Dialogos.confirmar(this, "Inactivar producto",
                "¿Inactivar «" + producto.getNombre() + "»? Dejará de aparecer en el catálogo.", "Inactivar")) {
            return;
        }
        Tarea.realizar(() -> productos.eliminar(producto.getCodigo()),
                () -> completar("Producto inactivado."),
                error -> Notificaciones.error(this, error.getMessage()));
    }

    private void completar(String mensaje) {
        Notificaciones.exito(this, mensaje);
        refrescar();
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
