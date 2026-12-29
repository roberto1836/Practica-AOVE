<%-- Error 500: se ha producido un error interno. No enseña ningún detalle técnico: la traza completa queda en los registros de Tomcat. --%>
<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <jsp:include page="/WEB-INF/views/comun/cabeza.jsp">
    <jsp:param name="titulo" value="Algo ha fallado"/>
    <jsp:param name="descripcion" value="No hemos podido completar la operación. Vuelve a intentarlo en unos minutos."/>
    <jsp:param name="hoja" value="catalogo"/>
  </jsp:include>
</head>
<body>
  <jsp:include page="/WEB-INF/views/comun/cabecera.jsp">
    <jsp:param name="seccion" value="error"/>
  </jsp:include>
  <main id="contenido" class="pagina-producto">
    <section class="no-encontrado" aria-labelledby="titulo-error">
      <h1 class="no-encontrado__titulo" id="titulo-error">Algo ha fallado</h1>
      <p class="no-encontrado__texto">No hemos podido completar la operación. Vuelve a intentarlo en unos minutos.</p>
      <a class="no-encontrado__enlace boton" href="${pageContext.request.contextPath}/">Ir al inicio</a>
    </section>
  </main>
  <jsp:include page="/WEB-INF/views/comun/pie.jsp"/>
</body>
</html>
