package app.ui.components;

import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public final class CampoBusqueda extends JTextField {

    private static final int ESPERA = 250;

    public CampoBusqueda(String ejemplo, Runnable alCambiar) {
        super(18);
        putClientProperty("JTextField.placeholderText", ejemplo);
        putClientProperty("JTextField.leadingIcon", Icono.BUSCAR.crear(16));
        putClientProperty("JTextField.showClearButton", true);
        setToolTipText(ejemplo + " (Ctrl+F)");
        getAccessibleContext().setAccessibleName(ejemplo);
        Timer espera = new Timer(ESPERA, event -> alCambiar.run());
        espera.setRepeats(false);
        getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { espera.restart(); }
            @Override public void removeUpdate(DocumentEvent event) { espera.restart(); }
            @Override public void changedUpdate(DocumentEvent event) { espera.restart(); }
        });
    }

    public String texto() {
        return getText().trim();
    }

    public boolean coincide(String... valores) {
        String buscado = texto().toLowerCase();
        for (String valor : valores) {
            if (valor != null && valor.toLowerCase().contains(buscado)) {
                return true;
            }
        }
        return false;
    }
}
