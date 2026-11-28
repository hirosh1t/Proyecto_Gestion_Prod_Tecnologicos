package app.services;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import app.data.AppConfig;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class SmtpEmailSender implements EmailSender {

    @Override
    public void enviar(String destinatario, String asunto, String mensaje) {
        String host = requerido("SMTP_HOST", "smtp.host");
        String usuario = requerido("SMTP_USER", "smtp.user");
        String password = requerido("SMTP_PASSWORD", "smtp.password");
        String remitente = AppConfig.get("SMTP_FROM", "smtp.from", usuario);
        int puerto = Integer.parseInt(AppConfig.get("SMTP_PORT", "smtp.port", "465"));
        validarDireccion(destinatario);
        validarDireccion(remitente);

        try (SSLSocket socket = (SSLSocket) SSLSocketFactory.getDefault().createSocket()) {
            socket.connect(new InetSocketAddress(host, puerto), 15_000);
            socket.setSoTimeout(15_000);
            socket.startHandshake();
            try (BufferedReader input = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.US_ASCII));
                    BufferedWriter output = new BufferedWriter(new OutputStreamWriter(
                            socket.getOutputStream(), StandardCharsets.UTF_8))) {
            esperar(input, 220);
            comando(output, input, "EHLO localhost", 250);
            comando(output, input, "AUTH LOGIN", 334);
            comando(output, input, Base64.getEncoder().encodeToString(
                    usuario.getBytes(StandardCharsets.UTF_8)), 334);
            comando(output, input, Base64.getEncoder().encodeToString(
                    password.getBytes(StandardCharsets.UTF_8)), 235);
            comando(output, input, "MAIL FROM:<" + remitente + ">", 250);
            comando(output, input, "RCPT TO:<" + destinatario + ">", 250, 251);
            comando(output, input, "DATA", 354);
            String subject = Base64.getEncoder().encodeToString(asunto.getBytes(StandardCharsets.UTF_8));
            output.write("From: <" + remitente + ">\r\n");
            output.write("To: <" + destinatario + ">\r\n");
            output.write("Subject: =?UTF-8?B?" + subject + "?=\r\n");
            output.write("MIME-Version: 1.0\r\n");
            output.write("Content-Type: text/plain; charset=UTF-8\r\n");
            output.write("Content-Transfer-Encoding: base64\r\n\r\n");
            String cuerpo = Base64.getMimeEncoder(76, "\r\n".getBytes(StandardCharsets.US_ASCII))
                    .encodeToString(mensaje.getBytes(StandardCharsets.UTF_8));
            output.write(cuerpo);
            output.write("\r\n");
            output.write(".\r\n");
            output.flush();
            esperar(input, 250);
            comando(output, input, "QUIT", 221);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo enviar el correo. Verifica SMTP_HOST, SMTP_PORT, "
                    + "SMTP_USER y SMTP_PASSWORD.", exception);
        }
    }

    private static void comando(BufferedWriter output, BufferedReader input, String comando, int... esperado)
            throws IOException {
        output.write(comando + "\r\n");
        output.flush();
        int respuesta = esperar(input, esperado);
        if (respuesta < 200) {
            throw new IOException("Respuesta SMTP inesperada: " + respuesta);
        }
    }

    private static int esperar(BufferedReader input, int... esperados) throws IOException {
        String linea;
        int codigo = -1;
        do {
            linea = input.readLine();
            if (linea == null || linea.length() < 3) {
                throw new IOException("El servidor SMTP cerró la conexión inesperadamente.");
            }
            try {
                codigo = Integer.parseInt(linea.substring(0, 3));
            } catch (NumberFormatException exception) {
                throw new IOException("Respuesta SMTP inválida.", exception);
            }
        } while (linea.length() > 3 && linea.charAt(3) == '-');
        for (int permitido : esperados) {
            if (codigo == permitido) {
                return codigo;
            }
        }
        throw new IOException("El servidor SMTP respondió " + codigo + ": "
                + (linea.length() > 4 ? linea.substring(4) : "sin detalle"));
    }

    private static String requerido(String environmentVariable, String property) {
        return AppConfig.getRequired(environmentVariable, property);
    }

    private static void validarDireccion(String direccion) {
        if (direccion == null || !direccion.matches("^[^\\s<>@]+@[^\\s<>@]+\\.[^\\s<>@]+$")) {
            throw new IllegalArgumentException("La dirección de correo configurada o destinataria no es válida.");
        }
    }
}
