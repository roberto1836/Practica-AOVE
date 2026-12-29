package es.uah.oleum.controller;

import es.uah.oleum.dao.CategoriaDAODerby;
import es.uah.oleum.dao.ProductoDAODerby;
import es.uah.oleum.model.Producto;
import es.uah.oleum.service.CatalogoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;

/** GET /productos/{id} · Ficha de un producto, o 404 si no existe o está dado de baja. */
@WebServlet(name = "ProductoServlet", urlPatterns = "/productos/*")
public class ProductoServlet extends HttpServlet {

    private transient CatalogoService catalogo;

    @Override
    public void init() {
        catalogo = new CatalogoService(new ProductoDAODerby(), new CategoriaDAODerby());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // En /productos/3, getPathInfo() devuelve «/3»: lo que va detrás de la ruta del servlet.
        String resto = request.getPathInfo();
        if (resto == null || resto.equals("/")) {
            response.sendRedirect(request.getContextPath() + "/productos");
            return;
        }

        Integer id = LectorCriterios.leerEnteroPositivo(resto.substring(1));
        Optional<Producto> producto = id == null ? Optional.empty() : catalogo.buscarProducto(id);
        if (producto.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            request.getRequestDispatcher("/WEB-INF/views/producto-no-encontrado.jsp").forward(request, response);
            return;
        }

        request.setAttribute("producto", producto.get());
        request.setAttribute("urlCatalogo", urlDeVuelta(request));
        request.getRequestDispatcher("/WEB-INF/views/producto.jsp").forward(request, response);
    }

    // Si se llega desde el catálogo, la miga «Catálogo» vuelve a él con los mismos filtros (VIS-09).
    // De la cabecera Referer solo se aprovechan los parámetros: la ruta la pone siempre la aplicación,
    // así que nadie puede colar un enlace a otra web.
    private static String urlDeVuelta(HttpServletRequest request) {
        String catalogo = request.getContextPath() + "/productos";
        String anterior = request.getHeader("Referer");
        if (anterior == null) {
            return catalogo;
        }
        try {
            URI uri = new URI(anterior);
            boolean vieneDelCatalogo = catalogo.equals(uri.getPath())
                    && request.getServerName().equalsIgnoreCase(uri.getHost());
            return vieneDelCatalogo && uri.getRawQuery() != null ? catalogo + "?" + uri.getRawQuery() : catalogo;
        } catch (URISyntaxException error) {
            return catalogo;
        }
    }
}
