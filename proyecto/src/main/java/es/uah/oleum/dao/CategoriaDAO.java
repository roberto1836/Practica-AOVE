package es.uah.oleum.dao;

import es.uah.oleum.model.Categoria;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Acceso a la tabla categoria. */
public interface CategoriaDAO {

    /** Las que se enseñan en la tienda, sin las dadas de baja. */
    List<Categoria> listarActivas();

    /** Todas, también las dadas de baja. Para administración. */
    List<Categoria> listarTodas();

    Optional<Categoria> buscarPorId(int id);

    /** Cuántos productos activos tiene cada categoría: id de la categoría → cantidad. Sin productos, no aparece. */
    Map<Integer, Integer> contarProductosActivos();

    void crear(String nombre, String descripcion);

    /** @return false si no existe ninguna categoría con ese id */
    boolean modificar(int id, String nombre, String descripcion);

    /** Baja lógica (activo = false) o alta de nuevo. @return false si no existe ninguna categoría con ese id */
    boolean cambiarActivo(int id, boolean activo);
}
