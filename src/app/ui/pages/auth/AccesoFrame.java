package app.ui.pages.auth;

import app.models.Usuario;
import app.services.ServicioAutenticacion;
import app.ui.pages.catalogo.CatalogoPublicoFrame;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;

public final class AccesoFrame extends JFrame {

    private final Consumer<Usuario> alIngresar;
    private final Lienzo lienzo = new Lienzo();
    private final IngresoVista ingreso;
    private final RegistroVista registro;
    private final RecuperacionVista recuperacion;
    private final RestablecerVista restablecimiento;
    private final AdministradorVista administrador;
    private VistaAcceso actual;

    public AccesoFrame(ServicioAutenticacion autenticacion, boolean requiereAdministrador,
            Consumer<Usuario> alIngresar) {
        super("Gestión Técnica");
        this.alIngresar = alIngresar;
        ingreso = IngresoVista.crear(this, autenticacion);
        registro = RegistroVista.crear(this, autenticacion);
        recuperacion = RecuperacionVista.crear(this, autenticacion);
        restablecimiento = RestablecerVista.crear(this, autenticacion);
        administrador = AdministradorVista.crear(this, autenticacion);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1040, pantalla.width), Math.min(760, pantalla.height));
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);

        JScrollPane desplazamiento = new JScrollPane(lienzo);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.getVerticalScrollBar().setUnitIncrement(16);
        add(new PanelPresentacion(), BorderLayout.WEST);
        add(desplazamiento, BorderLayout.CENTER);
        registrarEscape();

        mostrar(requiereAdministrador ? administrador : ingreso);
    }

    void mostrarIngreso() {
        ingreso.preparar();
        mostrar(ingreso);
    }

    void mostrarIngreso(String cuenta, String mensaje) {
        ingreso.entrarCon(cuenta, mensaje);
        mostrar(ingreso);
    }

    void mostrarRegistro() {
        registro.preparar();
        mostrar(registro);
    }

    void mostrarRecuperacion() {
        recuperacion.preparar();
        mostrar(recuperacion);
    }

    void mostrarRestablecimiento(String mensaje) {
        restablecimiento.abrir(mensaje);
        mostrar(restablecimiento);
    }

    void abrirCatalogo() {
        new CatalogoPublicoFrame().setVisible(true);
    }

    void ingresar(Usuario usuario) {
        alIngresar.accept(usuario);
        dispose();
    }

    private void mostrar(VistaAcceso vista) {
        actual = vista;
        lienzo.removeAll();
        GridBagConstraints centro = new GridBagConstraints();
        centro.weightx = 1;
        centro.weighty = 1;
        lienzo.add(vista, centro);
        getRootPane().setDefaultButton(vista.botonPrincipal());
        lienzo.revalidate();
        lienzo.repaint();
        SwingUtilities.invokeLater(vista::enfocar);
    }

    private void registrarEscape() {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "volver");
        getRootPane().getActionMap().put("volver", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (actual != ingreso && actual != administrador) {
                    mostrarIngreso();
                }
            }
        });
    }

    private static final class Lienzo extends JPanel implements Scrollable {

        private Lienzo() {
            super(new GridBagLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return visible.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() != null && getParent().getHeight() > getPreferredSize().height;
        }
    }
}
