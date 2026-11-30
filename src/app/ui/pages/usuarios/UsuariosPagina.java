package app.ui.pages.usuarios;

import app.models.CuentaUsuario;
import app.models.Pagina;
import app.repositories.UsuarioRepository;
import app.services.ServicioAutenticacion;
import app.ui.components.Atajos;
import app.ui.components.Botones;
import app.ui.components.CampoBusqueda;
import app.ui.components.Columna;
import app.ui.components.Consulta;
import app.ui.components.Dialogos;
import app.ui.components.Etiqueta;
import app.ui.components.Icono;
import app.ui.components.Notificaciones;
import app.ui.components.Paginador;
import app.ui.components.Paneles;
import app.ui.components.Refrescable;
import app.ui.components.TablaDatos;
import app.ui.components.Tarea;
import app.ui.components.Tarjeta;
import app.ui.components.Tono;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.List;
import java.util.Locale;

public final class UsuariosPagina extends JPanel implements Refrescable {

    private static final int TAMANO_PAGINA = 12;
    private static final String ADMINISTRADOR = "ADMINISTRADOR";
    private static final String TODOS_ROLES = "Todos los roles";
    private static final String TODOS_ESTADOS = "Todos los estados";
    private static final String ACTIVA = "Activa";
    private static final String INACTIVA = "Inactiva";

    private final ServicioAutenticacion autenticacion;
    private final UsuarioRepository usuarios;
    private final Consulta consulta = new Consulta();
    private final CampoBusqueda busqueda = new CampoBusqueda("Buscar por usuario, nombre o correo",
            this::reiniciar);
    private final JComboBox<String> rol =
            new JComboBox<>(new String[]{TODOS_ROLES, "Administrador", "Vendedor", "Cliente"});
    private final JComboBox<String> estado = new JComboBox<>(new String[]{TODOS_ESTADOS, ACTIVA, INACTIVA});
    private final TablaDatos<CuentaUsuario> tabla = new TablaDatos<>("No hay cuentas que coincidan.",
            Columna.texto("Usuario", 150, cuenta -> cuenta.usuario().getNombreUsuario()),
            Columna.texto("Nombre", 160, cuenta -> cuenta.usuario().getNombreCompleto()),
            Columna.texto("Correo", 170,
                    cuenta -> cuenta.usuario().getCorreo() == null ? "" : cuenta.usuario().getCorreo()),
            Columna.etiqueta("Rol", 150, UsuariosPagina::etiquetaRol),
            Columna.etiqueta("Estado", 90, cuenta -> cuenta.activo()
                    ? new Etiqueta(ACTIVA, Tono.EXITO) : new Etiqueta(INACTIVA, Tono.PELIGRO)));
    private final Paginador paginador = new Paginador(this::cambiarPagina);
    private final JButton cambiar = Botones.secundario("Activar / desactivar", Icono.ESTADO);
    private List<CuentaUsuario> todas = List.of();
    private int paginaActual = 1;

    public UsuariosPagina(ServicioAutenticacion autenticacion, UsuarioRepository usuarios) {
        super(new BorderLayout(0, 10));
        this.autenticacion = autenticacion;
        this.usuarios = usuarios;

        JButton nuevo = Botones.primario("Nuevo vendedor", Icono.NUEVO);
        nuevo.setToolTipText("Nuevo vendedor (Ctrl+N)");
        nuevo.addActionListener(event -> crear());
        rol.getAccessibleContext().setAccessibleName("Rol");
        estado.getAccessibleContext().setAccessibleName("Estado");
        rol.addActionListener(event -> reiniciar());
        estado.addActionListener(event -> reiniciar());

        add(Paneles.columna(8, Paneles.expandido(busqueda, nuevo),
                Paneles.extremos(Paneles.fila(rol, estado), null)), BorderLayout.NORTH);
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.add(tabla);
        add(tarjeta, BorderLayout.CENTER);
        cambiar.addActionListener(event -> tabla.seleccionado().ifPresent(this::cambiarEstado));
        add(Paneles.columna(8, Paneles.extremos(cambiar, null), paginador), BorderLayout.SOUTH);

        tabla.alSeleccionar(this::actualizarAcciones);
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
        consulta.solicitar(usuarios::listarTodas, resultado -> {
            todas = resultado;
            filtrar();
        }, error -> {
            tabla.fallar();
            Notificaciones.error(this, error.getMessage());
        });
    }

    private void filtrar() {
        Object rolElegido = rol.getSelectedItem();
        Object estadoElegido = estado.getSelectedItem();
        List<CuentaUsuario> visibles = todas.stream()
                .filter(cuenta -> TODOS_ROLES.equals(rolElegido) || etiquetaRol(cuenta).texto().equals(rolElegido))
                .filter(cuenta -> TODOS_ESTADOS.equals(estadoElegido)
                        || cuenta.activo() == ACTIVA.equals(estadoElegido))
                .filter(cuenta -> busqueda.coincide(cuenta.usuario().getNombreUsuario(),
                        cuenta.usuario().getNombreCompleto(), cuenta.usuario().getCorreo()))
                .toList();
        Pagina<CuentaUsuario> pagina = Paginador.recortar(visibles, paginaActual, TAMANO_PAGINA);
        paginaActual = pagina.paginaActual();
        tabla.mostrar(pagina.elementos());
        paginador.mostrar(pagina, "cuentas");
    }

    private void actualizarAcciones() {
        CuentaUsuario cuenta = tabla.seleccionado().orElse(null);
        boolean permitido = cuenta != null && !ADMINISTRADOR.equals(cuenta.usuario().getRol());
        cambiar.setEnabled(permitido);
        cambiar.setText(!permitido ? "Activar / desactivar"
                : cuenta.activo() ? "Desactivar cuenta" : "Activar cuenta");
        cambiar.setToolTipText(cuenta != null && !permitido
                ? "Las cuentas de administrador no se pueden desactivar." : null);
    }

    private void crear() {
        VendedorDialogo.abrir(this, autenticacion, () -> completar("Cuenta de vendedor creada."));
    }

    private void cambiarEstado(CuentaUsuario cuenta) {
        String nombre = cuenta.usuario().getNombreUsuario();
        boolean activar = !cuenta.activo();
        if (!activar && !Dialogos.confirmar(this, "Desactivar cuenta",
                "¿Desactivar la cuenta «" + nombre + "»? No podrá iniciar sesión.", "Desactivar")) {
            return;
        }
        Tarea.realizar(() -> usuarios.cambiarEstado(nombre, activar),
                () -> completar(activar ? "Cuenta activada." : "Cuenta desactivada."),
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

    private static Etiqueta etiquetaRol(CuentaUsuario cuenta) {
        String valor = cuenta.usuario().getRol();
        Tono tono = ADMINISTRADOR.equals(valor) ? Tono.INFORMATIVO
                : "VENDEDOR".equals(valor) ? Tono.ALERTA : Tono.NEUTRO;
        return new Etiqueta(valor.charAt(0) + valor.substring(1).toLowerCase(Locale.ROOT), tono);
    }
}
