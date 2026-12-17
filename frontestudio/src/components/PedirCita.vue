<template>
    <div class="divformulario">
        <h1 class="tituloPag">Formulario Citas</h1>
        <div class="formulario">
            <div v-if="!logeado" class="avisoSesion">
                <p>Para pedir cita necesitas una cuenta.</p>
                <router-link :to="{ name: 'Login', query: { volver: $route.fullPath } }">Inicia sesión o regístrate</router-link>
            </div>
            <form v-else @submit.prevent="pedirCita">
                <div class="info">
                    <div class="infoclient">
                        <h2>Información cliente</h2>
                        <p><strong>{{ usuario.nombre }} {{ usuario.apellidos }}</strong></p>
                        <p>{{ usuario.email }}</p>
                        <p v-if="usuario.telefono">{{ usuario.telefono }}</p>
                    </div>
                    <div class="infoTatus">
                        <h2>Información Tatuaje</h2>
                        <label for="descrip">Descripción del tatuaje: </label><br>
                        <textarea name="descrip" id="descrip" cols="33" rows="3" v-model.trim="descrip" maxlength="45" required placeholder="Un dragón en el hombro / una flor en la muñeca"></textarea> <br><br>
                        <label for="color">Color:</label><br>
                        <input type="checkbox" name="color" id="color" v-model="color"> <br><br>
                        <label for="tamano">Tamaño (cm):</label><br>
                        <input type="number" id="tamano" required v-model.number="tamano" placeholder="ejem: 5.2" min="0.1" step="0.1"> <br><br>
                        <label for="precio">Precio Total:</label> <br>
                        <input type="text" name="precio" id="precio" :value="precio !== null ? precio + ' €' : ''" disabled>
                    </div>
                    <div class="infoCitas">
                        <h2>Información Cita</h2>
                        <label for="tatuador">Tatuador:</label><br>
                        <select name="tatuador" id="tatuador" v-model="idTatuador" required>
                            <option :value="null" disabled>Seleccione un tatuador</option>
                            <option v-for="item in listaTatuadores" :key="item.idTatuadores" :value="item.idTatuadores">{{ item.nombre }} {{ item.apellidos }}</option>
                        </select> <br><br>
                        <label for="fecha">Fecha de Cita:</label><br>
                        <input type="date" name="fecha" id="fecha" required v-model="fecha" :min="fechaHoy" :disabled="!idTatuador">
                        <p v-if="fechaOcupada" class="mensajeError">Ese día el tatuador ya tiene cita. Elige otra fecha.</p>
                    </div>
                </div>
                <button type="submit" class="botonCita" :disabled="enviando || fechaOcupada">Pedir cita</button>
                <p v-if="mensaje" class="mensajeOk" role="status">{{ mensaje }}</p>
                <p v-if="error" class="mensajeError" role="alert">{{ error }}</p>
            </form>
        </div>
    </div>
</template>

