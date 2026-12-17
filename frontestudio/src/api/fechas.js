/** Fecha local de hoy en formato yyyy-MM-dd (el que usa <input type="date">). */
export function hoyISO () {
  const hoy = new Date()
  const mes = String(hoy.getMonth() + 1).padStart(2, '0')
  const dia = String(hoy.getDate()).padStart(2, '0')
  return `${hoy.getFullYear()}-${mes}-${dia}`
}
