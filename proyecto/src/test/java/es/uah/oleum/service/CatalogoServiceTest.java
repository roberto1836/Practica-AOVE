package es.uah.oleum.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.uah.oleum.BaseDePrueba;
import es.uah.oleum.dao.CategoriaDAODerby;
import es.uah.oleum.dao.ProductoDAODerby;
import es.uah.oleum.model.CriteriosCatalogo;
import es.uah.oleum.model.OrdenCatalogo;
import es.uah.oleum.model.PaginaProductos;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CatalogoServiceTest {

    private final CatalogoService servicio = new CatalogoService(new ProductoDAODerby(), new CategoriaDAODerby());

    @BeforeAll
    static void prepararBase() {
        BaseDePrueba.preparar();
    }

    private PaginaProductos pedir(String q, int pagina) {
        return servicio.buscar(new CriteriosCatalogo(q, List.of(), List.of(), null, null,
                OrdenCatalogo.RELEVANCIA, pagina));
    }

    @Test
    void diecinueveProductosSonTresPaginas() {
        PaginaProductos primera = pedir("", 1);
        assertEquals(19, primera.getTotal());
        assertEquals(3, primera.getTotalPaginas());
        assertEquals(9, primera.getProductos().size());
        assertEquals(1, pedir("", 3).getProductos().size());
    }

    @Test
    void unaPaginaQueNoExisteEnsenaLaUltima() {
        assertEquals(3, pedir("", 99).getPagina());
    }

    @Test
    void sinResultadosHayUnaPaginaVacia() {
        PaginaProductos vacia = pedir("girasol", 1);
        assertEquals(0, vacia.getTotal());
        assertEquals(1, vacia.getTotalPaginas());
        assertTrue(vacia.getProductos().isEmpty());
    }
}
