package es.uah.oleum.controller;

import es.uah.oleum.dao.CategoriaDAODerby;
import es.uah.oleum.dao.ProductoDAODerby;
import es.uah.oleum.model.Categoria;
import es.uah.oleum.model.CriteriosCatalogo;
import es.uah.oleum.model.OrdenCatalogo;
import es.uah.oleum.model.PaginaProductos;
import es.uah.oleum.service.CatalogoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** GET /productos · Catálogo con búsqueda, filtros, orden y paginación. */
@WebServlet(name = "CatalogoServlet", urlPatterns = "/productos")
public class CatalogoServlet extends HttpServlet {

    private transient CatalogoService catalogo;

    @Override
    public void init() {
        catalogo = new CatalogoService(new ProductoDAODerby(), new CategoriaDAODerby());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 1. Leer y validar lo que pide la URL.
        List<Categoria> categorias = catalogo.categorias();
        List<String> variedades = catalogo.variedades();
        CriteriosCatalogo criterios = LectorCriterios.leer(request.getParameterMap(), categorias, variedades);

        // 2. Pedir los datos al servicio.
        PaginaProductos resultados = catalogo.buscar(criterios);

        // 3. Dejar todo en el request para la JSP.
        EnlacesCatalogo enlaces = new EnlacesCatalogo(request.getContextPath() + "/productos", criterios);
        request.setAttribute("categorias", categorias);
        request.setAttribute("variedades", variedades);
        request.setAttribute("ordenes", OrdenCatalogo.values());
        request.setAttribute("criterios", criterios);
        request.setAttribute("resultados", resultados);
        request.setAttribute("filtrosAplicados", enlaces.quitarFiltros(categorias));
        request.setAttribute("paginas", enlaces.paginas(resultados.getTotalPaginas()));
        request.getRequestDispatcher("/WEB-INF/views/catalogo.jsp").forward(request, response);
    }
}
