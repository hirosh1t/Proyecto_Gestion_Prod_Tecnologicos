package app;

import java.util.Objects;

public class Cliente {

    private String documento;
    private String nombre;
    private String telefono;

    public Cliente(String documento, String nombre, String telefono) {
        setDocumento(documento);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getDocumento() { return documento; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }

    public void setDocumento(String documento) {
        if (documento == null || documento.isBlank())
            throw new IllegalArgumentException("Documento del cliente vacío");
        this.documento = documento.trim();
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
