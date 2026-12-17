import { apiFetch } from './cliente'

/** Endpoints de la API agrupados por recurso. */

export const authApi = {
  login: (email, password) => apiFetch('/auth/login', { method: 'POST', body: { email, password } })
}

export const clientesApi = {
  registrar: (datos) => apiFetch('/clientes', { method: 'POST', body: datos }),
  obtener: (id) => apiFetch(`/clientes/${id}`),
  actualizar: (datos) => apiFetch('/clientes', { method: 'PUT', body: datos })
}

export const tatuadoresApi = {
  listar: (filtros) => apiFetch('/tatuadores', { params: filtros }),
  obtener: (id) => apiFetch(`/tatuadores/${id}`)
}

export const tatuajesApi = {
  obtener: (id) => apiFetch(`/tatuajes/${id}`),
  crear: (datos) => apiFetch('/tatuajes', { method: 'POST', body: datos }),
  actualizar: (datos) => apiFetch('/tatuajes', { method: 'PUT', body: datos }),
  calcularPrecio: (color, tamano) =>
    apiFetch('/tatuajes/calcularPrecio', { method: 'POST', body: { color, tamano } })
}

export const citasApi = {
  misCitas: () => apiFetch('/citas'),
  fechasOcupadas: (idTatuador) => apiFetch('/citas/ocupadas', { params: { tatuador: idTatuador } }),
  crear: (datos) => apiFetch('/citas', { method: 'POST', body: datos }),
  actualizar: (datos) => apiFetch('/citas', { method: 'PUT', body: datos }),
  cancelar: (id) => apiFetch(`/citas/${id}`, { method: 'DELETE' })
}

export const imagenesApi = {
  listar: (filtros) => apiFetch('/imagenes', { params: filtros })
}
