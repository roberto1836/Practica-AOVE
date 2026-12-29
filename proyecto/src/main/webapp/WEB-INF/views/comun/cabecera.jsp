<%-- Cabecera de todas las páginas. Parámetro: seccion (inicio, catalogo, carrito, pedidos, perfil o admin).
     Qué enlaces se ven depende de la sesión. Lo que necesita de los demás:
       · sessionScope.usuario (C): lo guarda el login; tiene nombre y rol («cliente» o «admin»).
       · sessionScope.carrito (B): tiene unidades, el número total de artículos. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="usuario" value="${sessionScope.usuario}"/>
<c:set var="esAdmin" value="${not empty usuario and usuario.rol eq 'admin'}"/>
<c:set var="esCliente" value="${not empty usuario and usuario.rol eq 'cliente'}"/>
<c:set var="unidades" value="${empty sessionScope.carrito ? 0 : sessionScope.carrito.unidades}"/>
<a class="saltar-al-contenido" href="#contenido">Saltar al contenido</a>
<header class="cabecera">
  <a class="cabecera__logo" href="${raiz}/">Oleum</a>
  <nav class="cabecera__navegacion" aria-label="Principal">
    <ul class="menu" id="menu-navegacion">
      <li class="menu__elemento"><a class="menu__enlace" href="${raiz}/" ${param.seccion eq 'inicio' ? 'aria-current="page"' : ''}>Inicio</a></li>
      <li class="menu__elemento"><a class="menu__enlace" href="${raiz}/productos" ${param.seccion eq 'catalogo' ? 'aria-current="page"' : ''}>Catálogo</a></li>
      <c:if test="${not esAdmin}">
        <li class="menu__elemento">
          <a class="menu__enlace" href="${raiz}/carrito" ${param.seccion eq 'carrito' ? 'aria-current="page"' : ''}>
            <span>Carrito</span>
            <span class="cabecera__contador" data-unidades="${unidades}">${unidades}<span class="visualmente-oculto"> ${unidades eq 1 ? 'artículo' : 'artículos'}</span></span>
          </a>
        </li>
      </c:if>
      <c:choose>
        <c:when test="${empty usuario}">
          <li class="menu__elemento"><a class="menu__enlace" href="${raiz}/login">Iniciar sesión</a></li>
          <li class="menu__elemento"><a class="menu__enlace" href="${raiz}/registro">Crear cuenta</a></li>
        </c:when>
        <c:otherwise>
          <c:if test="${esCliente}">
            <li class="menu__elemento"><a class="menu__enlace" href="${raiz}/mis-pedidos" ${param.seccion eq 'pedidos' ? 'aria-current="page"' : ''}>Mis pedidos</a></li>
            <li class="menu__elemento"><a class="menu__enlace" href="${raiz}/perfil" ${param.seccion eq 'perfil' ? 'aria-current="page"' : ''}>Mi cuenta</a></li>
          </c:if>
          <c:if test="${esAdmin}">
            <li class="menu__elemento"><a class="menu__enlace" href="${raiz}/admin/productos" ${param.seccion eq 'admin' ? 'aria-current="page"' : ''}>Administración</a></li>
          </c:if>
          <li class="menu__elemento cabecera__sesion">
            <span class="cabecera__usuario"><c:out value="${usuario.nombre}"/></span>
            <%-- Cerrar sesión cambia el estado del servidor: por eso es un POST y no un enlace (6.2). --%>
            <form method="post" action="${raiz}/logout">
              <button type="submit" class="boton boton--secundario">Cerrar sesión</button>
            </form>
          </li>
        </c:otherwise>
      </c:choose>
    </ul>
  </nav>
</header>
