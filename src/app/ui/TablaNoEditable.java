package app.ui;

import javax.swing.table.DefaultTableModel;

public final class TablaNoEditable extends DefaultTableModel {

    public TablaNoEditable(Object[] columnas) {
        super(columnas, 0);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
