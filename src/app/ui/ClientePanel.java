package app.ui;

import app.models.Cliente;
import app.repositories.ClienteRepository;
import app.models.RegistroVenta;
import app.repositories.VentaRepository;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public final class ClientePanel extends JPanel {

    private final ClienteRepository clientes;
    private final VentaRepository ventas;
    private final JComboBox<String> tipoDocumento = new JComboBox<>(
            new String[]{"DNI", "CE", "Pasaporte", "RUC"});
    private final JTextField documento = new JTextField();
    private final JTextField nombre = new JTextField();
    private final JTextField telefono = new JTextField();
    private final JTextField correo = new JTextField();
    private final JTextField direccion = new JTextField();
    private final TablaNoEditable modelo = new TablaNoEditable(
            new Object[]{"Tipo", "Documento", "Nombre", "Correo", "Teléfono", "Dirección"});
    private final JTable tabla = new JTable(modelo);
    private String documentoSeleccionado;

    public ClientePanel(ClienteRepository clientes, VentaRepository ventas) {
        super(new BorderLayout(10, 10));
        this.clientes = clientes;
        this.ventas = ventas;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel formulario = new JPanel(new GridLayout(0, 2, 6, 6));
        formulario.setBorder(BorderFactory.createTitledBorder("Datos del cliente"));
        formulario.add(new JLabel("Tipo de documento"));
        formulario.add(tipoDocumento);
        campo(formulario, "Documento", documento);
        campo(formulario, "Nombre", nombre);
        campo(formulario, "Correo", correo);
        campo(formulario, "Teléfono", telefono);
        campo(formulario, "Dirección", direccion);
        JButton guardar = new JButton("Guardar");
        JButton eliminar = new JButton("Eliminar");
        JButton limpiar = new JButton("Limpiar");
        JButton historial = new JButton("Historial de compras");
        JButton resumenConsumo = new JButton("Resumen de consumo");
        guardar.addActionListener(event -> guardar());
        eliminar.addActionListener(event -> eliminar());
        limpiar.addActionListener(event -> limpiar());
        historial.addActionListener(event -> verHistorial());
        resumenConsumo.addActionListener(event -> verResumenConsumo());
        formulario.add(guardar);
        formulario.add(eliminar);
        formulario.add(historial);
        formulario.add(limpiar);
        formulario.add(resumenConsumo);
        formulario.add(new JLabel());
        add(formulario, BorderLayout.EAST);

        tabla.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                cargarSeleccion();
            }
        });
        refrescar();
    }

    private static void campo(JPanel panel, String etiqueta, JTextField input) {
        panel.add(new JLabel(etiqueta));
        panel.add(input);
    }

    private void refrescar() {
        try {
            modelo.setRowCount(0);
            for (Cliente cliente : clientes.listar()) {
                modelo.addRow(new Object[]{cliente.getTipoDocumento(), cliente.getDocumento(),
                        cliente.getNombre(), cliente.getCorreo(), cliente.getTelefono(), cliente.getDireccion()});
            }
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void cargarSeleccion() {
        int fila = tabla.convertRowIndexToModel(tabla.getSelectedRow());
        documentoSeleccionado = modelo.getValueAt(fila, 1).toString();
        tipoDocumento.setSelectedItem(modelo.getValueAt(fila, 0).toString());
        documento.setText(documentoSeleccionado);
        documento.setEditable(false);
        nombre.setText(modelo.getValueAt(fila, 2).toString());
        correo.setText(modelo.getValueAt(fila, 3) == null ? "" : modelo.getValueAt(fila, 3).toString());
        telefono.setText(modelo.getValueAt(fila, 4).toString());
        direccion.setText(modelo.getValueAt(fila, 5).toString());
    }

    private void guardar() {
        try {
            Cliente cliente = new Cliente(documento.getText(), tipoDocumento.getSelectedItem().toString(),
                    nombre.getText(), telefono.getText(), correo.getText(), direccion.getText());
            if (documentoSeleccionado == null) {
                clientes.crear(cliente);
            } else {
                clientes.actualizar(cliente);
            }
            limpiar();
            refrescar();
            JOptionPane.showMessageDialog(this, "Cliente guardado.");
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void eliminar() {
        if (documentoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un cliente de la lista.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar el cliente seleccionado?",
                "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                clientes.eliminar(documentoSeleccionado);
                limpiar();
                refrescar();
            } catch (RuntimeException exception) {
                mostrarError(exception);
            }
        }
    }

    private void verHistorial() {
        if (documentoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un cliente de la lista.");
            return;
        }
        try {
            StringBuilder texto = new StringBuilder("Compras registradas:\n\n");
            for (RegistroVenta venta : ventas.listarHistorialCliente(documentoSeleccionado)) {
                texto.append(venta.numeroVenta()).append(" | ").append(venta.fecha())
                        .append(" | Total: ").append(venta.total()).append('\n');
            }
            if (texto.toString().endsWith("\n\n")) {
                texto.append("Sin compras registradas.");
            }
            JTextArea area = new JTextArea(texto.toString(), 12, 45);
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    "Historial de " + nombre.getText(), JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void verResumenConsumo() {
        try {
            StringBuilder texto = new StringBuilder("Clientes y consumo acumulado:\n\n");
            for (var resumen : clientes.listarResumenCompras()) {
                texto.append(resumen.cliente().getNombre()).append(" | ")
                        .append(resumen.cantidadCompras()).append(" compras | ")
                        .append(resumen.totalComprado()).append('\n');
            }
            javax.swing.JTextArea area = new javax.swing.JTextArea(texto.toString(), 18, 60);
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    "Resumen de clientes", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException exception) {
            mostrarError(exception);
        }
    }

    private void limpiar() {
        documentoSeleccionado = null;
        tabla.clearSelection();
        documento.setText("");
        documento.setEditable(true);
        nombre.setText("");
        correo.setText("");
        telefono.setText("");
        direccion.setText("");
        tipoDocumento.setSelectedIndex(0);
    }

    private void mostrarError(RuntimeException exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(),
                "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
    }
}
