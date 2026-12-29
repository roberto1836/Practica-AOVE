package es.uah.oleum.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import es.uah.oleum.model.Categoria;
import es.uah.oleum.model.CriteriosCatalogo;
import es.uah.oleum.model.Enlace;
import es.uah.oleum.model.OrdenCatalogo;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnlacesCatalogoTest {

    private static final List<Categoria> CATEGORIAS = List.of(new Categoria(1, "Cosecha temprana", "", true));

    @Test
    void cadaEnlaceQuitaSoloSuFiltro() {
        CriteriosCatalogo criterios = new CriteriosCatalogo("a&b", List.of(1), List.of("Manzanilla Cacereña"),
                null, new BigDecimal("20"), OrdenCatalogo.PRECIO_ASC, 3);
        List<String> urls = new EnlacesCatalogo("/oleum/productos", criterios).quitarFiltros(CATEGORIAS)
                .stream().map(Enlace::getUrl).toList();
        String variedad = "variedad=Manzanilla+Cacere%C3%B1a";
        assertEquals(List.of(
                "/oleum/productos?categoria=1&" + variedad + "&max=20&orden=precio-asc",
                "/oleum/productos?q=a%26b&" + variedad + "&max=20&orden=precio-asc",
                "/oleum/productos?q=a%26b&categoria=1&max=20&orden=precio-asc",
                "/oleum/productos?q=a%26b&categoria=1&" + variedad + "&orden=precio-asc"), urls);
    }

    @Test
    void sinFiltrosLaUrlQuedaLimpia() {
        CriteriosCatalogo criterios = new CriteriosCatalogo("", List.of(), List.of(), null, null,
                OrdenCatalogo.RELEVANCIA, 1);
        List<Enlace> paginas = new EnlacesCatalogo("/oleum/productos", criterios).paginas(2);
        assertEquals("/oleum/productos", paginas.get(0).getUrl());
        assertEquals("/oleum/productos?pagina=2", paginas.get(1).getUrl());
    }
}
