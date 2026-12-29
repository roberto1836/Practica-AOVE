# Acuerdos del grupo · Oleum (Parte 2)

> **Propuesta de A (Noe), 29 de diciembre.** Falta que B y C la confirmen. Si algo cambia, se cambia aquí primero y se avisa por el grupo.

## 1. Reparto

| | Quién | Rutas | Ficheros |
| --- | --- | --- | --- |
| **A** | Noe | `/`, `/productos`, `/productos/{id}`, `/admin/categorias` | Proyecto Maven, `database/`, `config/`, `ProductoDAO`, `CategoriaDAO`, `CatalogoService`, `CategoriaService`, `FiltroAdmin`, `Usuario`, vistas comunes y de error |
| **B** | Roberto | `/carrito`, `/carrito/items`, `/carrito/items/{id}`, `/pedidos`, `/mis-pedidos`, `/mis-pedidos/{id}`, `/perfil` | `Carrito`, `Pedido`, `LineaPedido`, `PedidoDAO`, `PedidoService` y sus JSP |
| **C** | Carlos | `/registro`, `/login`, `/logout`, `/admin/productos/...`, `/admin/pedidos`, `/admin/pedidos/{id}/estado` | `UsuarioDAO`, `UsuarioService`, filtro de las rutas de cliente y sus JSP |

## 2. Cómo arrancar

1. NetBeans → **Open Project** → carpeta `proyecto/`. JDK 21 o superior y Tomcat 10.1 (o 11).
2. **Run**. La base de datos se crea sola en la carpeta `oleum_bd` de Tomcat, con los datos de prueba.
3. `http://localhost:8080/oleum/`

Para empezar con la base limpia: parar Tomcat y borrar la carpeta `oleum_bd`.

## 3. Dónde va cada cosa

```
proyecto/src/main/java/es/uah/oleum/
  controller/   Servlets y filtros: leen la petición, llaman a un servicio y eligen la vista
  service/      Reglas de negocio. No conocen HTTP ni SQL
  dao/          Interfaz + clase ...DAODerby. El SQL solo está aquí
  model/        Clases con los datos
  config/       Conexión y creación de la base
proyecto/src/main/webapp/
  WEB-INF/views/         JSP (nadie puede abrirlas directamente desde el navegador)
  WEB-INF/views/comun/   cabeza, cabecera, pie y tarjeta de producto
  assets/                CSS, JS e imágenes de la Parte 1
database/                schema.sql, data.sql y reset.sql
```

Vuestras páginas `.html` de la Parte 1 están ahora en `src/main/webapp/`. Cada una pasa a `WEB-INF/views/` como `.jsp` cuando su dueño la convierte; `catalogo.jsp` y `CatalogoServlet` sirven de modelo.

## 4. Lo que cada uno deja a los demás

**En la sesión:**

| Atributo | Lo pone | Qué necesita tener |
| --- | --- | --- |
| `usuario` | C, al iniciar sesión | Un objeto `es.uah.oleum.model.Usuario`, ya creado. `getRol()` devuelve `cliente` o `admin`. Sin el hash de la contraseña |
| `carrito` | B | `getUnidades()`: total de artículos, para el contador de la cabecera |
| `errorCarrito` | B, si rechaza una cantidad | Un `String`. Después redirige a `/productos/{id}`, que lo enseña una vez y lo borra |
| `avisoAdmin` | Cualquier Servlet de `/admin`, tras guardar | Un `String`. `comun/admin-secciones.jsp` lo enseña una vez y lo borra |

**Acceso a administración:** `FiltroAdmin` protege todo `/admin/*`. Sin sesión redirige a `/login`; con rol de cliente da 403. Los Servlets de `/admin` no tienen que comprobarlo otra vez.

**Orden recomendado para C:** primero el login. Hasta que exista, las páginas `/admin/*.html` de la Parte 1 no se pueden abrir, porque el filtro también las protege. Para probar sin login está `herramientas/entrar-como.jsp` (ver README).

**Entre páginas:**

- La ficha envía `POST /carrito/items` con `productoId` y `cantidad`.
- Sin sesión, la ficha enlaza a `/login?volver=/productos/{id}`. `volver` empieza siempre por `/` y no lleva el context path; el login lo añade. Hay que rechazar lo que no empiece por una sola `/`.
- El menú de administración (Productos, Categorías, Pedidos) es `comun/admin-secciones.jsp`, con el parámetro `actual`. `admin/categorias.jsp` enseña cómo se usa.
- `/logout` es siempre un POST. El botón ya está en la cabecera.

**En Java:**

- `ConexionBD.abrir()` da una conexión. Siempre dentro de `try (...)`.
- `ProductoDAO.descontarStock(conexion, productoId, cantidad)` resta existencias dentro de la transacción del pedido. Si devuelve `false`, no quedaba suficiente o el producto ya no está en venta: `rollback()`.
- `AccesoDatosException`: todos los DAO convierten en ella su `SQLException`.
- Al guardar un producto, `texto_busqueda` se rellena con `Texto.normalizar(nombre + " " + productor + " " + origen + " " + variedad)`.

## 5. Normas

- **SQL:** solo `PreparedStatement` con `?`. Nunca pegar datos del usuario al texto de la consulta.
- **JSP:** sin código Java (`<% %>`): está prohibido en `web.xml` y la página no compila. Los datos se escriben con `<c:out>`.
- **Rutas:** en las JSP, siempre con `${pageContext.request.contextPath}` delante.
- **Escrituras:** con POST y terminadas en `sendRedirect` (Post/Redirect/Get).
- **Validación:** la del navegador ayuda; la del servidor decide. Se hacen las dos.
- **Contraseñas:** bcrypt, con `BCrypt.hashpw` y `BCrypt.checkpw`. El correo se guarda en minúsculas.
- **Git:** una rama por persona que sale de `parte-2`. Mensajes en español y en presente.

## 6. Cambios respecto al modelo mínimo del enunciado (6.1)

| Cambio | Por qué |
| --- | --- |
| `producto.descripcion` | La ficha la exige (3.1) y el modelo mínimo no la tiene |
| `producto.texto_busqueda` | Buscar sin tildes ni mayúsculas |
| `categoria.activo` | Las categorías también tienen baja lógica (3.2) |
| `usuario.telefono` | Lo pedía el registro de la Parte 1 |
| `pedido.gastos_envio` y `pedido.metodo_pago` | Los enseñan la confirmación y el detalle del pedido |

## 7. Pendiente de decidir

- [ ] Confirmar el reparto y las fechas.
- [ ] Fecha de entrega en Blackboard: todavía no está publicada.
