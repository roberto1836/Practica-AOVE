package es.uah.oleum.controller;

import es.uah.oleum.model.Categoria;
import es.uah.oleum.model.CriteriosCatalogo;
import es.uah.oleum.model.Enlace;
import es.uah.oleum.model.OrdenCatalogo;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Prepara los enlaces del catálogo que dependen de lo que ya hay filtrado: los de quitar cada filtro
 * y los de la paginación. Es lo contrario de LectorCriterios: de criterios a URL.
 */
final class EnlacesCatalogo {

    private final String rutaCatalogo;
    private final CriteriosCatalogo criterios;

    /** @param rutaCatalogo la ruta con el context path delante, por ejemplo /oleum/productos */
    EnlacesCatalogo(String rutaCatalogo, CriteriosCatalogo criterios) {
        this.rutaCatalogo = rutaCatalogo;
        this.criterios = criterios;
    }

    /** Un enlace por filtro aplicado: lleva al mismo catálogo sin ese filtro (VIS-07) y en la página 1. */
    List<Enlace> quitarFiltros(List<Categoria> categorias) {
        List<Enlace> enlaces = new ArrayList<>();
        if (!criterios.getQ().isEmpty()) {
            enlaces.add(new Enlace("Búsqueda: «" + criterios.getQ() + "»",
                    url("", criterios.getCategorias(), criterios.getVariedades(),
                            criterios.getMin(), criterios.getMax(), 1)));
        }
        for (Categoria categoria : categorias) {
            if (criterios.getCategorias().contains(categoria.getId())) {
                enlaces.add(new Enlace(categoria.getNombre(),
                        url(criterios.getQ(), sin(criterios.getCategorias(), categoria.getId()),
                                criterios.getVariedades(), criterios.getMin(), criterios.getMax(), 1)));
            }
        }
        for (String variedad : criterios.getVariedades()) {
            enlaces.add(new Enlace(variedad,
                    url(criterios.getQ(), criterios.getCategorias(), sin(criterios.getVariedades(), variedad),
                            criterios.getMin(), criterios.getMax(), 1)));
        }
        // Con error de precio, el precio no se está aplicando, así que no se enseña como filtro.
        if (criterios.getErrorPrecio() == null && criterios.getMin() != null) {
            enlaces.add(new Enlace("Desde " + euros(criterios.getMin()),
                    url(criterios.getQ(), criterios.getCategorias(), criterios.getVariedades(),
                            null, criterios.getMax(), 1)));
        }
        if (criterios.getErrorPrecio() == null && criterios.getMax() != null) {
            enlaces.add(new Enlace("Hasta " + euros(criterios.getMax()),
                    url(criterios.getQ(), criterios.getCategorias(), criterios.getVariedades(),
                            criterios.getMin(), null, 1)));
        }
        return enlaces;
    }

    /** Un enlace por página, conservando todos los filtros (VIS-09). El primero es el de la página 1. */
    List<Enlace> paginas(int totalPaginas) {
        List<Enlace> enlaces = new ArrayList<>();
        for (int numero = 1; numero <= totalPaginas; numero++) {
            enlaces.add(new Enlace(String.valueOf(numero),
                    url(criterios.getQ(), criterios.getCategorias(), criterios.getVariedades(),
                            criterios.getMin(), criterios.getMax(), numero)));
        }
        return enlaces;
    }

    // Lo que tiene su valor por defecto no se escribe, para que las URL sean cortas.
    private String url(String q, List<Integer> categorias, List<String> variedades,
            BigDecimal min, BigDecimal max, int pagina) {
        List<String> partes = new ArrayList<>();
        if (!q.isEmpty()) {
            partes.add(parametro("q", q));
        }
        categorias.forEach(id -> partes.add(parametro("categoria", id)));
        variedades.forEach(variedad -> partes.add(parametro("variedad", variedad)));
        if (min != null) {
            partes.add(parametro("min", min.toPlainString()));
        }
        if (max != null) {
            partes.add(parametro("max", max.toPlainString()));
        }
        if (criterios.getOrden() != OrdenCatalogo.RELEVANCIA) {
            partes.add(parametro("orden", criterios.getOrden().getParametro()));
        }
        if (pagina > 1) {
            partes.add(parametro("pagina", pagina));
        }
        return partes.isEmpty() ? rutaCatalogo : rutaCatalogo + "?" + String.join("&", partes);
    }

    // Sin codificar, un «&» o una «ñ» dentro del valor romperían la URL.
    private static String parametro(String nombre, Object valor) {
        return nombre + "=" + URLEncoder.encode(String.valueOf(valor), StandardCharsets.UTF_8);
    }

    private static <T> List<T> sin(List<T> lista, T elemento) {
        return lista.stream().filter(otro -> !otro.equals(elemento)).toList();
    }

    private static String euros(BigDecimal importe) {
        return NumberFormat.getCurrencyInstance(Locale.of("es", "ES")).format(importe);
    }
}
