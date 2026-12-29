# Memoria de la Parte 2 · Secciones de la Parte A

**Parte A (Noe):** base del proyecto, base de datos, inicio, catálogo, ficha de producto y administración de categorías.

Estas secciones se integran en la memoria común. La arquitectura y el modelo de datos valen para todo el grupo; el resto cubre solo la Parte A. La matriz de pruebas está en [matriz-pruebas-a.md](matriz-pruebas-a.md).

---

## 1. Arquitectura

La aplicación es un WAR de Java que se ejecuta en Tomcat y sigue el patrón MVC. Cada capa solo habla con la siguiente:

| Capa | Paquete o carpeta | Qué hace | Qué no hace |
| --- | --- | --- | --- |
| **Vista** | `WEB-INF/views/*.jsp` | Escribe el HTML con JSTL y EL a partir de los datos que recibe | Consultar la base ni decidir permisos |
| **Controlador** | `controller/` | Lee la petición, llama al servicio y elige la vista o la redirección | SQL ni reglas de negocio |
| **Servicio** | `service/` | Reglas: qué datos valen, cuántos productos por página, nombres repetidos | Conocer HTTP o SQL |
| **DAO** | `dao/` | Consultas con JDBC y `PreparedStatement` | Decidir reglas |
| **Modelo** | `model/` | Clases con los datos que viajan entre capas | — |

Cada DAO es una interfaz (`ProductoDAO`) con una implementación para Derby (`ProductoDAODerby`). Si cambiara la base de datos, se escribiría otra implementación, y en los Servlets solo cambiaría la línea que la crea.

**Recorrido de una petición**, `GET /productos?categoria=2&orden=precio-asc`:

1. Tomcat busca qué Servlet atiende `/productos` y llama a `CatalogoServlet.doGet`.
2. `LectorCriterios` convierte los parámetros en un objeto `CriteriosCatalogo` y descarta los que no valen.
3. `CatalogoService` pide a `ProductoDAO` el total y los 9 productos de la página.
4. `ProductoDAODerby` ejecuta la consulta con los valores en los `?`.
5. El Servlet deja el resultado en el `request` y hace `forward` a `catalogo.jsp`.
6. La JSP escribe el HTML. Como está en `WEB-INF`, nadie puede abrirla directamente.

**Al arrancar**, `InicializadorBD` comprueba si existe la base. Si no, la crea con los mismos `schema.sql` y `data.sql` que se entregan.

---

## 2. Modelo de datos

### 2.1 Diagrama entidad-relación

![Diagrama entidad-relación](entidad-relacion.png)

- Un usuario **realiza** ninguno o muchos pedidos; cada pedido es de un solo usuario.
- Una categoría **agrupa** ningún o muchos productos; cada producto está en una sola categoría.
- Un pedido **contiene** uno o muchos productos, y un producto puede estar en muchos pedidos. La relación tiene atributos propios: la cantidad y el precio del día de la compra.

El mínimo de una línea por pedido no se puede expresar con una restricción de la tabla: lo garantiza el servicio de pedidos, que rechaza un carrito vacío.

### 2.2 Modelo relacional

La relación N:M «contiene» se convierte en la tabla `linea_pedido`. En **negrita**, la clave primaria; en *cursiva*, las claves foráneas.

- categoria (**id**, nombre, descripcion, activo)
- producto (**id**, *categoria_id*, nombre, productor, origen, variedad, formato_ml, precio, stock, imagen, activo, descripcion, texto_busqueda)
- usuario (**id**, nombre, email, hash_password, rol, activo, direccion, telefono)
- pedido (**id**, *usuario_id*, fecha, estado, direccion_envio, metodo_pago, gastos_envio, total)
- linea_pedido (***pedido_id***, ***producto_id***, cantidad, precio_unitario)

| Clave foránea | Apunta a |
| --- | --- |
| `producto.categoria_id` | `categoria.id` |
| `pedido.usuario_id` | `usuario.id` |
| `linea_pedido.pedido_id` | `pedido.id` |
| `linea_pedido.producto_id` | `producto.id` |

### 2.3 Restricciones e índices

| Tabla | Restricciones, además de las claves |
| --- | --- |
| `categoria` | Nombre único |
| `producto` | Nombre único; formato y precio mayores que 0; existencias nunca negativas |
| `usuario` | Correo único y siempre en minúsculas; rol `cliente` o `admin` |
| `pedido` | Estado entre los cinco permitidos; gastos de envío no negativos; total mayor que 0 |
| `linea_pedido` | Cantidad de 1 o más; precio mayor que 0; un producto aparece una sola vez por pedido |

Derby crea solo los índices de las claves y de los campos únicos. Los otros tres responden a una consulta concreta: `pedido (usuario_id, fecha DESC)` para «Mis pedidos», y `producto (precio)` y `producto (variedad)` para los filtros del catálogo.

### 2.4 Cambios sobre el modelo mínimo (6.1)

| Campo añadido | Por qué |
| --- | --- |
| `producto.descripcion` | La ficha tiene que mostrarla (3.1) |
| `producto.texto_busqueda` | Buscar sin tener en cuenta tildes ni mayúsculas |
| `categoria.activo` | Las categorías también tienen baja lógica (3.2) |
| `usuario.telefono` | Ya se pedía en el registro de la Parte 1 |
| `pedido.gastos_envio`, `pedido.metodo_pago` | Los muestran la confirmación y el detalle del pedido |

---

## 3. Contrato HTTP

