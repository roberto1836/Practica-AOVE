<%-- Listado de categorías. Lo prepara AdminCategoriasServlet, que deja en el request:
     categorias (todas) y productosActivos (id de categoría → cuántos productos activos tiene). --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
  <jsp:include page="../comun/cabeza.jsp">
    <jsp:param name="titulo" value="Administración de categorías"/>
    <jsp:param name="descripcion" value="Alta, modificación y baja de las categorías del catálogo."/>
    <jsp:param name="hoja" value="admin"/>
  </jsp:include>
</head>
<body>
  <jsp:include page="../comun/cabecera.jsp">
    <jsp:param name="seccion" value="admin"/>
  </jsp:include>

  <main id="contenido">
    <div class="admin-cabecera">
      <div>
        <h1>Gestión de categorías</h1>
        <p>Al dar de baja una categoría, sus productos dejan de verse en la tienda. No se borra nada: los pedidos antiguos se conservan.</p>
      </div>
      <a class="boton" href="${raiz}/admin/categorias/nueva">Nueva categoría</a>
    </div>

    <jsp:include page="../comun/admin-secciones.jsp">
      <jsp:param name="actual" value="categorias"/>
    </jsp:include>

    <div class="tabla-contenedor">
      <table class="tabla-admin">
        <thead>
          <tr>
            <th scope="col">ID</th>
            <th scope="col">Nombre</th>
            <th scope="col">Descripción</th>
            <th scope="col">Productos activos</th>
            <th scope="col">Estado</th>
            <th scope="col">Acciones</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="categoria" items="${categorias}">
            <tr>
              <td data-etiqueta="ID">${categoria.id}</td>
              <td data-etiqueta="Nombre"><strong><c:out value="${categoria.nombre}"/></strong></td>
              <td data-etiqueta="Descripción"><c:out value="${categoria.descripcion}"/></td>
              <td data-etiqueta="Productos activos">${empty productosActivos[categoria.id] ? 0 : productosActivos[categoria.id]}</td>
              <td data-etiqueta="Estado"><span class="etiqueta ${categoria.activo ? 'etiqueta--activo' : 'etiqueta--inactivo'}">${categoria.activo ? 'Activa' : 'Inactiva'}</span></td>
              <td data-etiqueta="Acciones">
                <div class="control-en-linea">
                  <a class="boton boton--secundario" href="${raiz}/admin/categorias/${categoria.id}">Editar<span class="visualmente-oculto"> <c:out value="${categoria.nombre}"/></span></a>
                  <form method="post" action="${raiz}/admin/categorias/${categoria.id}/estado">
                    <input type="hidden" name="activo" value="${not categoria.activo}">
                    <button class="boton boton--secundario" type="submit">${categoria.activo ? 'Dar de baja' : 'Dar de alta'}<span class="visualmente-oculto"> <c:out value="${categoria.nombre}"/></span></button>
                  </form>
                </div>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </main>

  <jsp:include page="../comun/pie.jsp"/>
</body>
</html>
