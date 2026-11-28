package app.models;

public final class ClienteUsuario extends Usuario {

    private final String documento;

    public ClienteUsuario(String correo, String nombreCompleto, String passwordHash, String documento) {
        super(correo, nombreCompleto, passwordHash);
        if (documento == null || documento.isBlank()) {
            throw new IllegalArgumentException("El documento del cliente es obligatorio.");
        }
        this.documento = documento.trim();
    }

    public String getDocumento() { return documento; }

    @Override
    public String getRol() { return "CLIENTE"; }

    @Override
    public boolean tienePermiso(Permiso permiso) {
        return permiso == Permiso.CONSULTAR_CATALOGO
                || permiso == Permiso.GESTIONAR_PERFIL
                || permiso == Permiso.CONSULTAR_HISTORIAL
                || permiso == Permiso.REGISTRAR_VENTAS;
    }
}
