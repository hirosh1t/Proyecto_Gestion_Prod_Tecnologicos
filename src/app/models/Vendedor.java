package app.models;

public final class Vendedor extends Usuario {

    public Vendedor(String nombreUsuario, String nombreCompleto, String passwordHash) {
        super(nombreUsuario, nombreCompleto, passwordHash);
    }

    public Vendedor(String nombreUsuario, String nombreCompleto, String passwordHash, String correo) {
        super(nombreUsuario, nombreCompleto, passwordHash, correo);
    }

    @Override
    public String getRol() { return "VENDEDOR"; }

    @Override
    public boolean tienePermiso(Permiso permiso) {
        return permiso == Permiso.GESTIONAR_CLIENTES
                || permiso == Permiso.REGISTRAR_VENTAS
                || permiso == Permiso.CONSULTAR_REPORTES
                || permiso == Permiso.CONSULTAR_CATALOGO;
    }
}
