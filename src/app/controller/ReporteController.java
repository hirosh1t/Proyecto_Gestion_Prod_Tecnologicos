package app.controller;

import app.dto.ReporteVentasResponse;
import app.exception.NotFoundException;
import app.export.Formato;
import app.export.Tabla;
import app.export.Tablas;
import app.model.ReporteVentas;
import app.model.Sesion;
import app.service.AuthService;
import app.service.ReporteService;
import app.web.Archivo;
import app.web.Request;
import app.web.Response;
import app.web.Router;

public class ReporteController {

    private final AuthService auth;
    private final ReporteService reportes;

    public ReporteController(AuthService auth, ReporteService reportes) {
        this.auth = auth;
        this.reportes = reportes;
    }

    public void registrarRutas(Router router) {
        router.get("/api/reportes/ventas", this::ventas);
        router.get("/api/reportes/productos", this::masVendidos);
        router.get("/api/reportes/clientes", this::clientes);
        router.get("/api/exportaciones/{reporte}", this::exportar);
    }

    private Response ventas(Request request) {
        return Response.ok(ReporteVentasResponse.desde(ventasDelPeriodo(sesion(request), request)));
    }

    private Response masVendidos(Request request) {
        return Response.ok(reportes.masVendidos(sesion(request)));
    }

    private Response clientes(Request request) {
        return Response.ok(reportes.clientes(sesion(request)));
    }

    private Response exportar(Request request) {
        Sesion sesion = sesion(request);
        Formato formato = Formato.desde(request.consulta("formato"));
        Tabla tabla = switch (request.parametro("reporte")) {
            case "ventas" -> Tablas.ventas(ventasDelPeriodo(sesion, request));
            case "productos" -> Tablas.masVendidos(reportes.masVendidos(sesion));
            case "clientes" -> Tablas.clientes(reportes.clientes(sesion));
            case "inventario" -> Tablas.inventario(reportes.inventario(sesion));
            default -> throw new NotFoundException("El reporte no existe");
        };
        return Response.ok(new Archivo(formato.nombreDe(tabla), formato.tipo(), formato.generar(tabla)));
    }

    private ReporteVentas ventasDelPeriodo(Sesion sesion, Request request) {
        return reportes.ventas(sesion, request.consultaFecha("desde"), request.consultaFecha("hasta"));
    }

    private Sesion sesion(Request request) {
        return auth.exigirSesion(request.sesionId());
    }
}
