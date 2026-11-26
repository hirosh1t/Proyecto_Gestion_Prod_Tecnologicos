package app.dto;

import java.util.Set;

import app.model.Permiso;

public record RolRequest(String nombre, Set<Permiso> permisos) {
}
