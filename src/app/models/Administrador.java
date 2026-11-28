package app.models;

public final class Administrador extends Usuario {

	public Administrador(String nombreUsuario, String nombreCompleto, String passwordHash) {
		super(nombreUsuario, nombreCompleto, passwordHash);
	}

	public Administrador(String nombreUsuario, String nombreCompleto, String passwordHash, String correo) {
		super(nombreUsuario, nombreCompleto, passwordHash, correo);
	}

	@Override
	public String getRol() {
		return "ADMINISTRADOR";
	}

	@Override
	public boolean tienePermiso(Permiso permiso) {
		return true;
	}
}
