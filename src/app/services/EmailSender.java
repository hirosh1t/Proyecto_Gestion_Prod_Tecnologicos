package app.services;

public interface EmailSender {
    void enviar(String destinatario, String asunto, String mensaje);
}
