package app.dto;

public record UsuarioRequest(String correo, String clave, String rol) {

    public char[] claveComoArreglo() {
        return clave == null ? new char[0] : clave.toCharArray();
    }
}
