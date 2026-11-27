package app.dto;

public record RestablecerRequest(String token, String clave) {

    public char[] claveComoArreglo() {
        return clave == null ? new char[0] : clave.toCharArray();
    }
}
