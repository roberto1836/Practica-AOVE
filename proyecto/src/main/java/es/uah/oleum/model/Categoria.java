package es.uah.oleum.model;

/** Una categoría del catálogo. Equivale a una fila de la tabla categoria. */
public class Categoria {

    private final int id;
    private final String nombre;
    private final String descripcion;
    private final boolean activo;

    public Categoria(int id, String nombre, String descripcion, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activo = activo;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isActivo() {
        return activo;
    }
}
