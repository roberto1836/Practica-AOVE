<%-- Portada. La prepara InicioServlet, que deja en el request: destacados y categorias. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="es_ES"/>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
  <jsp:include page="comun/cabeza.jsp">
    <jsp:param name="titulo" value="Aceite de oliva virgen extra"/>
    <jsp:param name="descripcion" value="Tienda online de aceite de oliva virgen extra con denominación de origen: aceites de cosecha temprana, ecológicos, de uso diario y para regalar."/>
    <jsp:param name="hoja" value="catalogo"/>
  </jsp:include>
</head>
<body>
  <jsp:include page="comun/cabecera.jsp">
    <jsp:param name="seccion" value="inicio"/>
  </jsp:include>

  <main id="contenido" class="pagina-inicio">
    <section class="portada" aria-labelledby="titulo-portada">
      <h1 class="portada__titulo" id="titulo-portada">Oleum, aceite de oliva virgen extra de origen</h1>
      <p class="portada__presentacion">Aceites de oliva virgen extra de distintas variedades y denominaciones de origen, con el productor y la zona de cada uno a la vista.</p>
      <a class="portada__enlace boton" href="${raiz}/productos">Ver el catálogo completo</a>
    </section>

    <section class="destacados" aria-labelledby="titulo-destacados">
      <h2 id="titulo-destacados">Destacados</h2>
      <ul class="rejilla-productos">
        <c:forEach var="producto" items="${destacados}">
          <%@ include file="comun/tarjeta-producto.jspf" %>
        </c:forEach>
      </ul>
    </section>

    <section class="categorias" aria-labelledby="titulo-categorias">
      <h2 id="titulo-categorias">Compra por categoría</h2>
      <ul class="lista-categorias">
        <c:forEach var="categoria" items="${categorias}">
          <li class="lista-categorias__elemento">
            <article class="tarjeta-categoria">
              <h3 class="tarjeta-categoria__nombre"><a class="tarjeta-categoria__enlace" href="${raiz}/productos?categoria=${categoria.id}"><c:out value="${categoria.nombre}"/></a></h3>
              <p class="tarjeta-categoria__descripcion"><c:out value="${categoria.descripcion}"/></p>
            </article>
          </li>
        </c:forEach>
      </ul>
    </section>

    <section class="por-que" aria-labelledby="titulo-por-que">
      <h2 id="titulo-por-que">Por qué Oleum</h2>
      <ul class="por-que__lista">
        <li class="por-que__punto">
          <h3 class="por-que__titulo">Orígenes con DOP</h3>
          <p class="por-que__texto">Todos nuestros aceites proceden de zonas con Denominación de Origen Protegida, y en cada ficha se indica cuál.</p>
        </li>
        <li class="por-que__punto">
          <h3 class="por-que__titulo">Productores seleccionados</h3>
          <p class="por-que__texto">Trabajamos con almazaras, cortijos y haciendas de distintas zonas olivareras. En cada ficha consta quién elabora el aceite.</p>
        </li>
        <li class="por-que__punto">
          <h3 class="por-que__titulo">Cosecha de temporada</h3>
          <p class="por-que__texto">La aceituna se recoge en otoño e invierno. En «Cosecha temprana» reunimos los aceites de los primeros días de campaña, más verdes e intensos.</p>
        </li>
      </ul>
    </section>
  </main>

  <jsp:include page="comun/pie.jsp"/>
</body>
</html>
