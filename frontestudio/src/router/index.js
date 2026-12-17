import { createRouter, createWebHashHistory } from 'vue-router'

import Inicio from '../views/InicioVista.vue'
import Galeria from '../views/GaleriaVista.vue'
import Tatuadores from '../views/TatuadoresVista.vue'
import About from '../views/AboutVista.vue'
import Login from '../components/LoginComponent.vue'
import User from '../views/UserVista.vue'
import { haySesion } from '../api/sesion'

const routes = [
  { path: '/', name: 'home', component: Inicio },
  { path: '/galeria', name: 'Galeria', component: Galeria },
  { path: '/tatuadores', name: 'Tatuadores', component: Tatuadores },
  { path: '/nosotros', name: 'Nosotros', component: About },
  { path: '/login', name: 'Login', component: Login },
  { path: '/user', name: 'User', component: User, meta: { requiereSesion: true } },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHashHistory(process.env.BASE_URL),
  routes
})

// Rutas privadas: sin sesión se redirige al login y se vuelve después.
router.beforeEach((to) => {
  if (to.meta.requiereSesion && !haySesion()) {
    return { name: 'Login', query: { volver: to.fullPath } }
  }
  if (to.name === 'Login' && haySesion()) {
    return { name: 'User' }
  }
  return true
})

export default router
