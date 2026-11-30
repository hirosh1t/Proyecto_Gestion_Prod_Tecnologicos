package app.ui.pages.catalogo;

import app.repositories.ProductoRepository;
import app.ui.components.Paneles;
import app.ui.components.Textos;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;

public final class CatalogoPublicoFrame extends JFrame {

    public CatalogoPublicoFrame() {
        super("Catálogo público de productos técnicos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1120, pantalla.width), Math.min(760, pantalla.height));
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);

        ProductoRepository productos = new ProductoRepository();
        JPanel contenido = new JPanel(new BorderLayout(0, 14));
        contenido.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        contenido.add(Paneles.columna(2, Textos.titulo("Catálogo de productos"),
                Textos.secundario("Consulta precios, disponibilidad y fichas técnicas.")), BorderLayout.NORTH);
        contenido.add(new CatalogoVista(productos,
                producto -> FichaProducto.abrir(this.getRootPane(), productos, producto.getCodigo(), null),
                null, null), BorderLayout.CENTER);
        setContentPane(contenido);
    }
}
