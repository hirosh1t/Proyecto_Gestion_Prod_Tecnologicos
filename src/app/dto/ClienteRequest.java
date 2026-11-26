package app.dto;

import app.model.Cliente;
import app.model.TipoDocumento;

public record ClienteRequest(TipoDocumento tipoDocumento, String documento, String nombre,
        String email, String telefono, String clave) {

    public Cliente comoCliente() {
        Cliente cliente = new Cliente(documento, nombre, telefono);
        cliente.setTipoDocumento(tipoDocumento);
        cliente.setEmail(email);
        return cliente;
    }

    public char[] claveComoArreglo() {
        return clave == null ? new char[0] : clave.toCharArray();
    }
}
