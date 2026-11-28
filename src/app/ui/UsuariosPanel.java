package app.ui;

import app.services.ServicioAutenticacion;
import app.models.CuentaUsuario;
import app.repositories.UsuarioRepository;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.GridLayout;
import java.util.Arrays;

public final class UsuariosPanel extends JPanel {

    private final ServicioAutenticacion autenticacion;
    private final UsuarioRepository usuarios = new UsuarioRepository();
    private final JTextField nombre = new JTextField();
    private final JTextField usuario = new JTextField();
    private final JTextField correo = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final TablaNoEditable modelo = new TablaNoEditable(
            new Object[]{"Usuario", "Nombre", "Rol", "Estado"});
    private final JTable tabla = new JTable(modelo);

    public UsuariosPanel(ServicioAutenticacion autenticacion) {
        super(new java.awt.BorderLayout(10, 10));
        this.autenticacion = autenticacion;
        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.setBorder(BorderFactory.createTitledBorder("Registrar cuenta de vendedor"));
        formulario.add(new JLabel("Nombre completo"));
        formulario.add(nombre);
        formulario.add(new JLabel("Nombre de usuario"));
        formulario.add(usuario);
        formulario.add(new JLabel("Correo de recuperación"));
        formulario.add(correo);
        formulario.add(new JLabel("Contraseña (mínimo 10 caracteres)"));
        formulario.add(password);
        JButton registrar = new JButton("Crear vendedor");
        registrar.addActionListener(event -> crearVendedor());
        formulario.add(new JLabel());
        formulario.add(registrar);
        JButton cambiarEstado = new JButton("Activar / desactivar cuenta");
        cambiarEstado.addActionListener(event -> cambiarEstado());
        JPanel acciones = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        acciones.add(cambiarEstado);
        JPanel contenido = new JPanel(new java.awt.BorderLayout());
        contenido.add(formulario, java.awt.BorderLayout.NORTH);
        contenido.add(acciones, java.awt.BorderLayout.SOUTH);
        add(contenido, java.awt.BorderLayout.NORTH);
        add(new JScrollPane(tabla), java.awt.BorderLayout.CENTER);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        refrescar();
    }

    private void crearVendedor() {
        char[] clave = password.getPassword();
        try {
            autenticacion.crearVendedor(usuario.getText(), nombre.getText(), correo.getText(), clave);
            nombre.setText("");
            usuario.setText("");
            correo.setText("");
            refrescar();
            JOptionPane.showMessageDialog(this, "Cuenta de vendedor creada.");
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "No se pudo crear el usuario", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(clave, '\0');
            password.setText("");
        }
    }

    private void cambiarEstado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una cuenta.");
            return;
        }
        fila = tabla.convertRowIndexToModel(fila);
        String nombreUsuario = modelo.getValueAt(fila, 0).toString();
        String estado = modelo.getValueAt(fila, 3).toString();
        try {
            usuarios.cambiarEstado(nombreUsuario, "Inactiva".equals(estado));
            refrescar();
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "No se pudo cambiar el estado", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refrescar() {
        try {
            modelo.setRowCount(0);
            for (CuentaUsuario cuenta : usuarios.listarTodas()) {
                modelo.addRow(new Object[]{cuenta.usuario().getNombreUsuario(),
                        cuenta.usuario().getNombreCompleto(), cuenta.usuario().getRol(),
                        cuenta.activo() ? "Activa" : "Inactiva"});
            }
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "No se pudo consultar la lista de usuarios", JOptionPane.ERROR_MESSAGE);
        }
    }
}
