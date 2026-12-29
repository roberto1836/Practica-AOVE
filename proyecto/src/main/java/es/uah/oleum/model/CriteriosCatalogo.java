package es.uah.oleum.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Lo que el visitante ha pedido en el catálogo: búsqueda, filtros, orden y página.
 * Llega aquí ya validado por LectorCriterios. Un precio null significa «sin límite».
 */
public class CriteriosCatalogo {

    private final String q;
    private final List<Integer> categorias;
    private final List<String> variedades;
    private final BigDecimal min;
    private final BigDecimal max;
    private final OrdenCatalogo orden;
    private final int pagina;

    public CriteriosCatalogo(String q, List<Integer> categorias, List<String> variedades,
            BigDecimal min, BigDecimal max, OrdenCatalogo orden, int pagina) {
        this.q = q;
        this.categorias = List.copyOf(categorias);
        this.variedades = List.copyOf(variedades);
        this.min = min;
        this.max = max;
        this.orden = orden;
        this.pagina = pagina;
    }

    public String getQ() {
        return q;
    }

    public List<Integer> getCategorias() {
        return categorias;
    }

    public List<String> getVariedades() {
        return variedades;
    }

    public BigDecimal getMin() {
        return min;
    }

    public BigDecimal getMax() {
        return max;
    }

    public OrdenCatalogo getOrden() {
        return orden;
    }

    public int getPagina() {
        return pagina;
    }

    /** Con «Desde» mayor que «Hasta» se avisa y no se filtra por precio, pero no se borra lo escrito. */
    public String getErrorPrecio() {
        if (min != null && max != null && min.compareTo(max) > 0) {
            return "El precio «Desde» no puede ser mayor que el precio «Hasta».";
        }
        return null;
    }
}
