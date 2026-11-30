package app.ui.pages.compra;

import app.ui.components.Formatos;
import app.ui.components.Paneles;
import app.ui.components.Textos;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.math.BigDecimal;

public final class Totales extends JPanel {

    private final JLabel subtotal = new JLabel("—");
    private final JLabel envio = new JLabel("—");
    private final JLabel total = Textos.cifra("—");

    public Totales() {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        add(Paneles.columna(2,
                Paneles.extremos(Textos.secundario("Subtotal"), subtotal),
                Paneles.extremos(Textos.secundario("Envío"), envio),
                Paneles.extremos(Textos.subtitulo("Total"), total)));
    }

    public void mostrar(BigDecimal productos, BigDecimal costoEnvio) {
        subtotal.setText(Formatos.importe(productos));
        envio.setText(costoEnvio == null ? "—" : Formatos.importe(costoEnvio));
        total.setText(costoEnvio == null ? "—" : Formatos.importe(productos.add(costoEnvio)));
    }
}
