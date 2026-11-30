package app.ui.components;

import app.models.Pagina;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.util.List;
import java.util.function.IntConsumer;

public final class Paginador extends JPanel {

    private final JButton anterior = Botones.soloIcono(Icono.ANTERIOR, "Página anterior");
    private final JButton siguiente = Botones.soloIcono(Icono.SIGUIENTE, "Página siguiente");
    private final JLabel estado = Textos.secundario(" ");

    public Paginador(IntConsumer alCambiar) {
        super(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        setOpaque(false);
        anterior.setEnabled(false);
        siguiente.setEnabled(false);
        anterior.addActionListener(event -> alCambiar.accept(-1));
        siguiente.addActionListener(event -> alCambiar.accept(1));
        add(estado);
        add(anterior);
        add(siguiente);
    }

    public void mostrar(Pagina<?> pagina, String elementos) {
        estado.setText("Página %d de %d · %d %s".formatted(pagina.paginaActual(), pagina.totalPaginas(),
                pagina.totalElementos(), elementos));
        anterior.setEnabled(pagina.paginaActual() > 1);
        siguiente.setEnabled(pagina.paginaActual() < pagina.totalPaginas());
    }

    public static <T> Pagina<T> recortar(List<T> todos, int numero, int tamano) {
        int paginas = Math.max(1, (todos.size() + tamano - 1) / tamano);
        int actual = Math.max(1, Math.min(numero, paginas));
        int desde = (actual - 1) * tamano;
        return new Pagina<>(todos.subList(desde, Math.min(todos.size(), desde + tamano)),
                actual, paginas, todos.size());
    }
}
