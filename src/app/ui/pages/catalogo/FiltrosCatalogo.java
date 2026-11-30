package app.ui.pages.catalogo;

import app.ui.components.CampoBusqueda;
import app.ui.components.Paneles;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import java.util.ArrayList;
import java.util.List;

public final class FiltrosCatalogo {

    private static final String TODAS = "Todas las categorías";
    private static final String[] ORDENES = {"NOMBRE", "PRECIO_ASC", "PRECIO_DESC", "STOCK_DESC"};

    private final CampoBusqueda busqueda;
    private final JComboBox<String> categoria = new JComboBox<>(new String[]{TODAS});
    private final JComboBox<String> orden = new JComboBox<>(new String[]{
            "Ordenar por nombre", "Precio: menor a mayor", "Precio: mayor a menor", "Mayor stock"});
    private boolean actualizando;

    public FiltrosCatalogo(Runnable alCambiar) {
        busqueda = new CampoBusqueda("Buscar por nombre, código o especificación", alCambiar);
        categoria.getAccessibleContext().setAccessibleName("Categoría");
        orden.getAccessibleContext().setAccessibleName("Orden");
        categoria.addActionListener(event -> {
            if (!actualizando) {
                alCambiar.run();
            }
        });
        orden.addActionListener(event -> alCambiar.run());
    }

    public CampoBusqueda busqueda() {
        return busqueda;
    }

    public JPanel selectores() {
        return Paneles.fila(categoria, orden);
    }

    public String categoria() {
        Object elegida = categoria.getSelectedItem();
        return elegida == null || TODAS.equals(elegida) ? "" : elegida.toString();
    }

    public String orden() {
        return ORDENES[Math.max(0, orden.getSelectedIndex())];
    }

    public void mostrarCategorias(List<String> categorias) {
        List<String> opciones = new ArrayList<>();
        opciones.add(TODAS);
        opciones.addAll(categorias);
        Object elegida = categoria.getSelectedItem();
        actualizando = true;
        categoria.setModel(new DefaultComboBoxModel<>(opciones.toArray(String[]::new)));
        categoria.setSelectedItem(opciones.contains(String.valueOf(elegida)) ? elegida : TODAS);
        actualizando = false;
    }
}
