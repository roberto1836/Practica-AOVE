package es.uah.oleum.model;

import java.util.List;

/** Una página de resultados del catálogo: sus productos y los números que necesita la paginación. */
public class PaginaProductos {

    private final List<Producto> productos;
    private final int pagina;
    private final int totalPaginas;
    private final int total;

    public PaginaProductos(List<Producto> productos, int pagina, int totalPaginas, int total) {
        this.productos = productos;
        this.pagina = pagina;
        this.totalPaginas = totalPaginas;
        this.total = total;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public int getPagina() {
        return pagina;
    }

    public int getTotalPaginas() {
        return totalPaginas;
    }

    public int getTotal() {
        return total;
    }
}
