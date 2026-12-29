<%-- Catálogo. Lo prepara CatalogoServlet, que deja en el request: categorias, variedades, ordenes, criterios,
     resultados, filtrosAplicados y paginas. Funciona entero sin JavaScript: filtrar es enviar un formulario GET. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="es_ES"/>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="numFiltros" value="${filtrosAplicados.size()}"/>
<!DOCTYPE html>
<html lang="es">
<head>
  <jsp:include page="comun/cabeza.jsp">
    <jsp:param name="titulo" value="Catálogo"/>
    <jsp:param name="descripcion" value="Catálogo de aceites de oliva virgen extra de Oleum: busca y filtra por categoría, variedad y precio."/>
    <jsp:param name="hoja" value="catalogo"/>
  </jsp:include>
  <%-- Sin JavaScript, el botón «Filtros» no haría nada: esta hoja lo oculta y deja los filtros a la vista. --%>
  <noscript><link rel="stylesheet" href="${raiz}/assets/css/sin-js.css"></noscript>
  <script type="module" src="${raiz}/assets/js/paginas/catalogo.js"></script>
</head>
<body>
  <jsp:include page="comun/cabecera.jsp">
    <jsp:param name="seccion" value="catalogo"/>
  </jsp:include>

  <main id="contenido" class="pagina-catalogo">
    <h1>Catálogo</h1>

    <%-- En móvil, los filtros empiezan plegados tras este botón (catalogo.js lo hace funcionar). --%>
    <button class="filtros-alternar boton boton--secundario" id="alternar-filtros" type="button" aria-expanded="false" aria-controls="formulario-filtros">Filtros${numFiltros > 0 ? ' ('.concat(numFiltros).concat(')') : ''}</button>

    <form class="filtros" id="formulario-filtros" method="get" action="${raiz}/productos" aria-label="Filtrar el catálogo">
      <div class="filtros__grupo">
        <label class="filtros__etiqueta" for="filtro-busqueda">Buscar por nombre, productor, origen o variedad</label>
        <input class="filtros__campo" type="search" id="filtro-busqueda" name="q" maxlength="100" value="<c:out value='${criterios.q}'/>">
      </div>

      <fieldset class="filtros__grupo">
        <legend class="filtros__leyenda">Categoría</legend>
        <div class="filtros__opciones">
          <c:forEach var="categoria" items="${categorias}">
            <div class="filtros__opcion">
              <label class="filtros__etiqueta-opcion"><input type="checkbox" name="categoria" value="${categoria.id}" ${criterios.categorias.contains(categoria.id) ? 'checked' : ''}> <span class="filtros__texto-opcion"><c:out value="${categoria.nombre}"/></span></label>
            </div>
          </c:forEach>
        </div>
      </fieldset>

      <fieldset class="filtros__grupo">
        <legend class="filtros__leyenda">Variedad</legend>
        <div class="filtros__opciones">
          <c:forEach var="variedad" items="${variedades}">
            <div class="filtros__opcion">
              <label class="filtros__etiqueta-opcion"><input type="checkbox" name="variedad" value="<c:out value='${variedad}'/>" ${criterios.variedades.contains(variedad) ? 'checked' : ''}> <span class="filtros__texto-opcion"><c:out value="${variedad}"/></span></label>
            </div>
          </c:forEach>
        </div>
      </fieldset>

      <fieldset class="filtros__grupo">
        <legend class="filtros__leyenda">Precio</legend>
        <div class="filtros__rango">
          <label class="filtros__etiqueta" for="filtro-precio-min">Desde (€)</label>
          <input class="filtros__campo" type="number" id="filtro-precio-min" name="min" min="0" max="999999" step="0.01" inputmode="decimal" value="${criterios.min}" aria-describedby="error-precio" ${empty criterios.errorPrecio ? '' : 'aria-invalid="true"'}>
        </div>
        <div class="filtros__rango">
          <label class="filtros__etiqueta" for="filtro-precio-max">Hasta (€)</label>
          <input class="filtros__campo" type="number" id="filtro-precio-max" name="max" min="0" max="999999" step="0.01" inputmode="decimal" value="${criterios.max}" aria-describedby="error-precio" ${empty criterios.errorPrecio ? '' : 'aria-invalid="true"'}>
        </div>
        <%-- El error va junto a los campos y no borra lo escrito (VIS-06). --%>
        <p class="filtros__error" id="error-precio">${criterios.errorPrecio}</p>
      </fieldset>

      <div class="filtros__grupo">
        <label class="filtros__etiqueta" for="filtro-orden">Ordenar por</label>
        <select class="filtros__campo" id="filtro-orden" name="orden">
          <c:forEach var="orden" items="${ordenes}">
            <option value="${orden.parametro}" ${orden eq criterios.orden ? 'selected' : ''}>${orden.etiqueta}</option>
          </c:forEach>
        </select>
      </div>

      <div class="filtros__acciones">
        <button class="filtros__aplicar boton boton--secundario" type="submit">Aplicar filtros</button>
        <a class="filtros__limpiar" href="${raiz}/productos">Limpiar filtros</a>
      </div>
    </form>

    <section class="resultados" aria-labelledby="titulo-resultados">
      <h2 class="visualmente-oculto" id="titulo-resultados">Resultados</h2>
      <p class="resultados__contador">
        <c:choose>
          <c:when test="${resultados.total eq 0}">Ningún aceite coincide con los filtros</c:when>
          <c:when test="${resultados.total eq 1}">Mostrando 1 aceite</c:when>
          <c:otherwise>Mostrando ${resultados.total} aceites</c:otherwise>
        </c:choose>
        <c:if test="${resultados.totalPaginas > 1}"> · página ${resultados.pagina} de ${resultados.totalPaginas}</c:if>
      </p>

      <c:if test="${numFiltros > 0}">
        <ul class="filtros-aplicados" aria-label="Filtros aplicados">
          <c:forEach var="filtro" items="${filtrosAplicados}">
            <li class="filtros-aplicados__elemento">
              <span class="filtros-aplicados__texto"><c:out value="${filtro.texto}"/></span>
              <a class="filtros-aplicados__quitar" href="<c:out value='${filtro.url}'/>" aria-label="<c:out value='Quitar filtro: ${filtro.texto}'/>">×</a>
            </li>
          </c:forEach>
        </ul>
      </c:if>

      <c:choose>
        <c:when test="${resultados.total eq 0}">
          <p class="resultados__vacio">No hay aceites que cumplan estos filtros. Prueba a quitar alguno o <a href="${raiz}/productos">limpia todos los filtros</a>.</p>
        </c:when>
        <c:otherwise>
          <ul class="rejilla-productos">
            <c:forEach var="producto" items="${resultados.productos}">
              <%@ include file="comun/tarjeta-producto.jspf" %>
            </c:forEach>
          </ul>
        </c:otherwise>
      </c:choose>

      <c:if test="${resultados.totalPaginas > 1}">
        <nav class="paginacion" aria-label="Paginación">
          <ul class="paginacion__lista">
            <%-- paginas es una lista que empieza en 0: la página 1 es paginas[0]. --%>
            <c:if test="${resultados.pagina > 1}">
              <li class="paginacion__elemento"><a class="paginacion__enlace" href="<c:out value='${paginas[resultados.pagina - 2].url}'/>" aria-label="Página anterior">Anterior</a></li>
            </c:if>
            <c:forEach var="enlace" items="${paginas}" varStatus="posicion">
              <li class="paginacion__elemento"><a class="paginacion__enlace" href="<c:out value='${enlace.url}'/>" aria-label="Página ${enlace.texto}" ${posicion.count eq resultados.pagina ? 'aria-current="page"' : ''}>${enlace.texto}</a></li>
            </c:forEach>
            <c:if test="${resultados.pagina < resultados.totalPaginas}">
              <li class="paginacion__elemento"><a class="paginacion__enlace" href="<c:out value='${paginas[resultados.pagina].url}'/>" aria-label="Página siguiente">Siguiente</a></li>
            </c:if>
          </ul>
        </nav>
      </c:if>
    </section>
  </main>

  <jsp:include page="comun/pie.jsp"/>
</body>
</html>
