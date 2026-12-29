package es.uah.oleum.controller;

import es.uah.oleum.model.Categoria;
import es.uah.oleum.model.CriteriosCatalogo;
import es.uah.oleum.model.OrdenCatalogo;
import es.uah.oleum.util.Texto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Convierte los parámetros de la URL del catálogo en unos criterios válidos.
 * Una URL rara nunca rompe la página: lo que no se entiende se ignora.
 */
final class LectorCriterios {

    /** Más largo que esto no es una búsqueda, y evita mandar textos enormes a la base de datos. */
    private static final int LONGITUD_MAXIMA_BUSQUEDA = 100;

    private LectorCriterios() {
        // Solo tiene métodos estáticos.
    }

    /** Recibe el mapa de request.getParameterMap(), así se puede probar sin Tomcat. */
    static CriteriosCatalogo leer(Map<String, String[]> parametros, List<Categoria> categorias,
            List<String> variedades) {
        Integer pagina = leerEnteroPositivo(primero(parametros, "pagina"));
        return new CriteriosCatalogo(
                leerBusqueda(primero(parametros, "q")),
                leerCategorias(todos(parametros, "categoria"), categorias),
                leerVariedades(todos(parametros, "variedad"), variedades),
                leerPrecio(primero(parametros, "min")),
                leerPrecio(primero(parametros, "max")),
                OrdenCatalogo.desdeParametro(primero(parametros, "orden")),
                pagina == null ? 1 : pagina);
    }

    /** Devuelve null si el texto no es un entero de 1 en adelante: «0», «-3», «2.5», «abc» o vacío. */
    static Integer leerEnteroPositivo(String texto) {
        // Hasta 9 cifras siempre cabe en un int, así que parseInt no puede fallar.
        if (texto == null || !texto.trim().matches("[0-9]{1,9}")) {
            return null;
        }
        int numero = Integer.parseInt(texto.trim());
        return numero >= 1 ? numero : null;
    }

    private static String leerBusqueda(String texto) {
        if (texto == null) {
            return "";
        }
        String limpio = texto.trim();
        return limpio.length() <= LONGITUD_MAXIMA_BUSQUEDA ? limpio : limpio.substring(0, LONGITUD_MAXIMA_BUSQUEDA);
    }

    // Admite la coma decimal por si alguien escribe la URL a mano. Negativo o no numérico → sin límite.
    private static BigDecimal leerPrecio(String texto) {
        if (texto == null || !texto.trim().matches("[0-9]{1,6}([.,][0-9]{1,2})?")) {
            return null;
        }
        return new BigDecimal(texto.trim().replace(',', '.'));
    }

    // El Set quita las repetidas; solo pasan los ids que existen.
    private static List<Integer> leerCategorias(String[] textos, List<Categoria> categorias) {
        Set<Integer> elegidas = new LinkedHashSet<>();
        for (String texto : textos) {
            Integer id = leerEnteroPositivo(texto);
            if (id != null && categorias.stream().anyMatch(categoria -> categoria.getId() == id)) {
                elegidas.add(id);
            }
        }
        return new ArrayList<>(elegidas);
    }

    // Se compara sin tildes ni mayúsculas, pero se guarda el nombre oficial: «royal» → «Royal».
    private static List<String> leerVariedades(String[] textos, List<String> variedades) {
        Set<String> elegidas = new LinkedHashSet<>();
        for (String texto : textos) {
            String buscada = Texto.normalizar(texto.trim());
            variedades.stream()
                    .filter(variedad -> Texto.normalizar(variedad).equals(buscada))
                    .findFirst()
                    .ifPresent(elegidas::add);
        }
        return new ArrayList<>(elegidas);
    }

    private static String primero(Map<String, String[]> parametros, String nombre) {
        String[] valores = todos(parametros, nombre);
        return valores.length == 0 ? null : valores[0];
    }

    private static String[] todos(Map<String, String[]> parametros, String nombre) {
        return parametros.getOrDefault(nombre, new String[0]);
    }
}
