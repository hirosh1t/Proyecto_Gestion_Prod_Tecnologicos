package app.dto;

import java.util.Set;

import app.model.Permiso;

public record SesionResponse(String correo, String nombre, Set<Permiso> permisos, int articulos) {
}
