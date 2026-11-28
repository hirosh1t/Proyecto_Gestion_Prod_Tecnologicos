package app.ui;

import app.models.Cliente;
import app.models.ClienteUsuario;
import app.repositories.ClienteRepository;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridLayout;

public final class PerfilClientePanel extends JPanel {

    private final ClienteRepository clientes;
    private final String documento;
    private final JTextField tipoDocumento = new JTextField();
    private final JTextField nombre = new JTextField();
    private final JTextField correo = new JTextField();
    private final JTextField telefono = new JTextField();
    private final JTextField direccion = new JTextField();

    public PerfilClientePanel(ClienteRepository clientes, ClienteUsuario usuario) {
        super(new GridLayout(0, 2, 8, 8));
        this.clientes = clientes;
        this.documento = usuario.getDocumento();
        setBorder(BorderFactory.createTitledBorder("Mi perfil"));
        agregar("Tipo de documento", tipoDocumento);
        agregar("Documento", new JTextField(documento));
        agregar("Nombre", nombre);
        agregar("Correo (usuario)", correo);
        agregar("Teléfono", telefono);
        agregar("Dirección de envío", direccion);
        JButton guardar = new JButton("Guardar cambios");
        guardar.addActionListener(event -> guardar());
        add(new JLabel());
        add(guardar);
        cargar();
    }

    private void agregar(String titulo, JTextField campo) {
        campo.setEditable(!"Documento".equals(titulo) && !"Correo (usuario)".equals(titulo));
        add(new JLabel(titulo));
        add(campo);
    }

    private void cargar() {
        try {
            Cliente cliente = clientes.buscarPorId(documento)
                    .orElseThrow(() -> new IllegalArgumentException("No se encontró el perfil del cliente."));
            tipoDocumento.setText(cliente.getTipoDocumento());
            nombre.setText(cliente.getNombre());
            correo.setText(cliente.getCorreo());
            telefono.setText(cliente.getTelefono());
            direccion.setText(cliente.getDireccion());
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void guardar() {
        try {
            clientes.actualizar(new Cliente(documento, tipoDocumento.getText(), nombre.getText(),
                    telefono.getText(), correo.getText(), direccion.getText()));
            JOptionPane.showMessageDialog(this, "Perfil actualizado correctamente.");
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void mostrarError(RuntimeException exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(),
                "No se pudo actualizar el perfil", JOptionPane.ERROR_MESSAGE);
    }
}
