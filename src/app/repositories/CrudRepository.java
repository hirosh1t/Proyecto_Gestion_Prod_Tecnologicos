package app.repositories;

import java.util.List;
import java.util.Optional;

public interface CrudRepository<T, ID> {
    List<T> listar();
    Optional<T> buscarPorId(ID id);
    void crear(T entidad);
    void actualizar(T entidad);
    void eliminar(ID id);
}
