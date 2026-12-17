import { sesion, cerrarSesion } from './sesion'

/** URL base de la API, configurable con VUE_APP_API_URL (.env*). */
// Sin variable definida se usa una ruta relativa (útil detrás de un proxy inverso).
export const API_URL = (process.env.VUE_APP_API_URL || '/tiendaTattoos').replace(/\/+$/, '')

/** Error de la API con el mensaje del backend y, si los hay, los errores por campo. */
export class ApiError extends Error {
  constructor (status, mensaje, errores = {}) {
    super(mensaje)
    this.name = 'ApiError'
    this.status = status
    this.errores = errores || {}
  }

  /** Mensaje listo para mostrar, incluyendo los errores de cada campo. */
  get detalle () {
    const campos = Object.values(this.errores)
    return campos.length ? `${this.message}: ${campos.join('. ')}` : this.message
  }
}

const MENSAJES_POR_ESTADO = {
  401: 'Tu sesión no es válida o ha caducado. Vuelve a iniciar sesión.',
  403: 'No tienes permiso para realizar esta acción.',
  404: 'El recurso solicitado no existe.',
  409: 'La operación entra en conflicto con datos existentes.'
}

/**
 * Cliente HTTP único de la aplicación: añade la URL base, el JSON y el token
 * Bearer, y convierte cualquier respuesta de error en un ApiError.
 */
export async function apiFetch (ruta, { method = 'GET', body, params } = {}) {
  // Admite URL absoluta (http://...) o relativa al propio front (/api).
  const url = new URL(API_URL + ruta, window.location.origin)
  if (params) {
    Object.entries(params)
      .filter(([, valor]) => valor !== undefined && valor !== null && valor !== '')
      .forEach(([clave, valor]) => url.searchParams.append(clave, valor))
  }

  const headers = { Accept: 'application/json' }
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  if (sesion.token) headers.Authorization = `Bearer ${sesion.token}`

  let respuesta
  try {
    respuesta = await fetch(url, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined
    })
  } catch (e) {
    throw new ApiError(0, 'No se pudo conectar con el servidor. Comprueba que el backend está en marcha.')
  }

  if (respuesta.status === 204) return null

  const texto = await respuesta.text()
  let datos = null
  if (texto) {
    try {
      datos = JSON.parse(texto)
    } catch (e) {
      datos = texto
    }
  }

  if (!respuesta.ok) {
    if (respuesta.status === 401 && sesion.token) cerrarSesion()
    const mensaje = (datos && (datos.mensaje || datos.error)) ||
      MENSAJES_POR_ESTADO[respuesta.status] ||
      `Error ${respuesta.status} en la petición`
    throw new ApiError(respuesta.status, mensaje, datos && datos.errores)
  }
  return datos
}
