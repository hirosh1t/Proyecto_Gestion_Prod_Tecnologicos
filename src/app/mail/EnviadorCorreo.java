package app.mail;

import java.lang.System.Logger.Level;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.config.MailConfig;
import app.model.Correo;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class EnviadorCorreo {

    private static final System.Logger LOG = System.getLogger(EnviadorCorreo.class.getName());
    private static final String ESPERA_MAXIMA = "10000";
    private static final String CODIFICACION = StandardCharsets.UTF_8.name();

    private final String remitente;
    private final Session conexion;
    private final ExecutorService envios = Executors.newVirtualThreadPerTaskExecutor();

    public EnviadorCorreo(MailConfig configuracion) {
        Properties propiedades = new Properties();
        propiedades.setProperty("mail.smtp.host", configuracion.servidor());
        propiedades.setProperty("mail.smtp.port", String.valueOf(configuracion.puerto()));
        propiedades.setProperty("mail.smtp.connectiontimeout", ESPERA_MAXIMA);
        propiedades.setProperty("mail.smtp.timeout", ESPERA_MAXIMA);
        propiedades.setProperty("mail.smtp.writetimeout", ESPERA_MAXIMA);
        this.remitente = configuracion.remitente();
        this.conexion = Session.getInstance(propiedades);
    }

    public void enviarEnSegundoPlano(Correo correo) {
        envios.execute(() -> enviar(correo));
    }

    private void enviar(Correo correo) {
        try {
            MimeMessage mensaje = new MimeMessage(conexion);
            mensaje.setFrom(new InternetAddress(remitente));
            mensaje.setRecipient(Message.RecipientType.TO, new InternetAddress(correo.destinatario()));
            mensaje.setSubject(correo.asunto(), CODIFICACION);
            mensaje.setText(correo.cuerpo(), CODIFICACION);
            Transport.send(mensaje);
        } catch (MessagingException e) {
            LOG.log(Level.WARNING, "No se pudo enviar el correo «" + correo.asunto() + "»", e);
        }
    }
}
