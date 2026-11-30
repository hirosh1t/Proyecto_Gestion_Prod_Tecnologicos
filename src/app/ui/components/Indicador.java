package app.ui.components;

import javax.swing.JLabel;
import java.awt.GridLayout;

public final class Indicador extends Tarjeta {

    private final JLabel valor = Textos.cifra("—");

    public Indicador(String titulo) {
        super(new GridLayout(0, 1, 0, 2));
        add(Textos.secundario(titulo));
        add(valor);
    }

    public void mostrar(String texto) {
        valor.setText(texto);
    }
}
