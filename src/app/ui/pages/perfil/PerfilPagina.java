package app.ui.pages.perfil;

import app.models.Cliente;
import app.models.ClienteUsuario;
import app.repositories.ClienteRepository;
import app.ui.components.Botones;
import app.ui.components.CampoFormulario;
import app.ui.components.Icono;
import app.ui.components.Notificaciones;
import app.ui.components.Paneles;
import app.ui.components.Tarea;
import app.ui.components.Tarjeta;
import app.ui.components.Validaciones;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

public final class PerfilPagina extends JPanel {

    private static final int ANCHO = 620;

    private final ClienteRepository clientes;
    private final String documento;
    private final CampoFormulario tipo = CampoFormulario.lista("Tipo de documento",
            "DNI", "CE", "Pasaporte", "RUC");
    private final CampoFormulario numero = CampoFormulario.texto("Número de documento", "");
    private final CampoFormulario nombre = CampoFormulario.texto("Nombres y apellidos", "Como figuran en tu documento");
    private final CampoFormulario correo = CampoFormulario.texto("Correo (usuario)", "");
    private final CampoFormulario telefono = CampoFormulario.texto("Teléfono", "Ej. 987 654 321");
    private final CampoFormulario direccion = CampoFormulario.texto("Dirección de envío", "Dirección de entrega");
    private final JButton guardar = Botones.primario("Guardar cambios", Icono.GUARDAR);

    public PerfilPagina(ClienteRepository clientes, ClienteUsuario usuario) {
        super(new BorderLayout());
        this.clientes = clientes;
        this.documento = usuario.getDocumento();
        numero.escribir(documento);
        numero.soloLectura();
        correo.soloLectura();
        guardar.setEnabled(false);
        guardar.addActionListener(event -> guardar());

        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.add(Paneles.columna(4, par(tipo, numero), nombre, par(correo, telefono), direccion,
                Paneles.extremos(null, guardar)));
        tarjeta.setPreferredSize(new Dimension(ANCHO, tarjeta.getPreferredSize().height));
        add(Paneles.extremos(Paneles.columna(0, tarjeta), null), BorderLayout.NORTH);
        cargar();
    }

    private static JPanel par(CampoFormulario izquierdo, CampoFormulario derecho) {
        JPanel par = Paneles.transparente(new GridLayout(1, 2, 14, 0));
        par.add(izquierdo);
        par.add(derecho);
        return par;
    }

    private void cargar() {
        Tarea.ejecutar(() -> clientes.buscarPorId(documento).orElseThrow(
                () -> new IllegalArgumentException("No se encontró el perfil del cliente.")), cliente -> {
                    tipo.escribir(cliente.getTipoDocumento());
                    nombre.escribir(cliente.getNombre());
                    correo.escribir(cliente.getCorreo() == null ? "" : cliente.getCorreo());
                    telefono.escribir(cliente.getTelefono());
                    direccion.escribir(cliente.getDireccion());
                    guardar.setEnabled(true);
                }, error -> Notificaciones.error(this, error.getMessage()));
    }

    private void guardar() {
        if (!(Validaciones.obligatorio(nombre) & Validaciones.obligatorio(telefono))) {
            return;
        }
        Cliente cliente;
        try {
            cliente = new Cliente(documento, tipo.valor(), nombre.valor(), telefono.valor(), correo.valor(),
                    direccion.valor());
        } catch (IllegalArgumentException error) {
            Notificaciones.error(this, error.getMessage());
            return;
        }
        guardar.setEnabled(false);
        Tarea.realizar(() -> clientes.actualizar(cliente), () -> {
            guardar.setEnabled(true);
            Notificaciones.exito(this, "Perfil actualizado correctamente.");
        }, error -> {
            guardar.setEnabled(true);
            Notificaciones.error(this, error.getMessage());
        });
    }
}
