package app.ui.pages.clientes;

import app.models.Cliente;
import app.models.Pagina;
import app.repositories.ClienteRepository;
import app.repositories.VentaRepository;
import app.ui.components.Atajos;
import app.ui.components.Botones;
import app.ui.components.CampoBusqueda;
import app.ui.components.Columna;
import app.ui.components.Consulta;
import app.ui.components.Dialogos;
import app.ui.components.Icono;
import app.ui.components.Notificaciones;
import app.ui.components.Paginador;
import app.ui.components.Paneles;
import app.ui.components.Refrescable;
import app.ui.components.TablaDatos;
import app.ui.components.Tarea;
import app.ui.components.Tarjeta;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.List;

public final class ClientesPagina extends JPanel implements Refrescable {

    private static final int TAMANO_PAGINA = 12;
    private static final String TODOS = "Todos los documentos";

    private final ClienteRepository clientes;
    private final VentaRepository ventas;
    private final Consulta consulta = new Consulta();
    private final CampoBusqueda busqueda =
            new CampoBusqueda("Buscar por nombre, documento, correo o teléfono", this::reiniciar);
    private final JComboBox<String> tipo =
            new JComboBox<>(new String[]{TODOS, "DNI", "CE", "Pasaporte", "RUC"});
    private final TablaDatos<Cliente> tabla = new TablaDatos<>("No hay clientes que coincidan.",
            Columna.texto("Tipo", 60, Cliente::getTipoDocumento),
            Columna.texto("Documento", 115, Cliente::getDocumento),
            Columna.texto("Nombre", 170, Cliente::getNombre),
            Columna.texto("Correo", 160, cliente -> cliente.getCorreo() == null ? "" : cliente.getCorreo()),
            Columna.texto("Teléfono", 100, Cliente::getTelefono),
            Columna.texto("Dirección", 150, Cliente::getDireccion));
    private final Paginador paginador = new Paginador(this::cambiarPagina);
    private final JButton editar = Botones.secundario("Editar", Icono.EDITAR);
    private final JButton historial = Botones.secundario("Historial de compras", Icono.HISTORIAL);
    private final JButton eliminar = Botones.peligro("Eliminar", Icono.ELIMINAR);
    private List<Cliente> todos = List.of();
    private int paginaActual = 1;

    public ClientesPagina(ClienteRepository clientes, VentaRepository ventas) {
        super(new BorderLayout(0, 10));
        this.clientes = clientes;
        this.ventas = ventas;

        JButton nuevo = Botones.primario("Nuevo cliente", Icono.NUEVO);
        nuevo.setToolTipText("Nuevo cliente (Ctrl+N)");
        JButton resumen = Botones.secundario("Resumen de consumo", Icono.REPORTES);
        nuevo.addActionListener(event -> crear());
        resumen.addActionListener(event -> ConsumoDialogos.resumen(this, clientes));
        tipo.getAccessibleContext().setAccessibleName("Tipo de documento");
        tipo.addActionListener(event -> reiniciar());

        add(Paneles.columna(8, Paneles.expandido(busqueda, Paneles.acciones(resumen, nuevo)),
                Paneles.extremos(Paneles.fila(tipo), null)), BorderLayout.NORTH);
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.add(tabla);
        add(tarjeta, BorderLayout.CENTER);

        editar.addActionListener(event -> tabla.seleccionado().ifPresent(this::editar));
        historial.addActionListener(event -> tabla.seleccionado().ifPresent(this::verHistorial));
        eliminar.addActionListener(event -> tabla.seleccionado().ifPresent(this::eliminar));
        add(Paneles.columna(8, Paneles.extremos(Paneles.fila(editar, historial, eliminar), null), paginador),
                BorderLayout.SOUTH);

        tabla.alSeleccionar(this::actualizarAcciones);
        tabla.alActivar(this::editar);
        Atajos.nuevo(this, this::crear);
        Atajos.buscar(this, busqueda);
        Atajos.escape(this, () -> {
            busqueda.setText("");
            tabla.limpiarSeleccion();
        });
        refrescar();
    }

    @Override
    public void refrescar() {
        consulta.solicitar(clientes::listar, resultado -> {
            todos = resultado;
            filtrar();
        }, error -> {
            tabla.fallar();
            Notificaciones.error(this, error.getMessage());
        });
    }

    private void filtrar() {
        Object elegido = tipo.getSelectedItem();
        List<Cliente> visibles = todos.stream()
                .filter(cliente -> TODOS.equals(elegido) || cliente.getTipoDocumento().equals(elegido))
                .filter(cliente -> busqueda.coincide(cliente.getNombre(), cliente.getDocumento(),
                        cliente.getCorreo(), cliente.getTelefono()))
                .toList();
        Pagina<Cliente> pagina = Paginador.recortar(visibles, paginaActual, TAMANO_PAGINA);
        paginaActual = pagina.paginaActual();
        tabla.mostrar(pagina.elementos());
        paginador.mostrar(pagina, "clientes");
    }

    private void actualizarAcciones() {
        boolean hay = tabla.seleccionado().isPresent();
        editar.setEnabled(hay);
        historial.setEnabled(hay);
        eliminar.setEnabled(hay);
    }

    private void crear() {
        ClienteDialogo.abrir(this, clientes, null, () -> completar("Cliente guardado."));
    }

    private void editar(Cliente cliente) {
        ClienteDialogo.abrir(this, clientes, cliente, () -> completar("Cliente guardado."));
    }

    private void verHistorial(Cliente cliente) {
        ConsumoDialogos.historial(this, ventas, cliente);
    }

    private void eliminar(Cliente cliente) {
        if (!Dialogos.confirmar(this, "Eliminar cliente",
                "¿Eliminar a «" + cliente.getNombre() + "»? Esta acción no se puede deshacer.", "Eliminar")) {
            return;
        }
        Tarea.realizar(() -> clientes.eliminar(cliente.getDocumento()),
                () -> completar("Cliente eliminado."),
                error -> Notificaciones.error(this, error.getMessage()));
    }

    private void completar(String mensaje) {
        Notificaciones.exito(this, mensaje);
        refrescar();
    }

    private void cambiarPagina(int delta) {
        paginaActual += delta;
        filtrar();
    }

    private void reiniciar() {
        paginaActual = 1;
        filtrar();
    }
}
