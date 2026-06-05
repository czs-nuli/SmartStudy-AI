import { createRouter, createWebHistory } from 'vue-router'
import { getStoredUser } from '../utils/auth'

const Home = () => import('../views/Home.vue')
const Login = () => import('../views/Login.vue')
const Chat = () => import('../views/Chat.vue')

const routes = [
  { path: '/', component: Home },
  { path: '/login', component: Login },
  { path: '/chat', component: Chat, meta: { requiresAuth: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  if (to.meta.requiresAuth && !getStoredUser()) {
    return {
      path: '/login',
      query: { redirect: to.fullPath }
    }
  }
})

export default router
