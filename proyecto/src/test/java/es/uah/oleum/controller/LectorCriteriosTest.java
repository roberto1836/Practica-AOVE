package es.uah.oleum.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.uah.oleum.model.Categoria;
import es.uah.oleum.model.CriteriosCatalogo;
import es.uah.oleum.model.OrdenCatalogo;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Una URL rara nunca rompe el catálogo. */
class LectorCriteriosTest {

    private static final List<Categoria> CATEGORIAS = List.of(
            new Categoria(1, "Cosecha temprana", "", true),
            new Categoria(2, "Ecológico", "", true));
    private static final List<String> VARIEDADES = List.of("Manzanilla Cacereña", "Royal");

    private static CriteriosCatalogo leer(Map<String, String[]> parametros) {
        return LectorCriterios.leer(parametros, CATEGORIAS, VARIEDADES);
    }

    @Test
    void sinParametrosTodoPorDefecto() {
        CriteriosCatalogo criterios = leer(Map.of());
        assertEquals("", criterios.getQ());
        assertTrue(criterios.getCategorias().isEmpty());
        assertTrue(criterios.getVariedades().isEmpty());
        assertNull(criterios.getMin());
        assertNull(criterios.getMax());
        assertEquals(OrdenCatalogo.RELEVANCIA, criterios.getOrden());
        assertEquals(1, criterios.getPagina());
    }

    @Test
    void categoriasRepetidasInexistentesONoNumericasSeIgnoran() {
        CriteriosCatalogo criterios = leer(Map.of("categoria", new String[] {"2", "2", "99", "abc", "-1"}));
        assertEquals(List.of(2), criterios.getCategorias());
    }

    @Test
    void laVariedadSeReconoceSinTildesNiMayusculas() {
        CriteriosCatalogo criterios = leer(Map.of("variedad", new String[] {"royal", "MANZANILLA CACERENA", "otra"}));
        assertEquals(List.of("Royal", "Manzanilla Cacereña"), criterios.getVariedades());
    }

    @Test
    void preciosNoValidosSeIgnoranYSeAdmiteLaComa() {
        assertNull(leer(Map.of("min", new String[] {"-5"})).getMin());
        assertNull(leer(Map.of("min", new String[] {"barato"})).getMin());
        assertEquals(new BigDecimal("12.50"), leer(Map.of("min", new String[] {"12,50"})).getMin());
    }

    @Test
    void desdeMayorQueHastaDaErrorPeroConservaLosValores() {
        CriteriosCatalogo criterios = leer(Map.of("min", new String[] {"30"}, "max", new String[] {"10"}));
        assertNotNull(criterios.getErrorPrecio());
        assertEquals(new BigDecimal("30"), criterios.getMin());
        assertEquals(new BigDecimal("10"), criterios.getMax());
    }

    @Test
    void ordenDesconocidoYPaginaNoValida() {
        CriteriosCatalogo criterios = leer(Map.of("orden", new String[] {"DROP TABLE"}, "pagina", new String[] {"0"}));
        assertEquals(OrdenCatalogo.RELEVANCIA, criterios.getOrden());
        assertEquals(1, criterios.getPagina());
    }

    @Test
    void unNumeroEnormeNoDaError() {
        assertNull(LectorCriterios.leerEnteroPositivo("99999999999999999999"));
    }
}
