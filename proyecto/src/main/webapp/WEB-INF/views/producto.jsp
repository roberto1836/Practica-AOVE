<%-- Ficha de producto. La prepara ProductoServlet, que deja en el request: producto y urlCatalogo.
     Zona de compra: el cliente ve el formulario, el visitante un enlace al login y el administrador un aviso. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="es_ES"/>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="usuario" value="${sessionScope.usuario}"/>
<%-- Mensaje que deja el carrito (B) si rechaza la cantidad; se enseña una vez y se borra. --%>
<c:set var="errorCarrito" value="${sessionScope.errorCarrito}"/>
<c:remove var="errorCarrito" scope="session"/>
<!DOCTYPE html>
<html lang="es">
<head>
  <jsp:include page="comun/cabeza.jsp">
    <jsp:param name="titulo" value="${producto.nombre}"/>
    <jsp:param name="descripcion" value="${producto.descripcion}"/>
    <jsp:param name="hoja" value="catalogo"/>
  </jsp:include>
  <script type="module" src="${raiz}/assets/js/paginas/detalle.js"></script>
</head>
<body>
  <jsp:include page="comun/cabecera.jsp">
    <jsp:param name="seccion" value="ficha"/>
  </jsp:include>

  <main id="contenido" class="pagina-producto">
    <nav class="migas" aria-label="Migas de pan">
      <ol class="migas__lista">
        <li class="migas__elemento"><a class="migas__enlace" href="${raiz}/">Inicio</a></li>
        <li class="migas__elemento"><a class="migas__enlace" href="<c:out value='${urlCatalogo}'/>">Catálogo</a></li>
        <li class="migas__elemento"><span class="migas__actual" aria-current="page"><c:out value="${producto.nombre}"/></span></li>
      </ol>
    </nav>

    <article class="ficha-producto" data-disponible="${producto.disponible ? 'si' : 'no'}">
      <h1 class="ficha-producto__nombre"><c:out value="${producto.nombre}"/></h1>
      <img class="ficha-producto__imagen" src="${raiz}/<c:out value='${empty producto.imagen ? "assets/img/producto-sin-imagen.svg" : producto.imagen}'/>" alt="<c:out value='Ilustración del envase de ${producto.nombre}, ${producto.formatoTexto}'/>" width="400" height="400">

      <dl class="ficha-producto__datos">
        <div class="ficha-producto__dato"><dt>Productor</dt><dd class="ficha-producto__productor"><c:out value="${producto.productor}"/></dd></div>
        <div class="ficha-producto__dato"><dt>Origen</dt><dd class="ficha-producto__origen"><c:out value="${producto.origen}"/></dd></div>
        <div class="ficha-producto__dato"><dt>Variedad</dt><dd class="ficha-producto__variedad"><c:out value="${producto.variedad}"/></dd></div>
        <div class="ficha-producto__dato"><dt>Formato</dt><dd class="ficha-producto__formato">${producto.formatoTexto}</dd></div>
      </dl>

      <p class="ficha-producto__precio"><fmt:formatNumber value="${producto.precio}" type="currency" currencyCode="EUR"/></p>
      <p class="ficha-producto__precio-litro"><fmt:formatNumber value="${producto.precioPorLitro}" type="currency" currencyCode="EUR"/> por litro</p>
      <p class="ficha-producto__disponibilidad">
        <c:choose>
          <c:when test="${not producto.disponible}">Agotado</c:when>
          <c:when test="${producto.stock eq 1}">Disponible · 1 unidad</c:when>
          <c:otherwise>Disponible · ${producto.stock} unidades</c:otherwise>
        </c:choose>
      </p>
      <p class="ficha-producto__descripcion"><c:out value="${producto.descripcion}"/></p>

      <c:choose>
        <c:when test="${not producto.disponible}">
          <p class="formulario-compra__aviso">Este aceite está agotado y ahora mismo no se puede comprar.</p>
        </c:when>
        <c:when test="${empty usuario}">
          <%-- Tras iniciar sesión se vuelve a esta misma ficha (VIS-12). --%>
          <c:url var="urlLogin" value="/login">
            <c:param name="volver" value="/productos/${producto.id}"/>
          </c:url>
          <p class="formulario-compra__aviso">Para comprar necesitas una cuenta de cliente.</p>
          <a class="boton" href="<c:out value='${urlLogin}'/>">Iniciar sesión para comprar</a>
        </c:when>
        <c:when test="${usuario.rol eq 'admin'}">
          <p class="formulario-compra__aviso">Has iniciado sesión como administrador: la compra está desactivada.</p>
        </c:when>
        <c:otherwise>
          <%-- Lo recibe el servlet del carrito (B), que vuelve a comprobar la cantidad en el servidor. --%>
          <form class="formulario-compra" method="post" action="${raiz}/carrito/items">
            <input type="hidden" name="productoId" value="${producto.id}">
            <div class="formulario-compra__cantidad">
              <label class="formulario-compra__etiqueta" for="campo-cantidad">Cantidad</label>
              <button class="formulario-compra__cambiar" type="button" aria-label="Quitar una unidad">−</button>
              <input class="formulario-compra__campo" type="number" id="campo-cantidad" name="cantidad" min="1" max="${producto.stock}" step="1" value="1" required inputmode="numeric" aria-describedby="error-cantidad" ${empty errorCarrito ? '' : 'aria-invalid="true"'}>
              <button class="formulario-compra__cambiar" type="button" aria-label="Añadir una unidad">+</button>
            </div>
            <p class="formulario-compra__error" id="error-cantidad" aria-live="polite"><c:out value="${errorCarrito}"/></p>
            <button class="formulario-compra__enviar boton" type="submit">Añadir al carrito</button>
          </form>
        </c:otherwise>
      </c:choose>
    </article>
  </main>

  <jsp:include page="comun/pie.jsp"/>
</body>
</html>