| Método y ruta | Acceso | Parámetros | Respuesta |
| --- | --- | --- | --- |
| `GET /` | Público | — | 200, portada |
| `GET /productos` | Público | `q`, `categoria` (repetible), `variedad` (repetible), `min`, `max`, `orden`, `pagina` | 200, catálogo. Los valores que no valen se ignoran |
| `GET /productos/{id}` | Público | — | 200, ficha · 404 si no existe o está de baja |
| `GET /admin/categorias` | Administrador | — | 200, listado |
| `GET /admin/categorias/nueva` | Administrador | — | 200, formulario |
| `GET /admin/categorias/{id}` | Administrador | — | 200, formulario · 404 si no existe |
| `POST /admin/categorias` | Administrador | `nombre`, `descripcion` | 302 al listado · 400 con el formulario y los errores |
| `POST /admin/categorias/{id}` | Administrador | `nombre`, `descripcion` | 302 · 400 · 404 |
| `POST /admin/categorias/{id}/estado` | Administrador | `activo` (`true` o `false`) | 302 · 400 · 404 |

En todas las rutas de `/admin`: sin sesión, 302 a `/login?volver=…`; con sesión de cliente, 403.

Un GET nunca modifica datos. Todas las escrituras terminan en redirección (Post/Redirect/Get), para que recargar la página no repita la operación.

---

## 4. Seguridad

| Riesgo | Medida | Prueba |
| --- | --- | --- |
| Inyección SQL | Todos los valores van en los `?` de un `PreparedStatement`. El orden sale de una lista cerrada (`OrdenCatalogo`), porque un `ORDER BY` no admite `?` | PA-09 |
| XSS | Los textos se escriben con `<c:out>`, que convierte `<` en `&lt;` | PA-08 |
| Entrar en administración sin permiso | `FiltroAdmin` protege todo `/admin/*`. No depende de ocultar el enlace: la petición directa también se rechaza | PA-15 a PA-17 |
| Datos manipulados saltándose el formulario | El servidor repite todas las validaciones | PA-06, PA-07, PA-19, PA-20 |
| Peticiones enviadas desde otra web (CSRF) | La cookie de sesión lleva `SameSite=Lax`: el navegador no la manda en un POST que venga de otro sitio | — |
| Robo de la cookie con JavaScript | Cookie `HttpOnly`, y el identificador de sesión nunca va en la URL | — |
| Mostrar detalles internos en un error | Páginas propias para 403, 404 y 500, sin trazas | PA-26 |
| Ver páginas privadas con «Atrás» tras cerrar sesión | `Cache-Control: no-store` en `/admin/*` | — |

---

## 5. Decisiones

| Decisión | Por qué |
| --- | --- |
| Apache Derby dentro de la aplicación | Es la base que se ve en clase y no obliga a instalar nada |
| La base vive en la carpeta de Tomcat y no en el WAR | Al volver a desplegar no se pierden los pedidos |
| Filtrar, ordenar y paginar en el servidor | Funciona sin JavaScript y no hay que enviar todo el catálogo al navegador |
| Columna `texto_busqueda` ya normalizada | La opción de Derby que ignora las tildes afecta a toda la base, y en las pruebas daba por iguales `ana-maria@` y `anamaria@` |
| `DECIMAL` y `BigDecimal` para los precios | `double` comete errores de redondeo |
| Baja lógica y nunca borrado | Un pedido antiguo sigue necesitando sus productos |
| Dar de baja una categoría oculta sus productos sin cambiarlos | Al darla de alta, cada producto vuelve como estaba. Si se desactivaran uno a uno, no se sabría cuáles ya estaban de baja |
| Un filtro para todo `/admin/*` | Una pantalla nueva queda protegida aunque su autor lo olvide |
| El nombre repetido se comprueba en el servicio y también en la base | El servicio da un mensaje claro y detecta «ecologico» = «Ecológico». El `UNIQUE` protege si dos personas guardan a la vez |

---

## 6. Pruebas

| Comprobación | Resultado |
| --- | --- |
| Matriz de casos contra la aplicación en Tomcat | 26 de 26 |
| JUnit (DAO, servicios, lectura de parámetros y datos iniciales) | 36 de 36 |
| Funciones de JavaScript (`node --test`) | 27 de 27 |
| Validador HTML del W3C | 0 errores en 13 páginas generadas |
| Anchos de 375 y 1280 px | Sin desplazamiento horizontal |
| Tomcat 10.1.61 | Se despliega y se vuelve a desplegar sin bloquear la base |

De los casos obligatorios (7.1), la Parte A cubre la búsqueda sin resultados, el producto inexistente y el cliente que intenta entrar en administración. El de la cantidad no válida se comprueba en el navegador; la comprobación del servidor corresponde al carrito (Parte B).

---

## 7. Limitaciones

- Cada consulta abre su propia conexión. Con Derby dentro de la aplicación es rápido; con una base en otro servidor haría falta un *pool* de conexiones.
- Derby embebido solo admite una aplicación a la vez: no se puede tener la base abierta en NetBeans mientras Tomcat está en marcha.
- Si dos administradores crean a la vez una categoría con el mismo nombre, el segundo recibe la página de error en lugar de un mensaje. La base no llega a guardar el duplicado.
- Las imágenes de los productos son ficheros del proyecto: no se pueden subir desde la web.

---

## 8. Contribución de la Parte A (Noe)

- **Base común:** proyecto Maven, conexión, creación automática de la base, plantillas de cabecera y pie, páginas de error y filtro de administración.
- **Datos:** `schema.sql`, `data.sql`, `reset.sql` y diagrama entidad-relación.
- **Funcionalidad:** portada, catálogo, ficha y administración de categorías.
- **Pruebas:** JUnit y matriz de casos de la parte.
- **Coordinación:** acuerdos de la Parte 2 (reparto, rutas y datos compartidos en la sesión).

**Uso de IA:** el código, las pruebas y la documentación de esta parte se han generado con un asistente de IA (Claude) siguiendo los acuerdos del grupo.
