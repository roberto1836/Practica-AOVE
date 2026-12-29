// Ficha de producto: botones − y + y aviso si la cantidad no es válida antes de enviar el formulario.
// El formulario solo existe para un cliente con sesión y un producto con existencias; si no está, no hay nada que hacer.

import { validarCantidad } from '../catalogo/validar-cantidad.js';

const formulario = document.querySelector('.formulario-compra');

function prepararCompra() {
  const campo = document.getElementById('campo-cantidad');
  const mensajeError = document.getElementById('error-cantidad');
  const [botonQuitar, botonAnadir] = formulario.querySelectorAll('.formulario-compra__cambiar');
  // El servidor escribe las existencias en el atributo max del campo.
  const stock = Number(campo.max);

  function mostrarError(texto) {
    mensajeError.textContent = texto;
    campo.setAttribute('aria-invalid', 'true');
  }

  function limpiarError() {
    mensajeError.textContent = '';
    campo.removeAttribute('aria-invalid');
  }

  // En los límites, los botones explican el motivo en vez de desactivarse: un botón desactivado pierde el foco.
  function cambiarCantidad(diferencia) {
    const actual = Number.parseInt(campo.value, 10);
    const nueva = (Number.isNaN(actual) ? 1 : actual) + diferencia;
    const error = validarCantidad(String(nueva), stock);
    if (error === null) {
      campo.value = String(nueva);
      limpiarError();
    } else {
      mostrarError(error);
    }
  }

  // Sin esto saldría el globo del navegador en vez de nuestro mensaje. Se hace aquí, y no en la JSP,
  // para que sin JavaScript siga funcionando la validación propia del navegador.
  formulario.noValidate = true;

  botonQuitar.addEventListener('click', () => cambiarCantidad(-1));
  botonAnadir.addEventListener('click', () => cambiarCantidad(1));
  campo.addEventListener('input', limpiarError);

  formulario.addEventListener('submit', (evento) => {
    const error = validarCantidad(campo.value, stock);
    if (error !== null) {
      evento.preventDefault();
      mostrarError(error);
      campo.focus();
    }
  });
}

if (formulario !== null) {
  prepararCompra();
}
