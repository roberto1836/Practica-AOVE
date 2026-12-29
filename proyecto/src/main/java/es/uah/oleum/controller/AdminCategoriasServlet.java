package es.uah.oleum.controller;

import es.uah.oleum.dao.CategoriaDAODerby;
import es.uah.oleum.model.Categoria;
import es.uah.oleum.service.CategoriaService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;

/**
 * Administración de categorías. FiltroAdmin ya ha comprobado que quien llega aquí es administrador.
 *
 *   GET  /admin/categorias               listado
 *   GET  /admin/categorias/nueva         formulario vacío
 *   GET  /admin/categorias/{id}          formulario con sus datos
 *   POST /admin/categorias               crear
 *   POST /admin/categorias/{id}          modificar
 *   POST /admin/categorias/{id}/estado   dar de baja o de alta (activo=true|false)
 */
@WebServlet(name = "AdminCategoriasServlet", urlPatterns = {"/admin/categorias", "/admin/categorias/*"})
public class AdminCategoriasServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String RUTA = "/admin/categorias";

    private transient CategoriaService categorias;

    @Override
    public void init() {
        categorias = new CategoriaService(new CategoriaDAODerby());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String[] partes = partesDeLaRuta(request);
        if (partes.length == 0) {
            mostrarListado(request, response);
        } else if (partes.length == 1 && partes[0].equals("nueva")) {
            mostrarFormulario(request, response, null, "", "", Map.of());
        } else if (partes.length == 1) {
            Optional<Categoria> categoria = buscar(partes[0]);
            if (categoria.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            mostrarFormulario(request, response, categoria.get().getId(), categoria.get().getNombre(),
                    categoria.get().getDescripcion(), Map.of());
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String[] partes = partesDeLaRuta(request);
        if (partes.length == 0) {
            guardar(request, response, null);
            return;
        }
        Optional<Categoria> categoria = buscar(partes[0]);
        if (categoria.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        } else if (partes.length == 1) {
            guardar(request, response, categoria.get().getId());
        } else if (partes.length == 2 && partes[1].equals("estado")) {
            cambiarEstado(request, response, categoria.get());
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // --- Acciones ---

    private void mostrarListado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("categorias", categorias.listarTodas());
        request.setAttribute("productosActivos", categorias.productosActivosPorCategoria());
        request.getRequestDispatcher("/WEB-INF/views/admin/categorias.jsp").forward(request, response);
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, Integer id,
            String nombre, String descripcion, Map<String, String> errores) throws ServletException, IOException {
        request.setAttribute("id", id);
        request.setAttribute("nombre", nombre);
        request.setAttribute("descripcion", descripcion);
        request.setAttribute("errores", errores);
        request.getRequestDispatcher("/WEB-INF/views/admin/categoria-form.jsp").forward(request, response);
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response, Integer id)
            throws ServletException, IOException {
        String nombre = texto(request, "nombre");
        String descripcion = texto(request, "descripcion");
        Map<String, String> errores = categorias.validar(id, nombre, descripcion);
        if (!errores.isEmpty()) {
            // Se vuelve a enseñar el formulario con lo que había escrito y los mensajes junto a cada campo.
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mostrarFormulario(request, response, id, nombre, descripcion, errores);
            return;
        }
        if (id == null) {
            categorias.crear(nombre, descripcion);
            volverAlListado(request, response, "Categoría «" + nombre + "» creada.");
        } else {
            categorias.modificar(id, nombre, descripcion);
            volverAlListado(request, response, "Categoría «" + nombre + "» actualizada.");
        }
    }

    private void cambiarEstado(HttpServletRequest request, HttpServletResponse response, Categoria categoria)
            throws IOException {
        String activo = request.getParameter("activo");
        if (!"true".equals(activo) && !"false".equals(activo)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        categorias.cambiarActivo(categoria.getId(), Boolean.parseBoolean(activo));
        volverAlListado(request, response, Boolean.parseBoolean(activo)
                ? "Categoría «" + categoria.getNombre() + "» dada de alta: sus productos vuelven a la tienda."
                : "Categoría «" + categoria.getNombre() + "» dada de baja: sus productos dejan de verse en la tienda.");
    }

    // Post/Redirect/Get: así, recargar la página no repite el cambio. El aviso viaja en la sesión porque
    // los atributos del request se pierden al redirigir.
    private void volverAlListado(HttpServletRequest request, HttpServletResponse response, String aviso)
            throws IOException {
        request.getSession().setAttribute("avisoAdmin", aviso);
        response.sendRedirect(request.getContextPath() + RUTA);
    }

    // --- Lectura de la petición ---

    // /admin/categorias → []   ·   /admin/categorias/3/estado → ["3", "estado"]
    private static String[] partesDeLaRuta(HttpServletRequest request) {
        String resto = request.getPathInfo();
        return resto == null || resto.equals("/") ? new String[0] : resto.substring(1).split("/", -1);
    }

    private Optional<Categoria> buscar(String texto) {
        Integer id = LectorCriterios.leerEnteroPositivo(texto);
        return id == null ? Optional.empty() : categorias.buscar(id);
    }

    private static String texto(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }
}
