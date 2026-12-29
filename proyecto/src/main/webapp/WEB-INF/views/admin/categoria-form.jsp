<%-- Alta y edición de una categoría: el mismo formulario para las dos cosas. Lo prepara AdminCategoriasServlet,
     que deja en el request: id (vacío si es nueva), nombre, descripcion y errores (campo → mensaje).
     Las reglas de los atributos required, minlength y maxlength las repite CategoriaService en el servidor. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="titulo" value="${empty id ? 'Nueva categoría' : 'Editar categoría'}"/>
<!DOCTYPE html>
<html lang="es">
<head>
  <jsp:include page="../comun/cabeza.jsp">
    <jsp:param name="titulo" value="${titulo}"/>
    <jsp:param name="descripcion" value="Formulario de categoría del catálogo."/>
    <jsp:param name="hoja" value="admin"/>
  </jsp:include>
</head>
<body>
  <jsp:include page="../comun/cabecera.jsp">
    <jsp:param name="seccion" value="admin"/>
  </jsp:include>

  <main id="contenido">
    <div class="admin-cabecera">
      <h1>${titulo}</h1>
      <a class="boton boton--secundario" href="${raiz}/admin/categorias">Volver al listado</a>
    </div>

    <c:if test="${not empty errores}">
      <p class="alerta alerta--error" role="alert">No se ha guardado. Revisa los campos marcados.</p>
    </c:if>

    <form class="formulario-admin" method="post" action="${raiz}/admin/categorias${empty id ? '' : '/'}${id}">
      <div class="formulario-grupo">
        <label class="formulario-etiqueta" for="categoria-nombre">Nombre</label>
        <input type="text" id="categoria-nombre" name="nombre" required minlength="3" maxlength="60" value="<c:out value='${nombre}'/>" ${empty errores.nombre ? '' : 'aria-invalid="true" aria-describedby="error-nombre"'}>
        <c:if test="${not empty errores.nombre}"><p class="campo-error" id="error-nombre">${errores.nombre}</p></c:if>
      </div>

      <div class="formulario-grupo">
        <label class="formulario-etiqueta" for="categoria-descripcion">Descripción</label>
        <textarea id="categoria-descripcion" name="descripcion" rows="3" required minlength="10" maxlength="300" aria-describedby="ayuda-descripcion${empty errores.descripcion ? '' : ' error-descripcion'}" ${empty errores.descripcion ? '' : 'aria-invalid="true"'}><c:out value="${descripcion}"/></textarea>
        <p class="formulario-ayuda" id="ayuda-descripcion">Se ve en la portada, debajo del nombre.</p>
        <c:if test="${not empty errores.descripcion}"><p class="campo-error" id="error-descripcion">${errores.descripcion}</p></c:if>
      </div>

      <div class="formulario-acciones">
        <button type="submit" class="boton">Guardar categoría</button>
        <a class="boton boton--secundario" href="${raiz}/admin/categorias">Cancelar</a>
      </div>
    </form>
  </main>

  <jsp:include page="../comun/pie.jsp"/>
</body>
</html>
