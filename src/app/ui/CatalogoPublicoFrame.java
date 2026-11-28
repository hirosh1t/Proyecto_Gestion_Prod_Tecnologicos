package app.ui;

import app.repositories.ProductoRepository;

import javax.swing.JFrame;

public final class CatalogoPublicoFrame extends JFrame {

    public CatalogoPublicoFrame() {
        super("Catálogo público de productos técnicos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        add(new ProductoPanel(new ProductoRepository(), false));
    }
}
