package app.ui.pages.compra;

import app.models.DetalleVenta;
import app.models.Venta;
import app.ui.components.Columna;
import app.ui.components.Dialogo;
import app.ui.components.Formatos;
import app.ui.components.Paneles;
import app.ui.components.TablaDatos;
import app.ui.components.Textos;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.math.BigDecimal;

public final class ComprobanteDialogo {

    private ComprobanteDialogo() {
    }

    public static void mostrar(Component origen, String titulo, Venta venta) {
        TablaDatos<DetalleVenta> detalle = new TablaDatos<>("Sin productos.",
                Columna.texto("Producto", 240, linea -> linea.getProducto().getNombre()),
                Columna.entero("Cant.", 55, linea -> (long) linea.getCantidad()),
                Columna.importe("Precio", 80, DetalleVenta::getPrecioUnitario),
                Columna.importe("Subtotal", 90, DetalleVenta::getSubtotal));
        detalle.setPreferredSize(new Dimension(520, 200));
        detalle.mostrar(venta.getDetalles());

        Totales totales = new Totales();
        BigDecimal productos = venta.getTotalPagar().subtract(venta.getCostoEnvio());
        totales.mostrar(productos, venta.getCostoEnvio());

        JPanel datos = Paneles.columna(2,
                Textos.subtitulo(venta.getNumeroVenta() + " · " + Formatos.fecha(venta.getFecha())),
                Textos.secundario("Cliente: " + venta.getCliente().getNombre()),
                Textos.secundario("Dirección: " + venta.getDireccionEnvio()));
        JPanel contenido = Paneles.transparente(new BorderLayout(0, 12));
        contenido.add(datos, BorderLayout.NORTH);
        contenido.add(detalle, BorderLayout.CENTER);
        contenido.add(totales, BorderLayout.SOUTH);

        JButton cerrar = new JButton("Cerrar");
        Dialogo dialogo = new Dialogo(origen, titulo, contenido, cerrar);
        cerrar.addActionListener(event -> dialogo.dispose());
        dialogo.getRootPane().setDefaultButton(cerrar);
        dialogo.abrir();
    }
}
