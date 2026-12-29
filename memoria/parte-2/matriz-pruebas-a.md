# Matriz de pruebas · Parte A (inicio, catálogo, ficha y categorías)

Generada por `pruebas/matriz-parte-a.mjs` contra la aplicación desplegada en Tomcat 10.1.61, con los datos iniciales de `database/data.sql`. Resultado: **26 de 26 correctas**. La sesión se abre con `herramientas/entrar-como.jsp` hasta que esté el inicio de sesión.

La columna «Requisito» remite al apartado del enunciado o a la historia de usuario.

| Id | Requisito | Datos y pasos | Resultado esperado | Resultado obtenido |
| --- | --- | --- | --- | --- |
| PA-01 | 3.1 · VIS-01 | Abrir `/` | 4 destacados, uno por categoría, y 4 accesos por categoría | ✔ 4 destacados y 4 categorías |
| PA-02 | 3.1 · VIS-02 | `GET /productos` | 9 tarjetas de 19 aceites, en 3 páginas | ✔ 9 tarjetas · «Mostrando 19 aceites · página 1 de 3» |
| PA-03 | 3.1 · VIS-03 | Buscar `magina`, sin tilde | Los 4 aceites de DOP Sierra Mágina | ✔ Diario Picual 1 L, Eco Picual Tres Fuentes, Garrafa Picual 5 L, Primer Día Picual |
| PA-04 | 3.1 · VIS-04 a 06 | `?categoria=1&categoria=2&variedad=Picual&min=18.95&max=23.40&orden=precio-asc` | Solo los que cumplen todo, con los extremos del precio incluidos y del más barato al más caro | ✔ Primer Día Picual, Eco Picual Tres Fuentes |
| PA-05 | 7.1 | Buscar `girasol` | Página normal con «Ningún aceite coincide con los filtros» | ✔ 200 · «Ningún aceite coincide con los filtros» |
| PA-06 | 7 (validación) | `?min=30&max=10` | Error junto a los campos, valores conservados y sin filtrar por precio | ✔ Mensaje, 30 y 10 siguen escritos y salen 19 aceites |
| PA-07 | 7 (validación) | `?pagina=99&categoria=abc&orden=x` | Se ignora lo que no vale y se enseña la última página | ✔ 200 · página 3 de 3 |
| PA-08 | 7 (salida) | Buscar `<script>alert(1)</script>` | Se ve como texto y no se ejecuta | ✔ Escapado como `&lt;script&gt;` |
| PA-09 | 7 (SQL) | Buscar `' OR '1'='1` | Ningún resultado: el texto no se interpreta como SQL | ✔ 200 · 0 productos |
| PA-10 | 3.1 · VIS-11 | `GET /productos/3` | Descripción, origen, variedad, formato, precio y existencias | ✔ Todos los datos, con el precio 24,90 € |
| PA-11 | 7.1 | `/productos/999`, `/productos/abc` y `/productos/20` (de baja) | 404 con página propia en los tres | ✔ 404, 404, 404 |
| PA-12 | VIS-12 | Abrir la ficha 3 sin sesión | No hay formulario de compra: enlace al login que vuelve a la ficha | ✔ Enlace a `/login?volver=/productos/3` |
| PA-13 | 3.3 | Abrir la ficha 9 (9 unidades) como cliente | Formulario con cantidad entre 1 y 9 | ✔ `min="1" max="9"` |
| PA-14 | CLI-01 | Abrir la ficha 4 (agotado) como cliente | Aviso de agotado y sin formulario | ✔ Aviso y sin formulario |
| PA-15 | 3.2 · 7 | `GET /admin/categorias` sin sesión | Redirección al login, recordando la página | ✔ 302 → `/oleum/login?volver=%2Fadmin%2Fcategorias` |
| PA-16 | 7.1 | `GET /admin/categorias` como cliente | 403, acceso restringido | ✔ 403 con página propia |
| PA-17 | 7.1 | `POST /admin/categorias/1/estado` con `activo=false` como cliente | 403 y la categoría sigue activa | ✔ 403; el producto 1 sigue a la venta |
| PA-18 | 3.2 | `GET /admin/categorias` como administrador | Las 4 categorías con sus productos activos | ✔ 4 categorías |
| PA-19 | 7 (validación) | Crear con nombre `ab` y descripción vacía, saltándose el navegador | Un mensaje por campo, sin guardar y sin perder lo escrito | ✔ 400 con los dos mensajes |
| PA-20 | 6.1 (único) | Crear `ecologico`, que ya existe como «Ecológico» | Error de nombre repetido | ✔ 400 · «Ya existe una categoría con ese nombre.» |
| PA-21 | 3.2 · 4.1 | Crear «Edición limitada» | Redirección al listado, con el aviso una sola vez | ✔ 302 al listado; aviso solo la primera vez |
| PA-22 | 3.2 | Cambiar su nombre a «Edición especial» | El cambio se ve en el listado y en el catálogo | ✔ Se ve en los dos sitios |
| PA-23 | 3.2 (baja lógica) | Dar de baja «Cosecha temprana» | Sus productos salen de la tienda: el catálogo baja de 19 a 14 | ✔ «Mostrando 14 aceites · página 1 de 2» y la ficha 1 da 404 |
| PA-24 | 3.2 (baja lógica) | Volver a darla de alta | Los productos vuelven | ✔ «Mostrando 19 aceites · página 1 de 3» |
| PA-25 | 6.2 (GET no modifica) | `GET /admin/categorias/1/estado?activo=false` | 404 y nada cambia | ✔ 404; la categoría sigue activa |
| PA-26 | 7 (errores) | `GET /admin/categorias/999` y `/no-existe` | 404 sin trazas de Java | ✔ 404 y 404, sin trazas |
