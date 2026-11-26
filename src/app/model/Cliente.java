package app.model;

import java.util.Objects;

public class Cliente {

    private String documento;
    private TipoDocumento tipoDocumento;
    private String nombre;
    private String email;
    private String telefono;
    private String direccion;

    public Cliente(String documento, String nombre, String telefono) {
        setDocumento(documento);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getDocumento() { return documento; }
    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public String getDireccion() { return direccion; }

    public void setDocumento(String documento) {
        if (documento == null || documento.isBlank())
            throw new IllegalArgumentException("Documento del cliente vacío");
        this.documento = documento.trim();
    }

    public void setTipoDocumento(TipoDocumento tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("Nombre del cliente vacío");
        this.nombre = nombre.trim();
    }

    public void setEmail(String email) {
        this.email = email == null || email.isBlank() ? null : Usuario.normalizarCorreo(email);
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank())
            throw new IllegalArgumentException("Teléfono del cliente vacío");
        this.telefono = telefono.trim();
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion == null || direccion.isBlank() ? null : direccion.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente)) return false;
        return documento.equals(((Cliente) o).documento);
    }

    @Override
    public int hashCode() {
        return Objects.hash(documento);
    }

    @Override
    public String toString() {
        return "Cliente{documento='" + documento + "', nombre='" + nombre
                + "', telefono='" + telefono + "'}";
    }
}
