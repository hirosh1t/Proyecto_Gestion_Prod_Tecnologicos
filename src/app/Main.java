package app;

import app.data.DatabaseConnection;
import app.models.Usuario;
import app.repositories.UsuarioRepository;
import app.services.ServicioAutenticacion;
import app.ui.AccesoDialog;
import app.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::iniciar);
    }

    private static void iniciar() {
        try {
            DatabaseConnection.initializeSchema();
            ServicioAutenticacion autenticacion = new ServicioAutenticacion(new UsuarioRepository());
            if (autenticacion.requiereAdministradorInicial()
                    && !AccesoDialog.crearAdministradorInicial(autenticacion)) {
                return;
            }
            Optional<Usuario> usuario = AccesoDialog.iniciarSesion(autenticacion);
            usuario.ifPresent(cuenta -> new MainFrame(cuenta).setVisible(true));
        } catch (SQLException | IOException exception) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo iniciar la aplicación.\n" + exception.getMessage()
                            + "\n\nRevisa PostgreSQL, las variables DB_URL, DB_USER y DB_PASSWORD, "
                            + "y que db/schema.sql esté disponible.",
                    "Error de inicio", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(null, exception.getMessage(),
                    "Error de inicio", JOptionPane.ERROR_MESSAGE);
        }
    }
}
