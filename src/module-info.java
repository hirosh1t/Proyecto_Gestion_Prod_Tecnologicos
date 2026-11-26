module proyecto_gestion_productos {
	requires java.sql;
	requires jdk.httpserver;
	requires com.google.gson;

	opens app.dto to com.google.gson;
	opens app.model to com.google.gson;
}
