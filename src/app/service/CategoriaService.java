package app.service;

import java.util.List;

import app.config.DatabaseConfig;
import app.exception.NotFoundException;
import app.model.CategoriaResumen;
import app.model.Permiso;
import app.model.Sesion;
import app.repository.CategoriaRepository;

public class CategoriaService {

    private static final String DUPLICADA = "Ya existe una categoría con ese nombre";
    private static final int NOMBRE_MINIMO = 2;
    private static final int NOMBRE_MAXIMO = 50;

    private final DatabaseConfig database;
    private final AuthService autenticacion;
    private final CategoriaRepository categorias;

    public CategoriaService(DatabaseConfig database, AuthService autenticacion, CategoriaRepository categorias) {
        this.database = database;
        this.autenticacion = autenticacion;
        this.categorias = categorias;
    }

    public List<CategoriaResumen> listar() {
        return database.transaccion(categorias::listar);
    }

    public void crear(Sesion sesion, String nombre) {
        String categoria = validar(nombre);
        database.transaccion(c -> {
            autenticacion.exigirPermiso(c, sesion, Permiso.GESTIONAR_CATALOGO);
            if (!categorias.insertar(c, categoria))
                throw new IllegalArgumentException(DUPLICADA);
            return null;
        });
    }

    public void renombrar(Sesion sesion, int id, String nombre) {
        String categoria = validar(nombre);
        database.transaccion(c -> {
            autenticacion.exigirPermiso(c, sesion, Permiso.GESTIONAR_CATALOGO);
            if (categorias.buscar(c, id).isEmpty())
                throw new NotFoundException("La categoría no existe");
            if (categorias.existeOtraConNombre(c, categoria, id))
                throw new IllegalArgumentException(DUPLICADA);
            categorias.renombrar(c, id, categoria);
            return null;
        });
    }

    public void eliminar(Sesion sesion, int id) {
        database.transaccion(c -> {
            autenticacion.exigirPermiso(c, sesion, Permiso.GESTIONAR_CATALOGO);
            if (!categorias.eliminarSiEstaLibre(c, id))
                throw new IllegalArgumentException("La categoría no existe o tiene productos asignados");
            return null;
        });
    }

    private static String validar(String nombre) {
        String categoria = nombre == null ? "" : nombre.trim();
        if (categoria.length() < NOMBRE_MINIMO || categoria.length() > NOMBRE_MAXIMO)
            throw new IllegalArgumentException(
                    "La categoría debe tener de " + NOMBRE_MINIMO + " a " + NOMBRE_MAXIMO + " caracteres");
        return categoria;
    }
}
