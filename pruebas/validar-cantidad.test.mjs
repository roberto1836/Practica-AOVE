// Pruebas de la validación de la cantidad en el navegador (A). Se ejecutan desde la raíz del repo con: node --test
// El resto de la lógica del catálogo está ahora en el servidor y se prueba con JUnit (proyecto/src/test).

import { describe, test } from 'node:test';
import assert from 'node:assert/strict';
import { validarCantidad } from '../proyecto/src/main/webapp/assets/js/catalogo/validar-cantidad.js';

describe('validarCantidad (regla 3.3 del enunciado y CLI-01)', () => {
  test('cantidades válidas → sin error', () => {
    assert.equal(validarCantidad('1', 5), null);
    assert.equal(validarCantidad(' 5 ', 5), null);
  });

  test('vacía, decimal, cero o más que el stock → mensaje de error', () => {
    assert.equal(validarCantidad('', 5), 'Indica cuántas unidades quieres.');
    assert.equal(validarCantidad('1.5', 5), 'La cantidad debe ser un número entero.');
    assert.equal(validarCantidad('0', 5), 'La cantidad mínima es 1.');
    assert.equal(validarCantidad('-2', 5), 'La cantidad mínima es 1.');
    assert.equal(validarCantidad('6', 5), 'Solo quedan 5 unidades.');
    assert.equal(validarCantidad('2', 1), 'Solo queda 1 unidad.');
  });

  test('producto agotado → siempre error', () => {
    assert.equal(validarCantidad('1', 0), 'Este aceite está agotado.');
  });
});
