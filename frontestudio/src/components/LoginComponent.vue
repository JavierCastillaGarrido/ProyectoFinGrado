<template>
  <div class="formulario">
    <h1>{{ registro ? 'Registrarse' : 'Iniciar sesión' }}</h1>
    <form class="contenido" @submit.prevent="registro ? registrarse() : iniciarSesion()">
      <template v-if="registro">
        <div class="form-group">
          <label for="nombre">Nombre:</label>
          <input type="text" id="nombre" v-model.trim="nombre" class="form-control" maxlength="45" required />
        </div>
        <div class="form-group">
          <label for="apellidos">Apellidos:</label>
          <input type="text" id="apellidos" v-model.trim="apellidos" class="form-control" maxlength="45" required />
        </div>
        <div class="form-group">
          <label for="telefono">Teléfono:</label>
          <input type="tel" id="telefono" v-model.trim="telefono" class="form-control" pattern="[0-9]{9}" title="9 dígitos" />
        </div>
      </template>
      <div class="form-group">
        <label for="email">Correo electrónico:</label>
        <input type="email" id="email" v-model.trim="email" class="form-control" autocomplete="username" required />
      </div>
      <div class="form-group">
        <label for="password">Contraseña:</label>
        <input type="password" id="password" v-model="password" class="form-control"
               :autocomplete="registro ? 'new-password' : 'current-password'" :minlength="registro ? 6 : null" required />
      </div>
      <div class="form-group" v-if="registro">
        <label for="password2">Confirma la contraseña:</label>
        <input type="password" id="password2" v-model="password2" class="form-control" autocomplete="new-password" required />
      </div>
      <div>
        <button type="submit" class="btn btn-primary" :disabled="enviando">
          {{ registro ? 'Crear cuenta' : 'Iniciar sesión' }}
        </button>
        <button type="button" class="btn btn-primary" @click="cambiarModo" :disabled="enviando">
          {{ registro ? 'Ya tengo cuenta' : 'Registrarse' }}
        </button>
      </div>
    </form>
    <div class="error-message" v-if="errorMessage" role="alert">{{ errorMessage }}</div>
  </div>
</template>

<script>
import { authApi, clientesApi } from '../api/servicios'
import { iniciarSesion } from '../api/sesion'

export default {
  name: 'LoginComponent',
  data () {
    return {
      registro: false,
      enviando: false,
      errorMessage: null,
      nombre: '',
      apellidos: '',
      telefono: '',
      email: '',
      password: '',
      password2: ''
    }
  },
  methods: {
    cambiarModo () {
      this.registro = !this.registro
      this.errorMessage = null
      this.password = ''
      this.password2 = ''
    },
    async iniciarSesion () {
      this.errorMessage = null
      this.enviando = true
      try {
        const respuesta = await authApi.login(this.email, this.password)
        iniciarSesion(respuesta)
        this.password = ''
        this.$router.push(this.$route.query.volver || '/user')
      } catch (e) {
        this.errorMessage = e.status === 401 ? 'Email o contraseña incorrectos' : e.detalle || e.message
        this.password = ''
      } finally {
        this.enviando = false
      }
    },
    async registrarse () {
      this.errorMessage = null
      if (this.password !== this.password2) {
        this.errorMessage = 'Las contraseñas no coinciden'
        return
      }
      this.enviando = true
      try {
        await clientesApi.registrar({
          nombre: this.nombre,
          apellidos: this.apellidos,
          telefono: this.telefono,
          email: this.email,
          password: this.password
        })
        // Alta correcta: se inicia sesión directamente con las mismas credenciales.
        await this.iniciarSesion()
      } catch (e) {
        this.errorMessage = e.status === 409 ? 'Este correo ya tiene una cuenta' : e.detalle || e.message
        this.enviando = false
      }
    }
  }
}
</script>

<style scoped>
.formulario {
  display: flex;
  flex-direction: column;
  text-align: center;
  margin: 5% auto 17.9%;
  width: 30%;
  border-radius: 18px;
}
.contenido{
  width: 80%;
  margin: auto;
  background-color: rgb(248, 212, 197);
}
.sicuenta{
  cursor: pointer;
}

.formulario input, select, textarea{
  background-color: rgb(245, 193, 178);
  border: 1px solid rgb(248, 174, 154);
}

.form-group {
  margin-bottom: 15px;
}

.form-control {
  width: 100%;
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

.btn {
  padding: 3% 5%;
  margin: 5%;
  color: white;
  background-color: rgba(51, 51, 51, 0.8);
  transition: 1s;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.btn:hover{
  transition: 1s;
  background-color: #fd5437;
}

.error-message {
  background-color: red;
  margin-top: 10px;
}

@media screen and (max-width: 1024px) {
  .formulario {
    margin: 5% auto 35.5%;
    width: 40%;
  }
  .contenido{
    padding: 2%;
  }
}

</style>