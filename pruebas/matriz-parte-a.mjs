// Matriz de pruebas de la Parte A contra la aplicación desplegada en Tomcat. Necesita entrar-como.jsp copiada
// en webapps/oleum (herramientas/desplegar-tomcat.ps1 -Desarrollo) y los datos iniciales de data.sql.
//   node pruebas/matriz-parte-a.mjs            comprueba y enseña el resultado
//   node pruebas/matriz-parte-a.mjs --guardar  además escribe memoria/parte-2/matriz-pruebas-a.md

import { mkdirSync, writeFileSync } from 'node:fs';

const BASE = process.env.OLEUM_URL ?? 'http://localhost:8080/oleum';
const casos = [];

// Un navegador muy simple: guarda la cookie de sesión y no sigue las redirecciones, para poder comprobarlas.
class Navegador {
  cookie = '';

  async pedir(ruta, datos) {
    const respuesta = await fetch(BASE + ruta, {
      method: datos ? 'POST' : 'GET',
      body: datos ? new URLSearchParams(datos) : undefined,
      headers: this.cookie ? { cookie: this.cookie } : {},
      redirect: 'manual',
    });
    const nueva = respuesta.headers.get('set-cookie');
    if (nueva) this.cookie = nueva.split(';')[0];
    const texto = await respuesta.text();
    return {
      codigo: respuesta.status,
      destino: respuesta.headers.get('location') ?? '',
      texto,
      // Nombres de los productos en el orden en que salen.
      productos: [...texto.matchAll(/tarjeta-producto__enlace"[^>]*>([^<]+)</g)].map((x) => x[1]),
      contador: (texto.match(/resultados__contador">\s*([^<]+?)\s*</) ?? [])[1] ?? '',
    };
  }
}

async function caso(id, requisito, pasos, esperado, comprobar) {
  let obtenido;
  let correcto = false;
  try {
    [correcto, obtenido] = await comprobar();
  } catch (error) {
    obtenido = `Error: ${error.message}`;
  }
  casos.push({ id, requisito, pasos, esperado, obtenido, correcto });
}

const visitante = new Navegador();
const cliente = new Navegador();
const admin = new Navegador();
await cliente.pedir('/entrar-como.jsp?rol=cliente');
await admin.pedir('/entrar-como.jsp?rol=admin');
const DESC = 'Aceites de producción muy corta.';

// --- Inicio y catálogo ---
await caso('PA-01', '3.1 · VIS-01', 'Abrir `/`', '4 destacados, uno por categoría, y 4 accesos por categoría', async () => {
  const r = await visitante.pedir('/');
  const categorias = (r.texto.match(/tarjeta-categoria__enlace/g) ?? []).length;
  return [r.codigo === 200 && r.productos.length === 4 && categorias === 4, `${r.productos.length} destacados y ${categorias} categorías`];
});
await caso('PA-02', '3.1 · VIS-02', '`GET /productos`', '9 tarjetas de 19 aceites, en 3 páginas', async () => {
  const r = await visitante.pedir('/productos');
  return [r.productos.length === 9 && r.contador.includes('19 aceites'), `${r.productos.length} tarjetas · «${r.contador}»`];
});
await caso('PA-03', '3.1 · VIS-03', 'Buscar `magina`, sin tilde', 'Los 4 aceites de DOP Sierra Mágina', async () => {
  const r = await visitante.pedir('/productos?q=magina');
  return [r.productos.length === 4, r.productos.join(', ')];
});
await caso('PA-04', '3.1 · VIS-04 a 06', '`?categoria=1&categoria=2&variedad=Picual&min=18.95&max=23.40&orden=precio-asc`', 'Solo los que cumplen todo, con los extremos del precio incluidos y del más barato al más caro', async () => {
  const r = await visitante.pedir('/productos?categoria=1&categoria=2&variedad=Picual&min=18.95&max=23.40&orden=precio-asc');
  return [r.productos.join() === 'Primer Día Picual,Eco Picual Tres Fuentes', r.productos.join(', ')];
});
await caso('PA-05', '7.1', 'Buscar `girasol`', 'Página normal con «Ningún aceite coincide con los filtros»', async () => {
  const r = await visitante.pedir('/productos?q=girasol');
  return [r.codigo === 200 && r.contador.startsWith('Ningún aceite'), `${r.codigo} · «${r.contador}»`];
});
await caso('PA-06', '7 (validación)', '`?min=30&max=10`', 'Error junto a los campos, valores conservados y sin filtrar por precio', async () => {
  const r = await visitante.pedir('/productos?min=30&max=10');
  const ok = r.texto.includes('no puede ser mayor') && r.texto.includes('value="30"') && r.texto.includes('value="10"') && r.contador.includes('19');
  return [ok, ok ? 'Mensaje, 30 y 10 siguen escritos y salen 19 aceites' : 'No coincide'];
});
await caso('PA-07', '7 (validación)', '`?pagina=99&categoria=abc&orden=x`', 'Se ignora lo que no vale y se enseña la última página', async () => {
  const r = await visitante.pedir('/productos?pagina=99&categoria=abc&orden=x');
  return [r.codigo === 200 && r.texto.includes('página 3 de 3'), `${r.codigo} · página 3 de 3`];
});
await caso('PA-08', '7 (salida)', "Buscar `<script>alert(1)</script>`", 'Se ve como texto y no se ejecuta', async () => {
  const r = await visitante.pedir('/productos?q=%3Cscript%3Ealert(1)%3C/script%3E');
  const ok = !r.texto.includes('<script>alert') && r.texto.includes('&lt;script&gt;alert(1)');
  return [ok, ok ? 'Escapado como `&lt;script&gt;`' : 'Sale sin escapar'];
});
await caso('PA-09', '7 (SQL)', "Buscar `' OR '1'='1`", 'Ningún resultado: el texto no se interpreta como SQL', async () => {
  const r = await visitante.pedir("/productos?q=%27%20OR%20%271%27%3D%271");
  return [r.codigo === 200 && r.productos.length === 0, `${r.codigo} · ${r.productos.length} productos`];
});

// --- Ficha ---
await caso('PA-10', '3.1 · VIS-11', '`GET /productos/3`', 'Descripción, origen, variedad, formato, precio y existencias', async () => {
  const r = await visitante.pedir('/productos/3');
  const ok = ['Picudo recogido', 'DOP Priego de Córdoba', '750 ml', '24,90', '15 unidades'].every((x) => r.texto.includes(x));
  return [r.codigo === 200 && ok, ok ? 'Todos los datos, con el precio 24,90 €' : 'Falta algún dato'];
});
await caso('PA-11', '7.1', '`/productos/999`, `/productos/abc` y `/productos/20` (de baja)', '404 con página propia en los tres', async () => {
  const codigos = [];
  for (const id of ['999', 'abc', '20']) codigos.push((await visitante.pedir(`/productos/${id}`)).codigo);
  return [codigos.every((x) => x === 404), codigos.join(', ')];
});
await caso('PA-12', 'VIS-12', 'Abrir la ficha 3 sin sesión', 'No hay formulario de compra: enlace al login que vuelve a la ficha', async () => {
  const r = await visitante.pedir('/productos/3');
  const ok = !r.texto.includes('campo-cantidad') && /login\?volver=%2fproductos%2f3/i.test(r.texto);
  return [ok, ok ? 'Enlace a `/login?volver=/productos/3`' : 'No coincide'];
});
await caso('PA-13', '3.3', 'Abrir la ficha 9 (9 unidades) como cliente', 'Formulario con cantidad entre 1 y 9', async () => {
  const r = await cliente.pedir('/productos/9');
  const ok = r.texto.includes('min="1" max="9"') && r.texto.includes('/carrito/items');
  return [ok, ok ? '`min="1" max="9"`' : 'No coincide'];
});
await caso('PA-14', 'CLI-01', 'Abrir la ficha 4 (agotado) como cliente', 'Aviso de agotado y sin formulario', async () => {
  const r = await cliente.pedir('/productos/4');
  const ok = r.texto.includes('está agotado') && !r.texto.includes('campo-cantidad');
  return [ok, ok ? 'Aviso y sin formulario' : 'No coincide'];
});

// --- Acceso a administración ---
await caso('PA-15', '3.2 · 7', '`GET /admin/categorias` sin sesión', 'Redirección al login, recordando la página', async () => {
  const r = await visitante.pedir('/admin/categorias');
  return [r.codigo === 302 && r.destino.includes('/login?volver=%2Fadmin%2Fcategorias'), `${r.codigo} → \`${r.destino}\``];
});
await caso('PA-16', '7.1', '`GET /admin/categorias` como cliente', '403, acceso restringido', async () => {
  const r = await cliente.pedir('/admin/categorias');
  return [r.codigo === 403 && r.texto.includes('Acceso restringido'), `${r.codigo} con página propia`];
});
await caso('PA-17', '7.1', '`POST /admin/categorias/1/estado` con `activo=false` como cliente', '403 y la categoría sigue activa', async () => {
  const r = await cliente.pedir('/admin/categorias/1/estado', { activo: 'false' });
  const ficha = await visitante.pedir('/productos/1');
  return [r.codigo === 403 && ficha.codigo === 200, `${r.codigo}; el producto 1 sigue a la venta`];
});

// --- Administración de categorías ---
await caso('PA-18', '3.2', '`GET /admin/categorias` como administrador', 'Las 4 categorías con sus productos activos', async () => {
  const r = await admin.pedir('/admin/categorias');
  const filas = (r.texto.match(/data-etiqueta="ID"/g) ?? []).length;
  return [r.codigo === 200 && filas === 4, `${filas} categorías`];
});
await caso('PA-19', '7 (validación)', 'Crear con nombre `ab` y descripción vacía, saltándose el navegador', 'Un mensaje por campo, sin guardar y sin perder lo escrito', async () => {
  const r = await admin.pedir('/admin/categorias', { nombre: 'ab', descripcion: '' });
  const ok = r.codigo === 400 && r.texto.includes('entre 3 y 60') && r.texto.includes('entre 10 y 300') && r.texto.includes('value="ab"');
  return [ok, `${r.codigo} con los dos mensajes`];
});
await caso('PA-20', '6.1 (único)', 'Crear `ecologico`, que ya existe como «Ecológico»', 'Error de nombre repetido', async () => {
  const r = await admin.pedir('/admin/categorias', { nombre: 'ecologico', descripcion: DESC });
  return [r.codigo === 400 && r.texto.includes('Ya existe'), `${r.codigo} · «Ya existe una categoría con ese nombre.»`];
});
let idNueva;
await caso('PA-21', '3.2 · 4.1', 'Crear «Edición limitada»', 'Redirección al listado, con el aviso una sola vez', async () => {
  const r = await admin.pedir('/admin/categorias', { nombre: 'Edición limitada', descripcion: DESC });
  const primera = await admin.pedir('/admin/categorias');
  const segunda = await admin.pedir('/admin/categorias');
  idNueva = (primera.texto.match(/categorias\/(\d+)">Editar<span[^>]*> Edición limitada/) ?? [])[1];
  const ok = r.codigo === 302 && primera.texto.includes('«Edición limitada» creada') && !segunda.texto.includes('creada') && idNueva;
  return [Boolean(ok), `${r.codigo} al listado; aviso solo la primera vez`];
});
await caso('PA-22', '3.2', 'Cambiar su nombre a «Edición especial»', 'El cambio se ve en el listado y en el catálogo', async () => {
  const r = await admin.pedir(`/admin/categorias/${idNueva}`, { nombre: 'Edición especial', descripcion: DESC });
  const listado = await admin.pedir('/admin/categorias');
  const catalogo = await visitante.pedir('/productos');
  const ok = r.codigo === 302 && listado.texto.includes('<strong>Edición especial') && catalogo.texto.includes('Edición especial');
  return [ok, ok ? 'Se ve en los dos sitios' : 'No coincide'];
});
await caso('PA-23', '3.2 (baja lógica)', 'Dar de baja «Cosecha temprana»', 'Sus productos salen de la tienda: el catálogo baja de 19 a 14', async () => {
  const r = await admin.pedir('/admin/categorias/1/estado', { activo: 'false' });
  const catalogo = await visitante.pedir('/productos');
  const ficha = await visitante.pedir('/productos/1');
  return [r.codigo === 302 && catalogo.contador.includes('14 aceites') && ficha.codigo === 404, `«${catalogo.contador}» y la ficha 1 da ${ficha.codigo}`];
});
await caso('PA-24', '3.2 (baja lógica)', 'Volver a darla de alta', 'Los productos vuelven', async () => {
  await admin.pedir('/admin/categorias/1/estado', { activo: 'true' });
  const catalogo = await visitante.pedir('/productos');
  return [catalogo.contador.includes('19 aceites'), `«${catalogo.contador}»`];
});
await caso('PA-25', '6.2 (GET no modifica)', '`GET /admin/categorias/1/estado?activo=false`', '404 y nada cambia', async () => {
  const r = await admin.pedir('/admin/categorias/1/estado?activo=false');
  const ficha = await visitante.pedir('/productos/1');
  return [r.codigo === 404 && ficha.codigo === 200, `${r.codigo}; la categoría sigue activa`];
});
await caso('PA-26', '7 (errores)', '`GET /admin/categorias/999` y `/no-existe`', '404 sin trazas de Java', async () => {
  const a = await admin.pedir('/admin/categorias/999');
  const b = await visitante.pedir('/no-existe');
  const limpio = ![a, b].some((r) => /Exception|at org\.|at es\./.test(r.texto));
  return [a.codigo === 404 && b.codigo === 404 && limpio, `${a.codigo} y ${b.codigo}, sin trazas`];
});
// La categoría creada queda de baja para no ensuciar la tienda: desde la web no se borra nada.
if (idNueva) await admin.pedir(`/admin/categorias/${idNueva}/estado`, { activo: 'false' });

// --- Resultado ---
casos.forEach((c) => console.log(`${c.correcto ? 'OK   ' : 'FALLO'} ${c.id}  ${c.obtenido}`));
const bien = casos.filter((c) => c.correcto).length;
console.log(`\n${bien} de ${casos.length} correctas`);

if (process.argv.includes('--guardar')) {
  const celda = (texto) => String(texto).replaceAll('|', '\\|').replaceAll(BASE, '');
  const filas = casos.map((c) => `| ${c.id} | ${c.requisito} | ${celda(c.pasos)} | ${celda(c.esperado)} | ${c.correcto ? '✔' : '✘'} ${celda(c.obtenido)} |`);
  mkdirSync('memoria/parte-2', { recursive: true });
  writeFileSync('memoria/parte-2/matriz-pruebas-a.md', `# Matriz de pruebas · Parte A (inicio, catálogo, ficha y categorías)

Generada por \`pruebas/matriz-parte-a.mjs\` contra la aplicación desplegada en Tomcat 10.1.61, con los datos iniciales de \`database/data.sql\`. Resultado: **${bien} de ${casos.length} correctas**. La sesión se abre con \`herramientas/entrar-como.jsp\` hasta que esté el inicio de sesión.

La columna «Requisito» remite al apartado del enunciado o a la historia de usuario.

| Id | Requisito | Datos y pasos | Resultado esperado | Resultado obtenido |
| --- | --- | --- | --- | --- |
${filas.join('\n')}
`);
}
process.exitCode = bien === casos.length ? 0 : 1;
