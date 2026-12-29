package es.uah.oleum.service;

import es.uah.oleum.dao.CategoriaDAO;
import es.uah.oleum.model.Categoria;
import es.uah.oleum.util.Texto;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Reglas de administración de categorías: qué datos valen y que no haya dos con el mismo nombre. */
public class CategoriaService {

    private static final int NOMBRE_MINIMO = 3;
    private static final int NOMBRE_MAXIMO = 60;        // lo que cabe en la columna
    private static final int DESCRIPCION_MINIMA = 10;
    private static final int DESCRIPCION_MAXIMA = 300;  // lo que cabe en la columna

    private final CategoriaDAO categoriaDAO;

    public CategoriaService(CategoriaDAO categoriaDAO) {
        this.categoriaDAO = categoriaDAO;
    }

    public List<Categoria> listarTodas() {
        return categoriaDAO.listarTodas();
    }

    public Optional<Categoria> buscar(int id) {
        return categoriaDAO.buscarPorId(id);
    }

    public Map<Integer, Integer> productosActivosPorCategoria() {
        return categoriaDAO.contarProductosActivos();
    }

    /**
     * Comprueba los datos del formulario antes de guardar.
     *
     * @param id la categoría que se está editando, o null si es nueva
     * @return un mensaje por cada campo con error; vacío si todo está bien
     */
    public Map<String, String> validar(Integer id, String nombre, String descripcion) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (nombre.length() < NOMBRE_MINIMO || nombre.length() > NOMBRE_MAXIMO) {
            errores.put("nombre", "El nombre debe tener entre " + NOMBRE_MINIMO + " y " + NOMBRE_MAXIMO + " caracteres.");
        } else if (nombreRepetido(id, nombre)) {
            errores.put("nombre", "Ya existe una categoría con ese nombre.");
        }
        if (descripcion.length() < DESCRIPCION_MINIMA || descripcion.length() > DESCRIPCION_MAXIMA) {
            errores.put("descripcion", "La descripción debe tener entre " + DESCRIPCION_MINIMA + " y "
                    + DESCRIPCION_MAXIMA + " caracteres.");
        }
        return errores;
    }

    public void crear(String nombre, String descripcion) {
        categoriaDAO.crear(nombre, descripcion);
    }

    public boolean modificar(int id, String nombre, String descripcion) {
        return categoriaDAO.modificar(id, nombre, descripcion);
    }

    public boolean cambiarActivo(int id, boolean activo) {
        return categoriaDAO.cambiarActivo(id, activo);
    }

    // «ecologico» y «Ecológico» son la misma categoría para una persona, así que se comparan normalizados.
    // Al editar no se cuenta a sí misma. El UNIQUE de la tabla queda como última barrera.
    private boolean nombreRepetido(Integer id, String nombre) {
        String buscado = Texto.normalizar(nombre);
        return categoriaDAO.listarTodas().stream()
                .filter(categoria -> id == null || categoria.getId() != id)
                .anyMatch(categoria -> Texto.normalizar(categoria.getNombre()).equals(buscado));
    }
}
