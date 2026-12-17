<template>
    <div id="containerUser">
        <h1 class="tituloPag">Hola, {{ usuario.nombre }}</h1>
        <div class="botonLogout">
            <button @click="salir">Cerrar sesión</button>
        </div>
        <div class="fondoCitas">
            <div class="listadoCitas">
                <h2>Mis citas</h2>
                <p v-if="mensaje" class="mensajeOk" role="status">{{ mensaje }}</p>
                <p v-if="error" class="mensajeError" role="alert">{{ error }}</p>
                <p v-if="!cargando && citas.length === 0">Todavía no tienes citas. Puedes pedir una desde la sección Tatuadores.</p>
                <table v-if="citas.length">
                    <tr>
                        <th>Id Cita</th>
                        <th>Fecha</th>
                        <th>Tatuador</th>
                        <th>Descripción</th>
                        <th>Tamaño</th>
                        <th>Precio</th>
                        <th>Estado</th>
                        <th>Acciones</th>
                    </tr>
                    <tr class="citas" v-for="item in citas" :key="item.idCitas">
                        <td>{{ item.idCitas }}</td>
                        <td>{{ item.fecha }}</td>
                        <td>{{ nombreTatuador(item.idTatuador) }}</td>
                        <td>{{ item.tatuaje ? item.tatuaje.descripcion : '' }}</td>
                        <td>{{ item.tatuaje ? item.tatuaje.tamano + ' cm' : '' }}</td>
                        <td>{{ item.tatuaje ? item.tatuaje.precio + ' €' : '' }}</td>
                        <td>{{ item.activo ? 'Activa' : 'Cancelada' }}</td>
                        <td>
                            <template v-if="esModificable(item)">
                                <button type="button" @click="mostrarFormuEdit(item)">Editar</button>
                                <button type="button" @click="cancelar(item)">Cancelar</button>
                            </template>
                        </td>
                    </tr>
                </table>
                <form v-if="seleccionada" class="formularioEditCita" @submit.prevent="editarCita">
                    <h3>Editar cita {{ seleccionada.idCitas }}</h3>
                    <label for="tatuador">Tatuador:</label> <br>
                    <select name="tatuador" id="tatuador" v-model="formulario.idTatuador" required>
                        <option v-for="item in tatuadoresActivos" :key="item.idTatuadores" :value="item.idTatuadores">{{ item.nombre }} {{ item.apellidos }}</option>
                    </select> <br><br>
                    <label for="fecha">Nueva Fecha:</label><br>
                    <input type="date" name="fecha" id="fecha" required v-model="formulario.fecha" :min="fechaHoy"> <br>
                    <span v-if="fechaOcupada" class="mensajeError">Ese día el tatuador ya tiene cita.</span><br>

                    <template v-if="tatuajeEditable">
                        <label for="descrip">Descripción:</label><br>
                        <textarea name="descrip" id="descrip" cols="33" rows="3" v-model.trim="formulario.descripcion" maxlength="45" required></textarea> <br><br>
                        <label for="tamano">Tamaño (cm):</label><br>
                        <input type="number" id="tamano" required v-model.number="formulario.tamano" min="0.1" step="0.1"> <br><br>
                        <label for="color">Color:</label><br>
                        <input type="checkbox" name="color" id="color" v-model="formulario.color"> <br><br>
                    </template>
                    <p v-else>El diseño de esta cita es del catálogo del estudio y no se puede modificar.</p>
                    <button type="submit" class="editCita" :disabled="enviando || fechaOcupada">Guardar cambios</button>
                    <button type="button" class="editCita" @click="seleccionada = null">Cerrar</button>
                </form>
            </div>
        </div>
    </div>
</template>

