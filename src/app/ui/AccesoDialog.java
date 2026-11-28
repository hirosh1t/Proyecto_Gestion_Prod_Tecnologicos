package app.ui;

import app.models.Usuario;
import app.models.Cliente;
import app.services.ServicioAutenticacion;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.Optional;

public final class AccesoDialog {

    private AccesoDialog() {
    }

    public static boolean crearAdministradorInicial(ServicioAutenticacion autenticacion) {
        JTextField nombre = new JTextField();
        JTextField usuario = new JTextField();
        JTextField correo = new JTextField();
        JPasswordField password = new JPasswordField();
        JPasswordField confirmar = new JPasswordField();
        JPanel formulario = formulario(
                "Nombre completo", nombre,
                "Usuario", usuario,
                "Correo de recuperación", correo,
                "Contraseña (mínimo 10 caracteres)", password,
                "Confirmar contraseña", confirmar);
        while (true) {
            int opcion = JOptionPane.showConfirmDialog(null, formulario,
                    "Crear administrador inicial", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (opcion != JOptionPane.OK_OPTION) {
                return false;
            }
            char[] clave = password.getPassword();
            char[] repetida = confirmar.getPassword();
            try {
                if (!java.util.Arrays.equals(clave, repetida)) {
                    throw new IllegalArgumentException("Las contraseñas no coinciden.");
                }
                autenticacion.crearAdministradorInicial(usuario.getText(), nombre.getText(),
                        correo.getText(), clave);
                return true;
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(null, exception.getMessage(),
                        "No se pudo crear la cuenta", JOptionPane.ERROR_MESSAGE);
            } finally {
                java.util.Arrays.fill(clave, '\0');
                java.util.Arrays.fill(repetida, '\0');
                password.setText("");
                confirmar.setText("");
            }
        }
    }

    public static Optional<Usuario> iniciarSesion(ServicioAutenticacion autenticacion) {
        JTextField usuario = new JTextField();
        JPasswordField password = new JPasswordField();
        JPanel formulario = formulario("Usuario", usuario, "Contraseña", password);
        while (true) {
            Object[] opciones = {"Iniciar sesión", "Crear cuenta cliente", "Recuperar contraseña",
                    "Catálogo público", "Salir"};
            int opcion = JOptionPane.showOptionDialog(null, formulario,
                    "Sistema de gestión - Iniciar sesión", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);
            if (opcion == 4 || opcion == JOptionPane.CLOSED_OPTION) {
                return Optional.empty();
            }
            if (opcion == 1) {
                registrarCliente(autenticacion);
                continue;
            }
            if (opcion == 2) {
                recuperarPassword(autenticacion);
                continue;
            }
            if (opcion == 3) {
                new CatalogoPublicoFrame().setVisible(true);
                continue;
            }
            if (opcion != 0) {
                continue;
            }
            char[] clave = password.getPassword();
            try {
                Optional<Usuario> cuenta = autenticacion.autenticar(usuario.getText(), clave);
                if (cuenta.isPresent()) {
                    return cuenta;
                }
                JOptionPane.showMessageDialog(null, "Usuario o contraseña incorrectos.",
                        "Acceso denegado", JOptionPane.WARNING_MESSAGE);
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(null, exception.getMessage(),
                        "Error de autenticación", JOptionPane.ERROR_MESSAGE);
            } finally {
                java.util.Arrays.fill(clave, '\0');
                password.setText("");
            }
        }
    }

    private static void registrarCliente(ServicioAutenticacion autenticacion) {
        JComboBox<String> tipoDocumento = new JComboBox<>(new String[]{"DNI", "CE", "Pasaporte", "RUC"});
        JTextField documento = new JTextField();
        JTextField nombre = new JTextField();
        JTextField correo = new JTextField();
        JTextField telefono = new JTextField();
        JTextField direccion = new JTextField();
        JPasswordField password = new JPasswordField();
        JPasswordField confirmar = new JPasswordField();
        JPanel formulario = formulario(
                "Tipo de documento", tipoDocumento,
                "Número de documento", documento,
                "Nombres y apellidos", nombre,
                "Correo electrónico", correo,
                "Teléfono", telefono,
                "Dirección", direccion,
                "Contraseña (mínimo 10 caracteres)", password,
                "Confirmar contraseña", confirmar);
        while (true) {
            int opcion = JOptionPane.showConfirmDialog(null, formulario, "Registro de cliente",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (opcion != JOptionPane.OK_OPTION) {
                return;
            }
            char[] clave = password.getPassword();
            char[] repetida = confirmar.getPassword();
            try {
                if (!Arrays.equals(clave, repetida)) {
                    throw new IllegalArgumentException("Las contraseñas no coinciden.");
                }
                Cliente cliente = new Cliente(documento.getText(), tipoDocumento.getSelectedItem().toString(),
                        nombre.getText(), telefono.getText(), correo.getText(), direccion.getText());
                autenticacion.registrarCliente(cliente, clave);
                String mensaje = "Cuenta creada correctamente. Ya puedes iniciar sesión con tu correo.";
                if (autenticacion.correoConfigurado()) {
                    try {
                        autenticacion.enviarConfirmacionRegistro(cliente.getCorreo(), cliente.getNombre());
                    } catch (RuntimeException errorCorreo) {
                        mensaje += "\nNo se pudo enviar la confirmación por correo: " + errorCorreo.getMessage();
                    }
                }
                JOptionPane.showMessageDialog(null, mensaje);
                return;
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(null, exception.getMessage(),
                        "No se pudo crear la cuenta", JOptionPane.ERROR_MESSAGE);
            } finally {
                Arrays.fill(clave, '\0');
                Arrays.fill(repetida, '\0');
                password.setText("");
                confirmar.setText("");
            }
        }
    }

    private static void recuperarPassword(ServicioAutenticacion autenticacion) {
        JTextField correo = new JTextField();
        if (JOptionPane.showConfirmDialog(null, formulario("Correo de la cuenta", correo),
                "Recuperar contraseña", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String mensaje = autenticacion.solicitarRecuperacion(correo.getText());
            JOptionPane.showMessageDialog(null, mensaje);
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(null, exception.getMessage(),
                    "No se pudo enviar el enlace", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextField token = new JTextField();
        JPasswordField password = new JPasswordField();
        JPasswordField confirmar = new JPasswordField();
        JPanel formulario = formulario("Código recibido por correo", token,
                "Nueva contraseña (mínimo 10 caracteres)", password,
                "Confirmar contraseña", confirmar);
        if (JOptionPane.showConfirmDialog(null, formulario, "Restablecer contraseña",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        char[] clave = password.getPassword();
        char[] repetida = confirmar.getPassword();
        try {
            if (!Arrays.equals(clave, repetida)) {
                throw new IllegalArgumentException("Las contraseñas no coinciden.");
            }
            autenticacion.restablecerPassword(token.getText(), clave);
            JOptionPane.showMessageDialog(null, "La contraseña se actualizó correctamente.");
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(null, exception.getMessage(),
                    "No se pudo restablecer la contraseña", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(clave, '\0');
            Arrays.fill(repetida, '\0');
            password.setText("");
            confirmar.setText("");
        }
    }

    private static JPanel formulario(Object... campos) {
        JPanel panel = new JPanel(new GridLayout(campos.length / 2, 2, 8, 8));
        for (int i = 0; i < campos.length; i += 2) {
            panel.add(new JLabel(campos[i].toString()));
            panel.add((Component) campos[i + 1]);
        }
        return panel;
    }
}
