export const TIPOS_DIRECCION = [
  { value: 'RESIDENCIAL', label: 'Residencial' },
  { value: 'OFICINA', label: 'Oficina' },
  { value: 'FACTURACION', label: 'Facturación' },
  { value: 'ENTREGA', label: 'Entrega' },
  { value: 'OTRA', label: 'Otra' },
];

export const TIPO_DIRECCION_LABELS = Object.fromEntries(
  TIPOS_DIRECCION.map((item) => [item.value, item.label])
);

export function emptyDireccion(principal = false) {
  return {
    tipo: 'RESIDENCIAL',
    calle: '',
    numero: '',
    sector: '',
    ciudad: '',
    provincia: '',
    codigoPostal: '',
    pais: 'República Dominicana',
    referencia: '',
    principal,
  };
}

export function formatDireccionLinea(dir) {
  if (!dir) return 'Sin dirección registrada';
  return `${dir.calle} #${dir.numero}, ${dir.sector}, ${dir.ciudad}, ${dir.provincia}`;
}

export function validateClienteForm(form) {
  const errors = {};
  if (!form.nombre?.trim()) errors.nombre = 'El nombre es obligatorio';
  if (!form.apellido?.trim()) errors.apellido = 'El apellido es obligatorio';
  if (!form.documentoIdentidad?.trim()) {
    errors.documentoIdentidad = 'El documento de identidad es obligatorio';
  }
  if (!form.correo?.trim()) {
    errors.correo = 'El correo es obligatorio';
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.correo.trim())) {
    errors.correo = 'El correo no tiene un formato válido';
  }
  if (!form.telefono?.trim()) {
    errors.telefono = 'El teléfono es obligatorio';
  } else if (!/^\d{7,15}$/.test(form.telefono.trim())) {
    errors.telefono = 'El teléfono solo puede contener números, sin guiones ni espacios (entre 7 y 15 dígitos)';
  }
  return errors;
}

export function validateDireccionForm(dir) {
  const errors = {};
  if (!dir.tipo) errors.tipo = 'El tipo es obligatorio';
  if (!dir.calle?.trim()) errors.calle = 'La calle es obligatoria';
  if (!dir.numero?.trim()) errors.numero = 'El número es obligatorio';
  if (!dir.sector?.trim()) errors.sector = 'El sector es obligatorio';
  if (!dir.ciudad?.trim()) errors.ciudad = 'La ciudad es obligatoria';
  if (!dir.provincia?.trim()) errors.provincia = 'La provincia es obligatoria';
  if (!dir.pais?.trim()) errors.pais = 'El país es obligatorio';
  return errors;
}

/** Deja solo los dígitos de lo que el usuario escribe en el campo teléfono. */
export function soloDigitos(valor) {
  return (valor ?? '').replace(/\D/g, '');
}
