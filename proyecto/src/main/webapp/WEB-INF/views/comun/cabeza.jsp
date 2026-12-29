<%-- Parte común del <head>. Parámetros: titulo, descripcion y hoja (el CSS propio de la página). --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title><c:out value="${param.titulo}"/> · Oleum</title>
<meta name="description" content="<c:out value='${param.descripcion}'/>">
<link rel="stylesheet" href="${raiz}/assets/css/base.css">
<link rel="stylesheet" href="${raiz}/assets/css/${param.hoja}.css">
<link rel="icon" href="${raiz}/assets/img/favicon.svg" type="image/svg+xml">
