<%-- SOLO PARA DESARROLLAR. Abre una sesión de prueba sin contraseña mientras no exista el login (C).
     No forma parte del proyecto y no se entrega: hay que copiarla a mano en webapps/oleum de Tomcat
     (desplegar-tomcat.ps1 -Desarrollo lo hace). Se usa así:
       http://localhost:8080/oleum/entrar-como.jsp?rol=admin
       http://localhost:8080/oleum/entrar-como.jsp?rol=cliente
     Cuando el login funcione, se borra este fichero. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:remove var="usuario" scope="session"/>
<jsp:useBean id="usuario" class="es.uah.oleum.model.Usuario" scope="session"/>
<c:choose>
  <c:when test="${param.rol eq 'admin'}">
    <c:set target="${usuario}" property="id" value="3"/>
    <c:set target="${usuario}" property="nombre" value="Carlos Ruiz"/>
    <c:set target="${usuario}" property="email" value="admin@oleum.es"/>
    <c:set target="${usuario}" property="rol" value="admin"/>
  </c:when>
  <c:otherwise>
    <c:set target="${usuario}" property="id" value="1"/>
    <c:set target="${usuario}" property="nombre" value="Elena Martínez"/>
    <c:set target="${usuario}" property="email" value="elena@oleum.es"/>
    <c:set target="${usuario}" property="rol" value="cliente"/>
    <c:set target="${usuario}" property="direccion" value="Calle Mayor 14, 3º B, 28013 Madrid"/>
    <c:set target="${usuario}" property="telefono" value="612345678"/>
  </c:otherwise>
</c:choose>
<c:redirect url="${param.rol eq 'admin' ? '/admin/categorias' : '/productos'}"/>
