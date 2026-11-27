package app.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import app.config.DatabaseConfig;
import app.model.ClienteConsumo;
import app.model.Permiso;
import app.model.Producto;
import app.model.ProductoVendido;
import app.model.ReporteVentas;
import app.model.Sesion;
import app.repository.ProductoRepository;
import app.repository.ReporteRepository;

public class ReporteService {

    @FunctionalInterface
    private interface Consulta<T> {
        T ejecutar(Connection conexion) throws SQLException;
    }

    private final DatabaseConfig database;
    private final AuthService autenticacion;
    private final ReporteRepository reportes;
    private final ProductoRepository productos;

    public ReporteService(DatabaseConfig database, AuthService autenticacion, ReporteRepository reportes,
            ProductoRepository productos) {
        this.database = database;
        this.autenticacion = autenticacion;
        this.reportes = reportes;
        this.productos = productos;
    }

    public ReporteVentas ventas(Sesion sesion, LocalDate desde, LocalDate hasta) {
        return autorizada(sesion, c -> {
            if (desde == null || hasta == null)
                throw new IllegalArgumentException("Indique la fecha inicial y la fecha final");
            if (desde.isAfter(hasta))
                throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final");
            return new ReporteVentas(desde, hasta, reportes.ventas(c, desde, hasta));
        });
    }

    public List<ProductoVendido> masVendidos(Sesion sesion) {
        return autorizada(sesion, reportes::masVendidos);
    }

    public List<ClienteConsumo> clientes(Sesion sesion) {
        return autorizada(sesion, reportes::consumoPorCliente);
    }

    public List<Producto> inventario(Sesion sesion) {
        return autorizada(sesion, productos::listar);
    }

    private <T> T autorizada(Sesion sesion, Consulta<T> consulta) {
        return database.transaccion(c -> {
            autenticacion.exigirPermiso(c, sesion, Permiso.VER_REPORTES);
            return consulta.ejecutar(c);
        });
    }
}