<script>
    import { citasApi, tatuadoresApi, tatuajesApi } from '../api/servicios'
    import { sesion } from '../api/sesion'
    import { hoyISO } from '../api/fechas'

    export default {
        name: 'PedirCita',
        props: {
            /** Tatuador preseleccionado desde la tarjeta de TatuadoresVista. */
            idTatuadorInicial: { type: Number, default: null }
        },
        data () {
            return {
                fechaHoy: hoyISO(),
                listaTatuadores: [],
                fechasOcupadas: [],
                idTatuador: this.idTatuadorInicial,
                descrip: '',
                color: false,
                tamano: null,
                precio: null,
                fecha: '',
                enviando: false,
                tatuajePendiente: null,
                mensaje: '',
                error: ''
            }
        },
        computed: {
            logeado () {
                return Boolean(sesion.token)
            },
            usuario () {
                return sesion.usuario || {}
            },
            fechaOcupada () {
                return Boolean(this.fecha) && this.fechasOcupadas.includes(this.fecha)
            }
        },
        watch: {
            idTatuadorInicial (nuevo) {
                this.idTatuador = nuevo
            },
            idTatuador () {
                this.cargarFechasOcupadas()
            },
            color () {
                this.calcularPrecio()
            },
            tamano () {
                this.calcularPrecio()
            }
        },
        methods: {
            async cargarTatuadores () {
                try {
                    this.listaTatuadores = await tatuadoresApi.listar({ activo: true })
                } catch (e) {
                    this.error = e.message
                }
            },
            async cargarFechasOcupadas () {
                if (!this.logeado || !this.idTatuador) {
                    this.fechasOcupadas = []
                    return
                }
                try {
                    this.fechasOcupadas = await citasApi.fechasOcupadas(this.idTatuador)
                } catch (e) {
                    this.fechasOcupadas = []
                }
            },
            async calcularPrecio () {
                if (!(this.tamano > 0)) {
                    this.precio = null
                    return
                }
                try {
                    this.precio = await tatuajesApi.calcularPrecio(this.color ? 1 : 0, this.tamano)
                } catch (e) {
                    this.precio = null
                }
            },
            validar () {
                if (!this.idTatuador) return 'Seleccione un tatuador'
                if (!(this.tamano > 0)) return 'El tamaño debe ser mayor que 0'
                if (!this.fecha || this.fecha < this.fechaHoy) return 'La fecha no puede estar en el pasado'
                if (this.fechaOcupada) return 'Ese día el tatuador ya tiene cita'
                return null
            },
            async pedirCita () {
                this.mensaje = ''
                this.error = this.validar() || ''
                if (this.error) return

                this.enviando = true
                try {
                    // 1) Se da de alta el diseño (el servidor calcula el precio y guarda al cliente
                    //    como creador). Si un intento anterior creó ya este mismo diseño pero la cita
                    //    falló, se reutiliza para no dejar tatuajes duplicados.
                    const datosTatuaje = { descripcion: this.descrip, color: this.color ? 1 : 0, tamano: this.tamano }
                    const clave = JSON.stringify(datosTatuaje)
                    let tatuaje = this.tatuajePendiente && this.tatuajePendiente.clave === clave
                        ? this.tatuajePendiente.tatuaje
                        : null
                    if (!tatuaje) {
                        tatuaje = await tatuajesApi.crear(datosTatuaje)
                        this.tatuajePendiente = { clave, tatuaje }
                    }
                    // 2) Se reserva la cita con el id real devuelto por la API.
                    const cita = await citasApi.crear({
                        fecha: this.fecha,
                        idTatuador: this.idTatuador,
                        idTatuaje: tatuaje.idTatuajes
                    })
                    this.tatuajePendiente = null
                    this.mensaje = `Cita reservada para el ${cita.fecha}. Precio: ${tatuaje.precio} €. Puedes verla en "Mi cuenta".`
                    this.descrip = ''
                    this.color = false
                    this.tamano = null
                    this.fecha = ''
                    await this.cargarFechasOcupadas()
                } catch (e) {
                    this.error = e.detalle || e.message
                    if (e.status === 409) await this.cargarFechasOcupadas()
                } finally {
                    this.enviando = false
                }
            }
        },
        created () {
            this.cargarTatuadores()
            this.cargarFechasOcupadas()
        }
    }
</script>

<style>

.divformulario{
    display: flex;
    flex-direction: column;
    width: 70%;
    margin: 1% auto 3%;
}

.botonCita{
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

.botonCita:hover{
    transition: 1s;
    background-color: #fc8b77;
}

.formulario{
    text-align: center;
    background-color: rgb(248, 212, 197);
    border-radius: 18px;
    display: flex;
    flex-direction: column;
}

.info{
    display: flex;
    flex-direction: row;
}

.info input, select, textarea{
    width: 60%;
    margin: 1%;
    background-color: rgb(245, 193, 178);
    border: 1px solid rgb(248, 174, 154);
}

.infoclient, .infoTatus, .infoCitas{
    width: 33%;
    align-self: center;
}

@media screen and (max-width: 768px) {
    .info{
        flex-direction: column;
    }
    .infoclient{
        width: 100%;
    }
    .infoCitas{
        width: 100%;
        margin-bottom: 5%;
    }
    .infoTatus{
        width: 100%;
    }
}

@media screen and (max-width: 480px) {
  
}

</style>
<style scoped>
.avisoSesion {
    text-align: center;
    padding: 2%;
}
.mensajeOk {
    color: #1b5e20;
    font-weight: bold;
}
.mensajeError {
    color: #b71c1c;
    font-weight: bold;
}
</style>
