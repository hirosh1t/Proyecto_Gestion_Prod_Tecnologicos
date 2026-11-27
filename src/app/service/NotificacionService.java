package app.service;

import app.mail.EnviadorCorreo;
import app.model.Cliente;
import app.model.Correo;

public class NotificacionService {

    private final EnviadorCorreo correos;
    private final String urlAplicacion;

    public NotificacionService(EnviadorCorreo correos, String urlAplicacion) {
        this.correos = correos;
        this.urlAplicacion = urlAplicacion;
    }

    public void confirmarRegistro(Cliente cliente) {
        String cuerpo = """
                Hola %s:

                Su cuenta en Gestión Tecnológica fue creada con el correo %s.

                Ya puede iniciar sesión en %s/ingresar
                """.formatted(cliente.getNombre(), cliente.getEmail(), urlAplicacion);
        correos.enviarEnSegundoPlano(new Correo(cliente.getEmail(), "Confirmación de registro", cuerpo));
    }

    public void enviarRecuperacion(String destinatario, String token, int minutosDeVigencia) {
        String cuerpo = """
                Recibimos una solicitud para restablecer su contraseña.

                Abra este enlace para crear una nueva:
                %s/restablecer#%s

                El enlace vence en %d minutos y solo se puede usar una vez.
                Si usted no hizo la solicitud, ignore este mensaje.
                """.formatted(urlAplicacion, token, minutosDeVigencia);
        correos.enviarEnSegundoPlano(new Correo(destinatario, "Restablecer su contraseña", cuerpo));
    }
}
