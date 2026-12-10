const API_BASE = (import.meta.env?.VITE_API_URL || '').replace(/\/$/, '');

export class ApiRequestError extends Error {
  constructor(message, status, fieldErrors = {}) {
    super(message);
    this.name = 'ApiRequestError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    ...options,
  });

  if (response.status === 204) {
    return null;
  }

  const data = await response.json().catch(() => null);

  if (!response.ok) {
    throw new ApiRequestError(
      data?.message || `Error HTTP ${response.status}`,
      response.status,
      data?.fieldErrors || {}
    );
  }

  return data;
}

export function listarClientes({ search = '', soloActivos = '', page = 0, size = 10 } = {}) {
  const params = new URLSearchParams();
  if (search.trim()) params.set('search', search.trim());
  if (soloActivos !== '' && soloActivos !== null && soloActivos !== undefined) {
    params.set('soloActivos', String(soloActivos));
  }
  params.set('page', String(page));
  params.set('size', String(size));
  return request(`/api/clientes?${params.toString()}`);
}

export function obtenerCliente(id) {
  return request(`/api/clientes/${id}`);
}

export function crearCliente(payload) {
  return request('/api/clientes', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}

export function actualizarCliente(id, payload) {
  return request(`/api/clientes/${id}`, {
    method: 'PUT',
    body: JSON.stringify(payload),
  });
}

export function eliminarCliente(id) {
  return request(`/api/clientes/${id}`, {
    method: 'DELETE',
  });
}

export function agregarDireccion(clienteId, payload) {
  return request(`/api/clientes/${clienteId}/direcciones`, {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}

export function actualizarDireccion(clienteId, direccionId, payload) {
  return request(`/api/clientes/${clienteId}/direcciones/${direccionId}`, {
    method: 'PUT',
    body: JSON.stringify(payload),
  });
}

export function marcarDireccionPrincipal(clienteId, direccionId) {
  return request(`/api/clientes/${clienteId}/direcciones/${direccionId}/principal`, {
    method: 'PATCH',
  });
}

export function eliminarDireccion(clienteId, direccionId) {
  return request(`/api/clientes/${clienteId}/direcciones/${direccionId}`, {
    method: 'DELETE',
  });
}
