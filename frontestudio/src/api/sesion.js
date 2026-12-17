import { reactive, readonly } from 'vue'

/**
 * Sesión del usuario: guarda SOLO el token JWT y los datos públicos del
 * usuario (nunca la contraseña). Se usa sessionStorage para que la sesión
 * no sobreviva al cierre del navegador.
 */
const CLAVE = 'drawtatoo.sesion'

const estado = reactive({
  token: null,
  usuario: null,
  expiraEn: 0
})

function guardar () {
  if (estado.token) {
    sessionStorage.setItem(CLAVE, JSON.stringify(estado))
  } else {
    sessionStorage.removeItem(CLAVE)
  }
}

function cargar () {
  try {
    const datos = JSON.parse(sessionStorage.getItem(CLAVE))
    if (datos && datos.token && datos.expiraEn > Date.now()) {
      Object.assign(estado, datos)
    } else {
      sessionStorage.removeItem(CLAVE)
    }
  } catch (e) {
    sessionStorage.removeItem(CLAVE)
  }
}

cargar()

export const sesion = readonly(estado)

export function iniciarSesion ({ token, expiraEnSegundos, usuario }) {
  estado.token = token
  estado.usuario = usuario
  estado.expiraEn = Date.now() + expiraEnSegundos * 1000
  guardar()
}

export function actualizarUsuario (usuario) {
  estado.usuario = usuario
  guardar()
}

export function cerrarSesion () {
  estado.token = null
  estado.usuario = null
  estado.expiraEn = 0
  guardar()
}

export function haySesion () {
  if (estado.token && estado.expiraEn <= Date.now()) {
    cerrarSesion()
  }
  return Boolean(estado.token)
}

export function esAdmin () {
  return haySesion() && estado.usuario && estado.usuario.rol === 'ADMIN'
}
