package es.uah.oleum.model;

/** Las cuatro formas de ordenar el catálogo, con el valor que lleva cada una en la URL (?orden=precio-asc). */
public enum OrdenCatalogo {

    RELEVANCIA("relevancia", "Relevancia"),
    PRECIO_ASC("precio-asc", "Precio: de menor a mayor"),
    PRECIO_DESC("precio-desc", "Precio: de mayor a menor"),
    NOMBRE("nombre", "Nombre (A-Z)");

    private final String parametro;
    private final String etiqueta;

    OrdenCatalogo(String parametro, String etiqueta) {
        this.parametro = parametro;
        this.etiqueta = etiqueta;
    }

    public String getParametro() {
        return parametro;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Un valor desconocido no da error: se ordena por relevancia. */
    public static OrdenCatalogo desdeParametro(String texto) {
        for (OrdenCatalogo orden : values()) {
            if (orden.parametro.equals(texto)) {
                return orden;
            }
        }
        return RELEVANCIA;
    }
}
