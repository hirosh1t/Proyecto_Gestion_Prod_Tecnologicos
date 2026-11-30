package app.ui.pages.auth;

import app.services.ServicioAutenticacion;
import app.ui.components.Botones;
import app.ui.components.CampoFormulario;
import app.ui.components.Icono;

import java.util.Arrays;

final class AdministradorVista extends VistaAcceso {

    private final ServicioAutenticacion autenticacion;
    private final CampoFormulario nombre;
    private final CampoFormulario usuario;
    private final CampoFormulario correo;
    private final CampoFormulario clave;
    private final CampoFormulario confirmacion;

    static AdministradorVista crear(AccesoFrame ventana, ServicioAutenticacion autenticacion) {
        return new AdministradorVista(ventana, autenticacion,
                CampoFormulario.texto("Nombre completo", "Nombres y apellidos"),
                CampoFormulario.texto("Usuario", "Ej. admin"),
                CampoFormulario.texto("Correo de recuperación", "nombre@dominio.com"),
                CampoFormulario.contrasena("Contraseña (mínimo 10)"),
                CampoFormulario.contrasena("Confirmar contraseña"));
    }

    private AdministradorVista(AccesoFrame ventana, ServicioAutenticacion autenticacion, CampoFormulario nombre,
            CampoFormulario usuario, CampoFormulario correo, CampoFormulario clave, CampoFormulario confirmacion) {
        super(ventana, "Crear administrador", "Primer inicio: crea la cuenta que administrará el sistema.",
                Botones.primario("Crear administrador", Icono.USUARIOS),
                nombre, usuario, correo, clave, confirmacion);
        this.autenticacion = autenticacion;
        this.nombre = nombre;
        this.usuario = usuario;
        this.correo = correo;
        this.clave = clave;
        this.confirmacion = confirmacion;
        agregar(nombre, 4);
        agregarPar(usuario, correo);
        agregarPar(clave, confirmacion);
        agregar(botonPrincipal(), 0);
    }

    @Override
    protected boolean validar() {
        boolean conNombre = obligatorio(nombre);
        boolean conUsuario = obligatorio(usuario);
        boolean conCorreo = correoValido(correo);
        boolean conClave = claveNueva(clave, confirmacion);
        return conNombre && conUsuario && conCorreo && conClave;
    }

    @Override
    protected void enviar() {
        String completo = nombre.valor();
        String cuenta = usuario.valor();
        String recuperacion = correo.valor();
        char[] escrita = clave.clave();
        enSegundoPlano("Creando…", () -> {
            try {
                autenticacion.crearAdministradorInicial(cuenta, completo, recuperacion, escrita);
                return "Administrador creado. Ya puedes iniciar sesión.";
            } finally {
                Arrays.fill(escrita, '\0');
            }
        }, mensaje -> ventana.mostrarIngreso(cuenta, mensaje));
    }
}
