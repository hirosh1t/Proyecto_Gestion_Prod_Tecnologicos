package app;

import app.data.DatabaseConnection;
import app.repositories.UsuarioRepository;
import app.services.ServicioAutenticacion;
import app.ui.MainFrame;
import app.ui.pages.auth.AccesoFrame;
import app.ui.theme.Tema;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.sql.SQLException;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::iniciar);
    }

    private static void iniciar() {
        Tema.instalar();
        try {
            DatabaseConnection.initializeSchema();
            ServicioAutenticacion autenticacion = new ServicioAutenticacion(new UsuarioRepository());
            abrirAcceso(autenticacion, autenticacion.requiereAdministradorInicial());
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

    private static void abrirAcceso(ServicioAutenticacion autenticacion, boolean requiereAdministrador) {
        new AccesoFrame(autenticacion, requiereAdministrador, usuario ->
                new MainFrame(usuario, () -> abrirAcceso(autenticacion, false)).setVisible(true))
                .setVisible(true);
    }
}
