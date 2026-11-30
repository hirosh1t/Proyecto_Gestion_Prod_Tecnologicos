package app.ui.pages.pedidos;

import app.models.RegistroVenta;
import app.repositories.VentaRepository;
import app.ui.components.Botones;
import app.ui.components.Columna;
import app.ui.components.Consulta;
import app.ui.components.Formatos;
import app.ui.components.Icono;
import app.ui.components.Indicador;
import app.ui.components.Notificaciones;
import app.ui.components.Paneles;
import app.ui.components.Refrescable;
import app.ui.components.TablaDatos;
import app.ui.components.Tarjeta;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.List;

public final class PedidosPagina extends JPanel implements Refrescable {

    private final VentaRepository ventas;
    private final String documento;
    private final Consulta consulta = new Consulta();
    private final Indicador cantidad = new Indicador("Pedidos realizados");
    private final Indicador total = new Indicador("Total comprado");
    private final TablaDatos<RegistroVenta> tabla = new TablaDatos<>("Todavía no tienes pedidos.",
            Columna.texto("Número", 140, RegistroVenta::numeroVenta),
            Columna.fecha("Fecha", 200, RegistroVenta::fecha),
            Columna.importe("Total", 120, RegistroVenta::total));

    public PedidosPagina(VentaRepository ventas, String documento) {
        super(new BorderLayout(0, 12));
        this.ventas = ventas;
        this.documento = documento;

        JPanel indicadores = Paneles.transparente(new GridLayout(1, 2, 12, 0));
        indicadores.add(cantidad);
        indicadores.add(total);
        add(indicadores, BorderLayout.NORTH);
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.add(tabla);
        add(tarjeta, BorderLayout.CENTER);
        JButton actualizar = Botones.secundario("Actualizar", Icono.ACTUALIZAR);
        actualizar.addActionListener(event -> refrescar());
        add(Paneles.extremos(null, actualizar), BorderLayout.SOUTH);
        refrescar();
    }

    @Override
    public void refrescar() {
        consulta.solicitar(() -> ventas.listarHistorialCliente(documento), this::mostrar, error -> {
            tabla.fallar();
            Notificaciones.error(this, error.getMessage());
        });
    }

    private void mostrar(List<RegistroVenta> pedidos) {
        tabla.mostrar(pedidos);
        cantidad.mostrar(Integer.toString(pedidos.size()));
        total.mostrar(Formatos.importe(pedidos.stream().map(RegistroVenta::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add)));
    }
}
