package app.ui.pages.auth;

import app.models.Cliente;
import app.services.ServicioAutenticacion;
import app.ui.components.Botones;
import app.ui.components.CampoFormulario;
import app.ui.components.Icono;

import java.util.Arrays;

final class RegistroVista extends VistaAcceso {

    private final ServicioAutenticacion autenticacion;
    private final CampoFormulario tipo;
    private final CampoFormulario documento;
    private final CampoFormulario nombre;
    private final CampoFormulario correo;
    private final CampoFormulario telefono;
    private final CampoFormulario direccion;
    private final CampoFormulario clave;
    private final CampoFormulario confirmacion;

    static RegistroVista crear(AccesoFrame ventana, ServicioAutenticacion autenticacion) {
        return new RegistroVista(ventana, autenticacion,
                CampoFormulario.lista("Tipo de documento", "DNI", "CE", "Pasaporte", "RUC"),
                CampoFormulario.texto("Número de documento", "Ej. 12345678"),
                CampoFormulario.texto("Nombres y apellidos", "Como figuran en tu documento"),
                CampoFormulario.texto("Correo electrónico", "nombre@dominio.com"),
                CampoFormulario.texto("Teléfono", "Ej. 987 654 321"),
                CampoFormulario.texto("Dirección (opcional)", "Dirección de entrega"),
                CampoFormulario.contrasena("Contraseña (mínimo 10)"),
                CampoFormulario.contrasena("Confirmar contraseña"));
    }

    private RegistroVista(AccesoFrame ventana, ServicioAutenticacion autenticacion, CampoFormulario tipo,
            CampoFormulario documento, CampoFormulario nombre, CampoFormulario correo, CampoFormulario telefono,
            CampoFormulario direccion, CampoFormulario clave, CampoFormulario confirmacion) {
        super(ventana, "Crear cuenta", "Regístrate para comprar y revisar tus pedidos.",
                Botones.primario("Crear cuenta", Icono.REGISTRO),
                tipo, documento, nombre, correo, telefono, direccion, clave, confirmacion);
        this.autenticacion = autenticacion;
        this.tipo = tipo;
        this.documento = documento;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.clave = clave;
        this.confirmacion = confirmacion;
        agregarPar(tipo, documento);
        agregar(nombre, 4);
        agregarPar(correo, telefono);
        agregar(direccion, 4);
        agregarPar(clave, confirmacion);
        agregar(botonPrincipal(), 8);
        agregarEnlaces(enlaceVolver());
    }

    @Override
    protected boolean validar() {
        boolean conDocumento = obligatorio(documento);
        boolean conNombre = obligatorio(nombre);
        boolean conCorreo = correoValido(correo);
        boolean conTelefono = obligatorio(telefono);
        boolean conClave = claveNueva(clave, confirmacion);
        return conDocumento && conNombre && conCorreo && conTelefono && conClave;
    }

    @Override
    protected void enviar() {
        String tipoElegido = tipo.valor();
        String numero = documento.valor();
        String completo = nombre.valor();
        String celular = telefono.valor();
        String cuenta = correo.valor();
        String entrega = direccion.valor();
        char[] escrita = clave.clave();
        enSegundoPlano("Creando cuenta…", () -> {
            try {
                Cliente cliente = new Cliente(numero, tipoElegido, completo, celular, cuenta, entrega);
                autenticacion.registrarCliente(cliente, escrita);
                return confirmar(cliente);
            } finally {
                Arrays.fill(escrita, '\0');
            }
        }, mensaje -> ventana.mostrarIngreso(cuenta, mensaje));
    }

    private String confirmar(Cliente cliente) {
        String mensaje = "Cuenta creada correctamente. Ya puedes iniciar sesión con tu correo.";
        if (!autenticacion.correoConfigurado()) {
            return mensaje;
        }
        try {
            autenticacion.enviarConfirmacionRegistro(cliente.getCorreo(), cliente.getNombre());
            return mensaje;
        } catch (RuntimeException errorCorreo) {
            return mensaje + "\nNo se pudo enviar la confirmación por correo: " + errorCorreo.getMessage();
        }
    }
}
