package app.models;

import java.util.Objects;

public class Cliente {

    private String documento;
    private String tipoDocumento;
    private String nombre;
    private String telefono;
    private String correo;
    private String direccion;

    public Cliente(String documento, String nombre, String telefono) {
        this(documento, "DNI", nombre, telefono, null, "");
    }

    public Cliente(String documento, String tipoDocumento, String nombre, String telefono,
            String correo, String direccion) {
        setDocumento(documento);
        setTipoDocumento(tipoDocumento);
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
        setDireccion(direccion);
    }

    public String getDocumento() { return documento; }
    public String getTipoDocumento() { return tipoDocumento; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public String getDireccion() { return direccion; }

    public void setDocumento(String documento) {
        if (documento == null || documento.isBlank())
            throw new IllegalArgumentException("Documento del cliente vacío");
        this.documento = documento.trim();
    }

    public void setTipoDocumento(String tipoDocumento) {
        if (tipoDocumento == null || tipoDocumento.isBlank())
            throw new IllegalArgumentException("Tipo de documento vacío");
        this.tipoDocumento = tipoDocumento.trim();
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("Nombre del cliente vacío");
        this.nombre = nombre.trim();
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank())
            throw new IllegalArgumentException("Teléfono del cliente vacío");
        this.telefono = telefono.trim();
    }

    public void setCorreo(String correo) {
        if (correo != null && !correo.isBlank()
                && !correo.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("Correo electrónico inválido");
        this.correo = correo == null || correo.isBlank() ? null : correo.trim().toLowerCase();
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion == null ? "" : direccion.trim();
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
