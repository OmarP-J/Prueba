import { describe, expect, it } from 'vitest';
import {
  emptyDireccion,
  soloDigitos,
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
      telefono: '8095550000',
    });

    expect(errors.nombre).toBeDefined();
    expect(errors.documentoIdentidad).toBeDefined();
    expect(errors.correo).toBeDefined();
    expect(errors.apellido).toBeUndefined();
  });

  it('el teléfono solo acepta números', () => {
    const base = {
      nombre: 'Ana',
      apellido: 'Pérez',
      documentoIdentidad: '001',
      correo: 'ana@oriontek.do',
    };
    expect(validateClienteForm({ ...base, telefono: '8095550000' }).telefono).toBeUndefined();
    expect(validateClienteForm({ ...base, telefono: '809-555-0000' }).telefono).toMatch(/solo puede contener números/);
    expect(validateClienteForm({ ...base, telefono: '809 555 0000' }).telefono).toBeDefined();
    expect(validateClienteForm({ ...base, telefono: '(809)5550000' }).telefono).toBeDefined();
    expect(validateClienteForm({ ...base, telefono: '123' }).telefono).toBeDefined();
  });

  it('soloDigitos elimina guiones, espacios y otros símbolos', () => {
    expect(soloDigitos('(809) 555-0000')).toBe('8095550000');
    expect(soloDigitos('abc')).toBe('');
    expect(soloDigitos(undefined)).toBe('');
  });

  it('valida campos requeridos de dirección', () => {
    const base = emptyDireccion(true);
    const errors = validateDireccionForm(base);
    expect(errors.calle).toBeDefined();
    expect(errors.numero).toBeDefined();
    expect(errors.pais).toBeUndefined();
  });
});
