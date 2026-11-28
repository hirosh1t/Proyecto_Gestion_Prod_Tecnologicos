package app.models;

public abstract class Usuario implements Autorizable {

	private final String nombreUsuario;
	private final String nombreCompleto;
	private final String passwordHash;
	private final String correo;

	protected Usuario(String nombreUsuario, String nombreCompleto, String passwordHash) {
		this(nombreUsuario, nombreCompleto, passwordHash,
				nombreUsuario != null && nombreUsuario.contains("@") ? nombreUsuario : null);
	}

	protected Usuario(String nombreUsuario, String nombreCompleto, String passwordHash, String correo) {
		if (nombreUsuario == null || nombreUsuario.isBlank() || nombreCompleto == null || nombreCompleto.isBlank()
				|| passwordHash == null || passwordHash.isBlank()) {
			throw new IllegalArgumentException("Los datos del usuario son obligatorios.");
		}
		if (correo != null && !correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
			throw new IllegalArgumentException("Correo electrónico del usuario inválido.");
		}
		this.nombreUsuario = nombreUsuario.trim();
		this.nombreCompleto = nombreCompleto.trim();
		this.passwordHash = passwordHash;
		this.correo = correo == null ? null : correo.trim().toLowerCase();
	}

	public String getNombreUsuario() {
		return nombreUsuario;
	}

	public String getNombreCompleto() {
		return nombreCompleto;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public String getCorreo() {
		return correo;
	}

	public abstract String getRol();
}
