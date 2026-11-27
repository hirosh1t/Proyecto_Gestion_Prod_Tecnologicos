module proyecto_gestion_productos {
	requires java.sql;
	requires java.desktop;
	requires jdk.httpserver;
	requires com.google.gson;
	requires com.github.librepdf.openpdf;
	requires jakarta.mail;

	opens app.dto to com.google.gson;
	opens app.model to com.google.gson;
}
