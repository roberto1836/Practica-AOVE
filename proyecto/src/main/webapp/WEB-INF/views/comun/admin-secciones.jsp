<%-- Menú de administración y aviso de la última acción. Parámetro: actual (productos, categorias o pedidos).
     El aviso lo deja un servlet en la sesión con el nombre «avisoAdmin»; se enseña una vez y se borra. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<nav aria-label="Secciones de administración">
  <ul class="admin-subnav">
    <li><a class="boton ${param.actual eq 'productos' ? '' : 'boton--secundario'}" href="${raiz}/admin/productos" ${param.actual eq 'productos' ? 'aria-current="page"' : ''}>Productos y existencias</a></li>
    <li><a class="boton ${param.actual eq 'categorias' ? '' : 'boton--secundario'}" href="${raiz}/admin/categorias" ${param.actual eq 'categorias' ? 'aria-current="page"' : ''}>Categorías</a></li>
    <li><a class="boton ${param.actual eq 'pedidos' ? '' : 'boton--secundario'}" href="${raiz}/admin/pedidos" ${param.actual eq 'pedidos' ? 'aria-current="page"' : ''}>Gestión de pedidos</a></li>
  </ul>
</nav>
<c:if test="${not empty sessionScope.avisoAdmin}">
  <p class="alerta alerta--exito" role="status"><c:out value="${sessionScope.avisoAdmin}"/></p>
  <c:remove var="avisoAdmin" scope="session"/>
</c:if>
