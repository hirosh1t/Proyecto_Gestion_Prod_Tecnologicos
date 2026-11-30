package app.ui.pages.auth;

import app.ui.components.Aviso;
import app.ui.components.Botones;
import app.ui.components.CampoFormulario;
import app.ui.components.Icono;
import app.ui.components.Tarea;
import app.ui.components.Textos;
import app.ui.components.Validaciones;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import java.util.function.Supplier;

abstract class VistaAcceso extends JPanel {

    private static final int CLAVE_MINIMA = 10;

    protected final AccesoFrame ventana;
    protected final Aviso aviso = new Aviso();
    private final CampoFormulario[] campos;
    private final JButton principal;
    private int fila;
    private boolean ocupada;

    protected VistaAcceso(AccesoFrame ventana, String titulo, String descripcion, JButton principal,
            CampoFormulario... campos) {
        super(new GridBagLayout());
        this.ventana = ventana;
        this.principal = principal;
        this.campos = campos;
        setBorder(BorderFactory.createEmptyBorder(18, 40, 18, 40));
        agregar(Textos.titulo(titulo), 2);
        agregar(Textos.secundario(descripcion), 12);
        agregar(aviso, 10);
        principal.addActionListener(event -> intentarEnvio());
    }

    protected abstract boolean validar();

    protected abstract void enviar();

    JButton botonPrincipal() {
        return principal;
    }

    void preparar() {
        aviso.ocultar();
        for (CampoFormulario campo : campos) {
            campo.vaciar();
        }
    }

    void enfocar() {
        campos[0].enfocar();
    }

    protected final void agregar(JComponent componente, int separacion) {
        GridBagConstraints posicion = new GridBagConstraints();
        posicion.gridx = 0;
        posicion.gridy = fila++;
        posicion.weightx = 1;
        posicion.fill = GridBagConstraints.HORIZONTAL;
        posicion.insets = new Insets(0, 0, separacion, 0);
        add(componente, posicion);
    }

    protected final void agregarPar(JComponent izquierda, JComponent derecha) {
        JPanel par = new JPanel(new GridLayout(1, 2, 14, 0));
        par.setOpaque(false);
        par.add(izquierda);
        par.add(derecha);
        agregar(par, 4);
    }

    protected final void agregarEnlaces(JComponent... enlaces) {
        JPanel linea = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        linea.setOpaque(false);
        for (JComponent enlace : enlaces) {
            linea.add(enlace);
        }
        agregar(linea, 4);
    }

    protected final JButton enlaceVolver() {
        JButton volver = Botones.enlace("Volver a iniciar sesión", ventana::mostrarIngreso);
        volver.setIcon(Icono.VOLVER.crear(16));
        return volver;
    }

    protected final <T> void enSegundoPlano(String textoOcupado, Supplier<T> trabajo, Consumer<T> alTerminar) {
        String textoNormal = principal.getText();
        ocupar(true, textoOcupado);
        Tarea.ejecutar(trabajo, resultado -> {
            ocupar(false, textoNormal);
            alTerminar.accept(resultado);
        }, error -> {
            ocupar(false, textoNormal);
            aviso.error(error.getMessage());
        });
    }

    protected static boolean obligatorio(CampoFormulario campo) {
        return Validaciones.obligatorio(campo);
    }

    protected static boolean correoValido(CampoFormulario campo) {
        return Validaciones.correo(campo);
    }

    protected static boolean claveNueva(CampoFormulario clave, CampoFormulario confirmacion) {
        char[] primera = clave.clave();
        char[] segunda = confirmacion.clave();
        boolean larga = clave.exigir(primera.length >= CLAVE_MINIMA,
                "Debe tener al menos " + CLAVE_MINIMA + " caracteres.");
        boolean igual = confirmacion.exigir(java.util.Arrays.equals(primera, segunda),
                "Las contraseñas no coinciden.");
        java.util.Arrays.fill(primera, '\0');
        java.util.Arrays.fill(segunda, '\0');
        return larga && igual;
    }

    private void intentarEnvio() {
        if (ocupada) {
            return;
        }
        aviso.ocultar();
        if (validar()) {
            enviar();
            return;
        }
        for (CampoFormulario campo : campos) {
            if (campo.tieneError()) {
                campo.enfocar();
                return;
            }
        }
    }

    private void ocupar(boolean activo, String texto) {
        ocupada = activo;
        principal.setEnabled(!activo);
        principal.setText(texto);
    }
}
