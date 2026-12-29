package es.uah.oleum.controller;

import es.uah.oleum.dao.CategoriaDAODerby;
import es.uah.oleum.dao.ProductoDAODerby;
import es.uah.oleum.service.CatalogoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** GET / · Portada: un aceite destacado por categoría y accesos al catálogo ya filtrado. */
@WebServlet(name = "InicioServlet", urlPatterns = "")   // "" es justo la raíz de la aplicación
public class InicioServlet extends HttpServlet {

    private transient CatalogoService catalogo;

    @Override
    public void init() {
        catalogo = new CatalogoService(new ProductoDAODerby(), new CategoriaDAODerby());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("destacados", catalogo.destacados());
        request.setAttribute("categorias", catalogo.categorias());
        request.getRequestDispatcher("/WEB-INF/views/inicio.jsp").forward(request, response);
    }
}
