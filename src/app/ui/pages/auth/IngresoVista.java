package app.ui.pages.auth;

import app.services.ServicioAutenticacion;
import app.ui.components.Botones;
import app.ui.components.CampoFormulario;
import app.ui.components.Icono;
import app.ui.components.Textos;

import javax.swing.JButton;
import javax.swing.JSeparator;
import java.util.Arrays;

final class IngresoVista extends VistaAcceso {

    private final ServicioAutenticacion autenticacion;
    private final CampoFormulario usuario;
    private final CampoFormulario clave;

    static IngresoVista crear(AccesoFrame ventana, ServicioAutenticacion autenticacion) {
        return new IngresoVista(ventana, autenticacion,
                CampoFormulario.texto("Usuario o correo", "Tu usuario o correo"),
                CampoFormulario.contrasena("Contraseña"));
    }

    private IngresoVista(AccesoFrame ventana, ServicioAutenticacion autenticacion, CampoFormulario usuario,
            CampoFormulario clave) {
        super(ventana, "Iniciar sesión", "Ingresa con tu cuenta para continuar.",
                Botones.primario("Iniciar sesión", Icono.INGRESAR), usuario, clave);
        this.autenticacion = autenticacion;
        this.usuario = usuario;
        this.clave = clave;
        agregar(usuario, 4);
        agregar(clave, 4);
        agregar(botonPrincipal(), 8);
        agregarEnlaces(Botones.enlace("¿Olvidaste tu contraseña?", ventana::mostrarRecuperacion));
        agregarEnlaces(Textos.secundario("¿No tienes cuenta?"),
                Botones.enlace("Crear cuenta cliente", ventana::mostrarRegistro));
        agregar(new JSeparator(), 12);
        JButton catalogo = Botones.secundario("Ver catálogo público", Icono.CATALOGO);
        catalogo.addActionListener(event -> ventana.abrirCatalogo());
        agregar(catalogo, 0);
    }

    void entrarCon(String cuenta, String mensaje) {
        preparar();
        usuario.escribir(cuenta);
        aviso.exito(mensaje);
    }

    @Override
    void enfocar() {
        (usuario.valor().isEmpty() ? usuario : clave).enfocar();
    }

    @Override
    protected boolean validar() {
        boolean conUsuario = obligatorio(usuario);
        char[] escrita = clave.clave();
        boolean conClave = clave.exigir(escrita.length > 0, "Completa este campo.");
        Arrays.fill(escrita, '\0');
        return conUsuario && conClave;
    }

    @Override
    protected void enviar() {
        String cuenta = usuario.valor();
        char[] escrita = clave.clave();
        enSegundoPlano("Ingresando…", () -> {
            try {
                return autenticacion.autenticar(cuenta, escrita);
            } finally {
                Arrays.fill(escrita, '\0');
            }
        }, resultado -> {
            if (resultado.isPresent()) {
                ventana.ingresar(resultado.get());
                return;
            }
            clave.vaciar();
            clave.enfocar();
            aviso.error("Usuario o contraseña incorrectos.");
        });
    }
}
