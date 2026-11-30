package app.ui.components;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public final class TablaDatos<T> extends JPanel {

    private static final String DATOS = "datos";
    private static final String MENSAJE = "mensaje";

    private final List<Columna<T>> columnas;
    private final String sinDatos;
    private final Modelo modelo = new Modelo();
    private final CardLayout vistas = new CardLayout();
    private final JLabel mensaje = Textos.secundario("Cargando…");
    private final JTable tabla;
    private List<T> elementos = List.of();
    private Runnable alSeleccionar = () -> { };

    @SafeVarargs
    @SuppressWarnings("varargs")
    public TablaDatos(String sinDatos, Columna<T>... columnas) {
        this.sinDatos = sinDatos;
        this.columnas = List.of(columnas);
        this.tabla = new JTable(modelo);
        setLayout(vistas);
        setOpaque(false);
        configurar();

        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.setPreferredSize(new Dimension(200, 140));
        mensaje.setHorizontalAlignment(SwingConstants.CENTER);
        add(mensaje, MENSAJE);
        add(desplazamiento, DATOS);
    }

    public void mostrar(List<T> nuevos) {
        elementos = List.copyOf(nuevos);
        modelo.fireTableDataChanged();
        mensaje.setText(sinDatos);
        vistas.show(this, elementos.isEmpty() ? MENSAJE : DATOS);
        alSeleccionar.run();
    }

    public void fallar() {
        mostrar(List.of());
        mensaje.setText("No se pudieron cargar los datos.");
    }

    public Optional<T> seleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? Optional.empty() : Optional.of(elementos.get(tabla.convertRowIndexToModel(fila)));
    }

    public void limpiarSeleccion() {
        tabla.clearSelection();
    }

    public void alSeleccionar(Runnable accion) {
        alSeleccionar = accion;
        accion.run();
    }

    public void alActivar(Consumer<T> accion) {
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && tabla.rowAtPoint(event.getPoint()) >= 0) {
                    seleccionado().ifPresent(accion);
                }
            }
        });
        tabla.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "activar");
        tabla.getActionMap().put("activar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                seleccionado().ifPresent(accion);
            }
        });
    }

    private void configurar() {
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.setFillsViewportHeight(true);
        tabla.setShowVerticalLines(false);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                alSeleccionar.run();
            }
        });
        for (int i = 0; i < columnas.size(); i++) {
            Columna<T> definicion = columnas.get(i);
            TableColumn columna = tabla.getColumnModel().getColumn(i);
            columna.setPreferredWidth(definicion.ancho());
            int alineacion = Number.class.isAssignableFrom(definicion.tipo())
                    ? SwingConstants.RIGHT : SwingConstants.LEFT;
            columna.setCellRenderer(definicion.tipo() == Etiqueta.class
                    ? new CeldaEtiqueta() : new CeldaTexto(alineacion));
            columna.setHeaderRenderer(encabezado(alineacion));
        }
    }

    private static TableCellRenderer encabezado(int alineacion) {
        return (tabla, valor, seleccionada, foco, fila, columna) -> {
            Component celda = tabla.getTableHeader().getDefaultRenderer()
                    .getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
            if (celda instanceof JLabel texto) {
                texto.setHorizontalAlignment(alineacion);
                texto.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            }
            return celda;
        };
    }

    private static final class CeldaTexto extends DefaultTableCellRenderer {

        private CeldaTexto(int alineacion) {
            setHorizontalAlignment(alineacion);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila, columna);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            setToolTipText(valor instanceof String texto && !texto.isBlank() ? texto : null);
            return this;
        }

        @Override
        protected void setValue(Object valor) {
            if (valor instanceof BigDecimal monto) {
                setText(Formatos.importe(monto));
            } else if (valor instanceof LocalDateTime momento) {
                setText(Formatos.fecha(momento));
            } else {
                super.setValue(valor);
            }
        }
    }

    private static final class CeldaEtiqueta implements TableCellRenderer {

        private final JPanel panel = new JPanel(new GridBagLayout());
        private final Insignia insignia = new Insignia();

        private CeldaEtiqueta() {
            GridBagConstraints posicion = new GridBagConstraints();
            posicion.anchor = GridBagConstraints.WEST;
            posicion.weightx = 1;
            posicion.insets = new Insets(0, 8, 0, 8);
            panel.add(insignia, posicion);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            panel.setBackground(seleccionada ? tabla.getSelectionBackground() : tabla.getBackground());
            insignia.mostrar((Etiqueta) valor);
            return panel;
        }
    }

    private final class Modelo extends AbstractTableModel {

        @Override
        public int getRowCount() {
            return elementos == null ? 0 : elementos.size();
        }

        @Override
        public int getColumnCount() {
            return columnas.size();
        }

        @Override
        public String getColumnName(int columna) {
            return columnas.get(columna).titulo();
        }

        @Override
        public Class<?> getColumnClass(int columna) {
            return columnas.get(columna).tipo();
        }

        @Override
        public Object getValueAt(int fila, int columna) {
            return columnas.get(columna).valor().apply(elementos.get(fila));
        }
    }
}
