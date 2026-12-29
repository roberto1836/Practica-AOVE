// Mejoras del catálogo en el navegador. Filtrar, ordenar y paginar lo hace el servidor (GET /productos);
// si este fichero no carga, la página funciona igual.

const formulario = document.getElementById('formulario-filtros');
const botonFiltros = document.getElementById('alternar-filtros');

// En móvil los filtros ocuparían toda la pantalla, así que se abren y cierran con este botón.
botonFiltros.addEventListener('click', () => {
  const abierto = botonFiltros.getAttribute('aria-expanded') === 'true';
  botonFiltros.setAttribute('aria-expanded', String(!abierto));
});

// Quita del envío los campos vacíos y el orden por defecto, para que la URL quede corta:
// /productos?q=picual en vez de /productos?q=picual&min=&max=&orden=relevancia
formulario.addEventListener('formdata', (evento) => {
  const datos = evento.formData;
  ['q', 'min', 'max'].forEach((nombre) => {
    if (datos.get(nombre)?.trim() === '') datos.delete(nombre);
  });
  if (datos.get('orden') === 'relevancia') datos.delete('orden');
});
