package es.uah.oleum.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.uah.oleum.BaseDePrueba;
import es.uah.oleum.config.ConexionBD;
import es.uah.oleum.model.CriteriosCatalogo;
import es.uah.oleum.model.OrdenCatalogo;
import es.uah.oleum.model.Producto;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Consultas reales contra Derby en memoria, con los datos de data.sql. */
class ProductoDAOTest {

    private final ProductoDAO dao = new ProductoDAODerby();

    @BeforeAll
    static void prepararBase() {
        BaseDePrueba.preparar();
    }

    private static CriteriosCatalogo criterios(String q, List<Integer> categorias, List<String> variedades,
            String min, String max, OrdenCatalogo orden) {
        return new CriteriosCatalogo(q, categorias, variedades, min == null ? null : new BigDecimal(min),
                max == null ? null : new BigDecimal(max), orden, 1);
    }

    private static CriteriosCatalogo busqueda(String q) {
        return criterios(q, List.of(), List.of(), null, null, OrdenCatalogo.RELEVANCIA);
    }

    private List<Producto> buscar(CriteriosCatalogo criterios) {
        List<Producto> productos = dao.buscar(criterios, 100, 0);
        assertEquals(dao.contar(criterios), productos.size(), "contar y buscar tienen que coincidir");
        return productos;
    }

    @Test
    void losDadosDeBajaNoSalen() {
        assertEquals(19, buscar(busqueda("")).size());
        assertTrue(dao.buscarEnVenta(20).isEmpty());
    }

    @Test
    void buscaSinTildesNiMayusculasEnLosCuatroCampos() {
        List<Producto> magina = buscar(busqueda("MAGINA"));
        assertEquals(4, magina.size());
        assertTrue(magina.stream().allMatch(producto -> producto.getOrigen().equals("DOP Sierra Mágina")));
        assertEquals(2, buscar(busqueda("cacerena")).size());
        assertFalse(buscar(busqueda("almazara")).isEmpty());
    }

    @Test
    void losComodinesDeLikeYElSqlSonTextoNormal() {
        assertTrue(buscar(busqueda("%")).isEmpty());
        assertTrue(buscar(busqueda("_")).isEmpty());
        assertTrue(buscar(busqueda("' OR '1'='1")).isEmpty());
        assertTrue(buscar(busqueda("'; DROP TABLE producto; --")).isEmpty());
        assertEquals(19, buscar(busqueda("")).size());
    }

    @Test
    void variosFiltrosALaVez() {
        List<Producto> productos = buscar(criterios("", List.of(1, 2), List.of("Picual"), "18.95", "23.40",
                OrdenCatalogo.PRECIO_ASC));
        // Los dos extremos del rango están incluidos (VIS-06).
        assertEquals(List.of(1, 9), productos.stream().map(Producto::getId).toList());
    }

    @Test
    void conErrorDePrecioNoSeFiltraPorPrecio() {
        assertEquals(19, buscar(criterios("", List.of(), List.of(), "50", "10", OrdenCatalogo.RELEVANCIA)).size());
    }

    @Test
    void ordenaPorPrecioEnLosDosSentidos() {
        List<BigDecimal> subiendo = buscar(criterios("", List.of(), List.of(), null, null, OrdenCatalogo.PRECIO_ASC))
                .stream().map(Producto::getPrecio).toList();
        assertEquals(subiendo.stream().sorted().toList(), subiendo);
        List<BigDecimal> bajando = buscar(criterios("", List.of(), List.of(), null, null, OrdenCatalogo.PRECIO_DESC))
                .stream().map(Producto::getPrecio).toList();
        assertEquals(bajando.stream().sorted(Comparator.reverseOrder()).toList(), bajando);
    }

    @Test
    void porRelevanciaLosAgotadosVanAlFinal() {
        List<Producto> productos = buscar(busqueda(""));
        assertFalse(productos.get(17).isDisponible());
        assertFalse(productos.get(18).isDisponible());
        assertTrue(productos.subList(0, 17).stream().allMatch(Producto::isDisponible));
    }

    @Test
    void alBuscarVanPrimeroLosQueLoTienenEnElNombre() {
        // «royal» es variedad de los dos y además está en el nombre de los dos: el agotado va detrás.
        assertEquals(List.of(16, 4), buscar(busqueda("royal")).stream().map(Producto::getId).toList());
        // «tajuelo» solo está en el productor, así que no hay ninguno que adelantar: van por nombre.
        assertEquals(List.of(2), buscar(busqueda("tajuelo")).stream().map(Producto::getId).toList());
    }

    @Test
    void laPaginacionNoRepiteNiPierdeProductos() {
        List<Integer> primera = dao.buscar(busqueda(""), 10, 0).stream().map(Producto::getId).toList();
        List<Integer> segunda = dao.buscar(busqueda(""), 10, 10).stream().map(Producto::getId).toList();
        assertEquals(10, primera.size());
        assertEquals(9, segunda.size());
        assertTrue(primera.stream().noneMatch(segunda::contains));
    }

    @Test
    void unDestacadoConExistenciasPorCategoria() {
        List<Producto> destacados = dao.buscarDestacados();
        assertEquals(List.of(1, 2, 3, 4), destacados.stream().map(Producto::getCategoriaId).toList());
        assertTrue(destacados.stream().allMatch(Producto::isDisponible));
    }

    @Test
    void descontarStockNuncaDejaExistenciasNegativas() throws SQLException {
        try (Connection conexion = ConexionBD.abrir()) {
            conexion.setAutoCommit(false);
            assertTrue(dao.descontarStock(conexion, 9, 9));   // quedaban justo 9
            assertFalse(dao.descontarStock(conexion, 9, 1));  // ya no queda ninguna
            assertFalse(dao.descontarStock(conexion, 20, 1)); // dado de baja
            conexion.rollback();
        }
        assertEquals(9, dao.buscarEnVenta(9).orElseThrow().getStock());
    }
}
