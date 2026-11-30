package app.ui.pages.auth;

import app.services.ServicioAutenticacion;
import app.ui.components.Botones;
import app.ui.components.CampoFormulario;
import app.ui.components.Icono;

final class RecuperacionVista extends VistaAcceso {

    private final ServicioAutenticacion autenticacion;
    private final CampoFormulario correo;

    static RecuperacionVista crear(AccesoFrame ventana, ServicioAutenticacion autenticacion) {
        return new RecuperacionVista(ventana, autenticacion,
                CampoFormulario.texto("Correo de la cuenta", "nombre@dominio.com"));
    }

    private RecuperacionVista(AccesoFrame ventana, ServicioAutenticacion autenticacion, CampoFormulario correo) {
        super(ventana, "Recuperar contraseña", "Te enviaremos un código válido por 30 minutos.",
                Botones.primario("Enviar código", Icono.CORREO), correo);
        this.autenticacion = autenticacion;
        this.correo = correo;
        agregar(correo, 4);
        agregar(botonPrincipal(), 8);
        agregarEnlaces(Botones.enlace("Ya tengo un código", () -> ventana.mostrarRestablecimiento(null)));
        agregarEnlaces(enlaceVolver());
    }

    @Override
    protected boolean validar() {
        return obligatorio(correo);
    }

    @Override
    protected void enviar() {
        String cuenta = correo.valor();
        enSegundoPlano("Enviando…", () -> autenticacion.solicitarRecuperacion(cuenta),
                ventana::mostrarRestablecimiento);
    }
}
