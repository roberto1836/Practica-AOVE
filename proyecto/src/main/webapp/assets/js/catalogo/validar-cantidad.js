// Regla de la cantidad (3.3 del enunciado): entre 1 y las existencias. Función pura, sin DOM, para poder probarla con Node.
// Aquí solo ayuda al usuario antes de enviar; quien decide es el servidor, que la repite siempre.

// Devuelve el mensaje que se muestra junto al campo, o null si la cantidad es válida (CLI-01).
export function validarCantidad(texto, stock) {
  const limpio = String(texto ?? '').trim();
  if (stock <= 0) return 'Este aceite está agotado.';
  if (limpio === '') return 'Indica cuántas unidades quieres.';
  if (!/^-?\d+$/.test(limpio)) return 'La cantidad debe ser un número entero.';
  const cantidad = Number(limpio);
  if (cantidad < 1) return 'La cantidad mínima es 1.';
  if (cantidad > stock) return stock === 1 ? 'Solo queda 1 unidad.' : `Solo quedan ${stock} unidades.`;
  return null;
}
