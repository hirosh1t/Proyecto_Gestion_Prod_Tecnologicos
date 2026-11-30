package app.ui.pages.auth;

import app.services.ServicioAutenticacion;
import app.ui.components.Botones;
import app.ui.components.CampoFormulario;
import app.ui.components.Icono;

import java.util.Arrays;

final class RestablecerVista extends VistaAcceso {

    private final ServicioAutenticacion autenticacion;
    private final CampoFormulario codigo;
    private final CampoFormulario clave;
    private final CampoFormulario confirmacion;

    static RestablecerVista crear(AccesoFrame ventana, ServicioAutenticacion autenticacion) {
        return new RestablecerVista(ventana, autenticacion,
                CampoFormulario.texto("Código recibido por correo", "Pega aquí el código"),
                CampoFormulario.contrasena("Nueva contraseña (mínimo 10)"),
                CampoFormulario.contrasena("Confirmar contraseña"));
    }

    private RestablecerVista(AccesoFrame ventana, ServicioAutenticacion autenticacion, CampoFormulario codigo,
            CampoFormulario clave, CampoFormulario confirmacion) {
        super(ventana, "Nueva contraseña", "Escribe el código y tu nueva contraseña.",
                Botones.primario("Guardar contraseña", Icono.CANDADO), codigo, clave, confirmacion);
        this.autenticacion = autenticacion;
        this.codigo = codigo;
        this.clave = clave;
        this.confirmacion = confirmacion;
        agregar(codigo, 4);
        agregar(clave, 4);
        agregar(confirmacion, 4);
        agregar(botonPrincipal(), 8);
        agregarEnlaces(enlaceVolver());
    }

    void abrir(String mensaje) {
        preparar();
        if (mensaje != null) {
            aviso.informacion(mensaje);
        }
    }

    @Override
    protected boolean validar() {
        boolean conCodigo = obligatorio(codigo);
        boolean conClave = claveNueva(clave, confirmacion);
        return conCodigo && conClave;
    }

    @Override
    protected void enviar() {
        String recibido = codigo.valor();
        char[] escrita = clave.clave();
        enSegundoPlano("Guardando…", () -> {
            try {
                autenticacion.restablecerPassword(recibido, escrita);
                return "La contraseña se actualizó correctamente.";
            } finally {
                Arrays.fill(escrita, '\0');
            }
        }, mensaje -> ventana.mostrarIngreso("", mensaje));
    }
}
