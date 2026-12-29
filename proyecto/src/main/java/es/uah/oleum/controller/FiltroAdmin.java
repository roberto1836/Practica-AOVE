package es.uah.oleum.controller;

import es.uah.oleum.model.Usuario;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Portero de la zona de administración: cualquier petición a /admin/... pasa antes por aquí, así que una
 * pantalla nueva queda protegida aunque su autor se olvide. Sin sesión se va al login; con otro rol, 403.
 */
@WebFilter(filterName = "FiltroAdmin", urlPatterns = "/admin/*")
public class FiltroAdmin extends HttpFilter {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain cadena)
            throws IOException, ServletException {
        // getSession(false) no crea una sesión nueva a quien no la tiene.
        HttpSession sesion = request.getSession(false);
        Usuario usuario = sesion == null ? null : (Usuario) sesion.getAttribute("usuario");

        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login?volver="
                    + URLEncoder.encode(paginaDeVuelta(request), StandardCharsets.UTF_8));
        } else if (!usuario.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        } else {
            // Tras cerrar sesión, el botón «Atrás» no debe enseñar una copia guardada de estas páginas.
            response.setHeader("Cache-Control", "no-store");
            cadena.doFilter(request, response);
        }
    }

    // Después del login solo se puede volver a una página que se abre con GET, no a un formulario enviado.
    private static String paginaDeVuelta(HttpServletRequest request) {
        if (!"GET".equals(request.getMethod())) {
            return "/";
        }
        return request.getRequestURI().substring(request.getContextPath().length());
    }
}
