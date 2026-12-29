<%-- Error 404: ninguna ruta de la aplicación coincide con la dirección pedida. --%>
<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <jsp:include page="/WEB-INF/views/comun/cabeza.jsp">
    <jsp:param name="titulo" value="Página no encontrada"/>
    <jsp:param name="descripcion" value="La dirección no existe o ha cambiado."/>
    <jsp:param name="hoja" value="catalogo"/>
  </jsp:include>
</head>
<body>
  <jsp:include page="/WEB-INF/views/comun/cabecera.jsp">
    <jsp:param name="seccion" value="error"/>
  </jsp:include>
  <main id="contenido" class="pagina-producto">
    <section class="no-encontrado" aria-labelledby="titulo-error">
      <h1 class="no-encontrado__titulo" id="titulo-error">Página no encontrada</h1>
      <p class="no-encontrado__texto">La dirección no existe o ha cambiado.</p>
      <a class="no-encontrado__enlace boton" href="${pageContext.request.contextPath}/">Ir al inicio</a>
    </section>
  </main>
  <jsp:include page="/WEB-INF/views/comun/pie.jsp"/>
</body>
</html>
