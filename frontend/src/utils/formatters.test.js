import { describe, expect, it } from 'vitest';
import {
  emptyDireccion,
  formatDireccionLinea,
  validateClienteForm,
  validateDireccionForm,
} from './formatters.js';

describe('formatters y validaciones', () => {
  it('formatea correctamente una dirección', () => {
    const linea = formatDireccionLinea({
      calle: 'Av. Winston Churchill',
      numero: '100',
      sector: 'Piantini',
      ciudad: 'Santo Domingo',
      provincia: 'Distrito Nacional',
    });
    expect(linea).toBe('Av. Winston Churchill #100, Piantini, Santo Domingo, Distrito Nacional');
  });

  it('valida campos requeridos de cliente y formato de correo', () => {
    const errors = validateClienteForm({
      nombre: '',
      apellido: 'Pérez',
      documentoIdentidad: '',
      correo: 'invalido',
      telefono: '809-555-0000',
    });

    expect(errors.nombre).toBeDefined();
    expect(errors.documentoIdentidad).toBeDefined();
    expect(errors.correo).toBeDefined();
    expect(errors.apellido).toBeUndefined();
  });

  it('valida campos requeridos de dirección', () => {
    const base = emptyDireccion(true);
    const errors = validateDireccionForm(base);
    expect(errors.calle).toBeDefined();
    expect(errors.numero).toBeDefined();
    expect(errors.pais).toBeUndefined();
  });
});
