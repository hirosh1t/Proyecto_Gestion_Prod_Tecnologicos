package app.ui.pages.clientes;

import app.models.Cliente;
import app.models.RegistroVenta;
import app.models.ResumenCliente;
import app.repositories.ClienteRepository;
import app.repositories.VentaRepository;
import app.ui.components.Columna;
import app.ui.components.Dialogo;
import app.ui.components.Formatos;
import app.ui.components.Notificaciones;
import app.ui.components.Paneles;
import app.ui.components.TablaDatos;
import app.ui.components.Tarea;
import app.ui.components.Textos;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.math.BigDecimal;

final class ConsumoDialogos {

    private ConsumoDialogos() {
    }

    static void historial(Component origen, VentaRepository ventas, Cliente cliente) {
        Tarea.ejecutar(() -> ventas.listarHistorialCliente(cliente.getDocumento()), historial -> {
            TablaDatos<RegistroVenta> tabla = new TablaDatos<>("Sin compras registradas.",
                    Columna.texto("Número", 110, RegistroVenta::numeroVenta),
                    Columna.fecha("Fecha", 170, RegistroVenta::fecha),
                    Columna.importe("Total", 100, RegistroVenta::total));
            tabla.mostrar(historial);
            BigDecimal total = historial.stream().map(RegistroVenta::total)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            mostrar(origen, "Historial de compras", cliente.getNombre(),
                    historial.size() + " compras · Total " + Formatos.importe(total), tabla);
        }, error -> Notificaciones.error(origen, error.getMessage()));
    }

    static void resumen(Component origen, ClienteRepository clientes) {
        Tarea.ejecutar(clientes::listarResumenCompras, resumen -> {
            TablaDatos<ResumenCliente> tabla = new TablaDatos<>("No hay clientes registrados.",
                    Columna.texto("Cliente", 240, fila -> fila.cliente().getNombre()),
                    Columna.entero("Compras", 80, ResumenCliente::cantidadCompras),
                    Columna.importe("Total comprado", 130, ResumenCliente::totalComprado));
            tabla.mostrar(resumen);
            mostrar(origen, "Resumen de consumo", "Clientes y consumo acumulado",
                    resumen.size() + " clientes", tabla);
        }, error -> Notificaciones.error(origen, error.getMessage()));
    }

    private static void mostrar(Component origen, String titulo, String encabezado, String detalle,
            TablaDatos<?> tabla) {
        tabla.setPreferredSize(new Dimension(500, 280));
        JPanel contenido = Paneles.transparente(new BorderLayout(0, 12));
        contenido.add(Paneles.columna(2, Textos.subtitulo(encabezado), Textos.secundario(detalle)),
                BorderLayout.NORTH);
        contenido.add(tabla, BorderLayout.CENTER);
        JButton cerrar = new JButton("Cerrar");
        Dialogo dialogo = new Dialogo(origen, titulo, contenido, cerrar);
        cerrar.addActionListener(event -> dialogo.dispose());
        dialogo.getRootPane().setDefaultButton(cerrar);
        dialogo.abrir();
    }
}
