package app.ui.components;

import app.ui.theme.Estilos;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.BorderLayout;
import java.awt.KeyboardFocusManager;
import java.util.List;

public final class CampoFormulario extends JPanel {

    private static final String SIN_ERROR = " ";
    private static final String CONTORNO = "JComponent.outline";

    private final JComponent control;
    private final JTextComponent texto;
    private final JComboBox<String> lista;
    private final JLabel titulo;
    private final JLabel error = Estilos.aplicar(new JLabel(SIN_ERROR),
            "foreground: $app.errorText; font: -2");

    private CampoFormulario(String etiqueta, JComponent control, JTextComponent texto, JComboBox<String> lista) {
        super(new BorderLayout(0, 4));
        this.control = control;
        this.texto = texto;
        this.lista = lista;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        titulo = Textos.destacado(etiqueta);
        titulo.setLabelFor(texto != null ? texto : lista);
        add(titulo, BorderLayout.NORTH);
        add(control, BorderLayout.CENTER);
        add(error, BorderLayout.SOUTH);
        if (texto != null) {
            alEscribir(texto, this::limpiarError);
        }
    }

    public static CampoFormulario texto(String etiqueta, String ejemplo) {
        JTextField control = new JTextField(16);
        control.putClientProperty("JTextField.placeholderText", ejemplo);
        return new CampoFormulario(etiqueta, control, control, null);
    }

    public static CampoFormulario contrasena(String etiqueta) {
        JPasswordField control = new JPasswordField(16);
        return new CampoFormulario(etiqueta, control, control, null);
    }

    public static CampoFormulario lista(String etiqueta, String... opciones) {
        JComboBox<String> control = new JComboBox<>(opciones);
        return new CampoFormulario(etiqueta, control, null, control);
    }

    public static CampoFormulario listaEditable(String etiqueta, List<String> opciones) {
        JComboBox<String> control = new JComboBox<>(opciones.toArray(String[]::new));
        control.setEditable(true);
        return new CampoFormulario(etiqueta, control, (JTextField) control.getEditor().getEditorComponent(), control);
    }

    public static CampoFormulario area(String etiqueta, int filas) {
        JTextArea area = new JTextArea(filas, 24);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
        area.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
        return new CampoFormulario(etiqueta, new JScrollPane(area), area, null);
    }

    public CampoFormulario conAccion(JComponent accion) {
        add(Paneles.extremos(titulo, accion), BorderLayout.NORTH);
        return this;
    }

    public String valor() {
        return texto != null ? texto.getText().trim() : String.valueOf(lista.getSelectedItem());
    }

    public void escribir(String valor) {
        if (lista == null) {
            texto.setText(valor);
            return;
        }
        if (!lista.isEditable() && !contiene(valor)) {
            lista.addItem(valor);
        }
        lista.setSelectedItem(valor);
        limpiarError();
    }

    public char[] clave() {
        return ((JPasswordField) texto).getPassword();
    }

    public void vaciar() {
        if (texto != null) {
            texto.setText("");
        } else {
            lista.setSelectedIndex(0);
        }
        limpiarError();
    }

    public void soloLectura() {
        if (lista == null) {
            texto.setEditable(false);
        } else {
            lista.setEnabled(false);
        }
    }

    public void alCambiar(Runnable accion) {
        if (texto != null) {
            alEscribir(texto, accion);
        } else {
            lista.addActionListener(event -> accion.run());
        }
    }

    public void alConfirmar(Runnable accion) {
        if (texto instanceof JTextField campo) {
            campo.addActionListener(event -> accion.run());
        }
    }

    public boolean exigir(boolean valido, String mensaje) {
        if (valido) {
            limpiarError();
        } else {
            control.putClientProperty(CONTORNO, "error");
            control.repaint();
            error.setText(mensaje);
        }
        return valido;
    }

    public void limpiarError() {
        control.putClientProperty(CONTORNO, null);
        control.repaint();
        error.setText(SIN_ERROR);
    }

    public void enfocar() {
        (texto != null ? texto : lista).requestFocusInWindow();
    }

    public boolean tieneError() {
        return !SIN_ERROR.equals(error.getText());
    }

    private boolean contiene(String valor) {
        for (int i = 0; i < lista.getItemCount(); i++) {
            if (lista.getItemAt(i).equals(valor)) {
                return true;
            }
        }
        return false;
    }

    private static void alEscribir(JTextComponent componente, Runnable accion) {
        componente.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { accion.run(); }
            @Override public void removeUpdate(DocumentEvent event) { accion.run(); }
            @Override public void changedUpdate(DocumentEvent event) { accion.run(); }
        });
    }
}
