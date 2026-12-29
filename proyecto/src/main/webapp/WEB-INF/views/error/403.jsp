<%-- Error 403: hay sesión, pero su rol no permite entrar en esa página. --%>
<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <jsp:include page="/WEB-INF/views/comun/cabeza.jsp">
    <jsp:param name="titulo" value="Acceso restringido"/>
    <jsp:param name="descripcion" value="Tu cuenta no tiene permiso para ver esta página."/>
    <jsp:param name="hoja" value="catalogo"/>
  </jsp:include>
</head>
<body>
  <jsp:include page="/WEB-INF/views/comun/cabecera.jsp">
    <jsp:param name="seccion" value="error"/>
  </jsp:include>
  <main id="contenido" class="pagina-producto">
    <section class="no-encontrado" aria-labelledby="titulo-error">
      <h1 class="no-encontrado__titulo" id="titulo-error">Acceso restringido</h1>
      <p class="no-encontrado__texto">Tu cuenta no tiene permiso para ver esta página.</p>
      <a class="no-encontrado__enlace boton" href="${pageContext.request.contextPath}/">Ir al inicio</a>
    </section>
  </main>
  <jsp:include page="/WEB-INF/views/comun/pie.jsp"/>
</body>
</html>