<script>
    import { citasApi, tatuadoresApi, tatuajesApi } from '../api/servicios'
    import { sesion, cerrarSesion } from '../api/sesion'
    import { hoyISO } from '../api/fechas'

    export default {
        name: 'UserVista',
        data () {
            return {
                fechaHoy: hoyISO(),
                citas: [],
                tatuadores: [],
                fechasOcupadas: [],
                seleccionada: null,
                formulario: { fecha: '', idTatuador: null, descripcion: '', tamano: null, color: false },
                cargando: false,
                enviando: false,
                mensaje: '',
                error: ''
            }
        },
        computed: {
            usuario () {
                return sesion.usuario || {}
            },
            tatuadoresActivos () {
                return this.tatuadores.filter(t => t.activo)
            },
            tatuajeEditable () {
                const tatuaje = this.seleccionada && this.seleccionada.tatuaje
                return Boolean(tatuaje) && tatuaje.idCreador === this.usuario.idClientes
            },
            fechaOcupada () {
                if (!this.seleccionada || !this.formulario.fecha) return false
                const sinCambios = this.formulario.fecha === this.seleccionada.fecha &&
                    this.formulario.idTatuador === this.seleccionada.idTatuador
                return !sinCambios && this.fechasOcupadas.includes(this.formulario.fecha)
            }
        },
        watch: {
            'formulario.idTatuador' (id) {
                this.cargarFechasOcupadas(id)
            }
        },
        methods: {
            async cargar () {
                this.cargando = true
                this.error = ''
                try {
                    const [citas, tatuadores] = await Promise.all([citasApi.misCitas(), tatuadoresApi.listar()])
                    this.tatuadores = tatuadores
                    // Se piden en paralelo los tatuajes de cada cita (un id distinto por cita).
                    const ids = [...new Set(citas.map(c => c.idTatuaje))]
                    const tatuajes = await Promise.all(ids.map(id => tatuajesApi.obtener(id).catch(() => null)))
                    const porId = Object.fromEntries(tatuajes.filter(Boolean).map(t => [t.idTatuajes, t]))
                    this.citas = citas.map(c => ({ ...c, tatuaje: porId[c.idTatuaje] || null }))
                } catch (e) {
                    this.error = e.message
                    if (e.status === 401) this.$router.push({ name: 'Login' })
                } finally {
                    this.cargando = false
                }
            },
            async cargarFechasOcupadas (idTatuador) {
                if (!idTatuador) {
                    this.fechasOcupadas = []
                    return
                }
                try {
                    this.fechasOcupadas = await citasApi.fechasOcupadas(idTatuador)
                } catch (e) {
                    this.fechasOcupadas = []
                }
            },
            nombreTatuador (id) {
                const tatuador = this.tatuadores.find(t => t.idTatuadores === id)
                return tatuador ? tatuador.nombre : ''
            },
            esModificable (cita) {
                return cita.activo && cita.fecha >= this.fechaHoy
            },
            mostrarFormuEdit (cita) {
                this.mensaje = ''
                this.error = ''
                this.seleccionada = cita
                this.formulario = {
                    fecha: cita.fecha,
                    idTatuador: cita.idTatuador,
                    descripcion: cita.tatuaje ? cita.tatuaje.descripcion : '',
                    tamano: cita.tatuaje ? cita.tatuaje.tamano : null,
                    color: cita.tatuaje ? cita.tatuaje.color === 1 : false
                }
            },
            async editarCita () {
                this.mensaje = ''
                this.error = ''
                if (this.formulario.fecha < this.fechaHoy) {
                    this.error = 'La fecha no puede estar en el pasado'
                    return
                }
                this.enviando = true
                try {
                    // Primero la cita: si da conflicto (409) el diseño no se modifica
                    await citasApi.actualizar({
                        idCitas: this.seleccionada.idCitas,
                        fecha: this.formulario.fecha,
                        idTatuador: this.formulario.idTatuador,
                        idTatuaje: this.seleccionada.idTatuaje,
                        activo: true
                    })
                    if (this.tatuajeEditable) {
                        await tatuajesApi.actualizar({
                            idTatuajes: this.seleccionada.idTatuaje,
                            descripcion: this.formulario.descripcion,
                            color: this.formulario.color ? 1 : 0,
                            tamano: this.formulario.tamano
                        })
                    }
                    this.mensaje = 'Cita editada correctamente. ¡Muchas gracias!'
                    this.seleccionada = null
                    await this.cargar()
                } catch (e) {
                    this.error = e.detalle || e.message
                } finally {
                    this.enviando = false
                }
            },
            async cancelar (cita) {
                this.mensaje = ''
                this.error = ''
                try {
                    await citasApi.cancelar(cita.idCitas)
                    this.mensaje = `Cita del ${cita.fecha} cancelada.`
                    if (this.seleccionada && this.seleccionada.idCitas === cita.idCitas) this.seleccionada = null
                    await this.cargar()
                } catch (e) {
                    this.error = e.detalle || e.message
                }
            },
            salir () {
                cerrarSesion()
                this.$router.push({ name: 'Login' })
            }
        },
        created () {
            this.cargar()
        }
    }
</script>

<style>

.fondoCitas{
    background-color: rgba(51, 51, 51, 0.8);
    margin-bottom: 21%;
}

.listadoCitas{
    width: 70%;
    background-color: rgba(248, 212, 197, 0.8);
    margin: auto;
    padding: 2%;
    display: flex;
    flex-direction: column;
    align-items: center;
}

.listadoCitas h2{
    text-align: center;
}

.botonLogout{
    text-align: center;
    height: 5%;
    margin-bottom: 2%;
}

.botonLogout button {
  padding: 1% 4%;
  color: white;
  background-color: rgba(51, 51, 51, 0.8);
  transition: 1s;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.botonLogout button:hover{
  transition: 1s;
  background-color: #fd5437;
}

table{
    width: 80%;
}

table,th,tr,td{
    text-align: center;
    border: 1px solid black;
    border-collapse: collapse;
}

th{
    background-color: rgba(51, 51, 51, 0.7);
}

th,td{
    padding: 1%;
}

.formularioEditCita{
    text-align: center;
    width: 50%;
    margin: 2% auto;
}

.formularioEditCita input, select, textarea{
    text-align: center;
    width: 60%;
    margin: 1%;
    background-color: rgb(245, 193, 178);
    border: 1px solid rgb(248, 174, 154);
}

.editCita{
    cursor: pointer;
    margin: 2% auto;
    width: 80%;
    padding: 1% 5%;
    border: 0px;
    border-radius: 18px;
    color: white;
    font-size: larger;
    background-color: rgba(51, 51, 51, 0.8);
    transition: 1s;
}

.editCita:hover{
    transition: 1s;
    background-color: #fc8b77;
}

</style>
<style scoped>
.mensajeOk {
    color: #1b5e20;
    font-weight: bold;
}
.mensajeError {
    color: #b71c1c;
    font-weight: bold;
}
</style>
