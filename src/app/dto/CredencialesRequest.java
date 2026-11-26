package app.dto;

public record CredencialesRequest(String correo, String clave) {

    public char[] claveComoArreglo() {
        return clave == null ? new char[0] : clave.toCharArray();
    }
}
