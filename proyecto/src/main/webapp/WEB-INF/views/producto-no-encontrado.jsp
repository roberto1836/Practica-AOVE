<%-- Respuesta 404 de la ficha: el producto no existe, está dado de baja o el id no es válido. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <jsp:include page="comun/cabeza.jsp">
    <jsp:param name="titulo" value="Producto no encontrado"/>
    <jsp:param name="descripcion" value="El aceite que buscas no existe o ya no está a la venta."/>
    <jsp:param name="hoja" value="catalogo"/>
  </jsp:include>
</head>
<body>
  <jsp:include page="comun/cabecera.jsp">
    <jsp:param name="seccion" value="ficha"/>
  </jsp:include>
  <main id="contenido" class="pagina-producto">
    <section class="no-encontrado" aria-labelledby="titulo-no-encontrado">
      <h1 class="no-encontrado__titulo" id="titulo-no-encontrado">Producto no encontrado</h1>
      <p class="no-encontrado__texto">El aceite que buscas no existe o ya no está a la venta.</p>
      <a class="no-encontrado__enlace boton" href="${pageContext.request.contextPath}/productos">Ir al catálogo</a>
    </section>
  </main>
  <jsp:include page="comun/pie.jsp"/>
</body>
</html>
