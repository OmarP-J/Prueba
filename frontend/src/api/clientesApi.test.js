import { afterEach, describe, expect, it, vi } from 'vitest';
import {
  ApiRequestError,
  crearCliente,
  eliminarCliente,
  listarClientes,
} from './clientesApi.js';

describe('clientesApi', () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('construye query params en listarClientes', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: true,
      status: 200,
      json: async () => ({ content: [], page: 1, size: 8, totalElements: 0 }),
    });

    await listarClientes({ search: 'Ana', soloActivos: 'true', page: 1, size: 8 });

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/clientes?search=Ana&soloActivos=true&page=1&size=8',
      expect.objectContaining({ headers: { 'Content-Type': 'application/json' } })
    );
  });

  it('lanza ApiRequestError con fieldErrors cuando el backend responde 400', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: false,
      status: 400,
      json: async () => ({
        message: 'Uno o más campos tienen valores inválidos.',
        fieldErrors: { correo: 'El correo electrónico no tiene un formato válido' },
      }),
    });

    await expect(crearCliente({ correo: 'malo' })).rejects.toMatchObject({
      name: 'ApiRequestError',
      status: 400,
      fieldErrors: { correo: 'El correo electrónico no tiene un formato válido' },
    });
  });

  it('lanza ApiRequestError 409 con el error en el campo telefono cuando el teléfono ya está en uso', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: false,
      status: 409,
      json: async () => ({
        status: 409,
        message: 'Ya existe un cliente registrado con el teléfono: 809-555-1000',
        fieldErrors: { telefono: 'Ya existe un cliente registrado con el teléfono: 809-555-1000' },
      }),
    });

    await expect(crearCliente({ telefono: '809-555-1000' })).rejects.toMatchObject({
      name: 'ApiRequestError',
      status: 409,
      message: 'Ya existe un cliente registrado con el teléfono: 809-555-1000',
      fieldErrors: { telefono: 'Ya existe un cliente registrado con el teléfono: 809-555-1000' },
    });
  });

  it('retorna null en respuestas 204 No Content', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: true,
      status: 204,
    });

    const res = await eliminarCliente(12);
    expect(res).toBeNull();
  });
});
