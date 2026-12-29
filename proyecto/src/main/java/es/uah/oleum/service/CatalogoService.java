package es.uah.oleum.service;

import es.uah.oleum.dao.CategoriaDAO;
import es.uah.oleum.dao.ProductoDAO;
import es.uah.oleum.model.Categoria;
import es.uah.oleum.model.CriteriosCatalogo;
import es.uah.oleum.model.PaginaProductos;
import es.uah.oleum.model.Producto;
import java.util.List;
import java.util.Optional;

/**
 * Reglas del catálogo: cuántos productos caben por página y qué se hace si se pide una página que no existe.
 * No sabe nada de HTTP ni de SQL; recibe los DAO ya hechos.
 */
public class CatalogoService {

    public static final int PRODUCTOS_POR_PAGINA = 9;

    private final ProductoDAO productoDAO;
    private final CategoriaDAO categoriaDAO;

    public CatalogoService(ProductoDAO productoDAO, CategoriaDAO categoriaDAO) {
        this.productoDAO = productoDAO;
        this.categoriaDAO = categoriaDAO;
    }

    /** Si la página pedida se pasa del final, devuelve la última (VIS-08). */
    public PaginaProductos buscar(CriteriosCatalogo criterios) {
        int total = productoDAO.contar(criterios);
        int totalPaginas = Math.max(1, (int) Math.ceil((double) total / PRODUCTOS_POR_PAGINA));
        int pagina = Math.min(criterios.getPagina(), totalPaginas);
        int salto = (pagina - 1) * PRODUCTOS_POR_PAGINA;
        List<Producto> productos = productoDAO.buscar(criterios, PRODUCTOS_POR_PAGINA, salto);
        return new PaginaProductos(productos, pagina, totalPaginas, total);
    }

    public Optional<Producto> buscarProducto(int id) {
        return productoDAO.buscarEnVenta(id);
    }

    public List<Producto> destacados() {
        return productoDAO.buscarDestacados();
    }

    public List<Categoria> categorias() {
        return categoriaDAO.listarActivas();
    }

    public List<String> variedades() {
        return productoDAO.listarVariedades();
    }
}
