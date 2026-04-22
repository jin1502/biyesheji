import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/views/Login.vue'
import Register from '@/views/Register.vue'
import Dashboard from '@/views/Dashboard.vue'
import ClaimApply from '@/views/ClaimApply.vue'
import ClaimList from '@/views/ClaimList.vue'
import ClaimDetail from '@/views/ClaimDetail.vue'
import Profile from '@/views/Profile.vue'
import NotFound from '@/views/NotFound.vue'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: Login },
  { path: '/register', component: Register },
  { path: '/dashboard', component: Dashboard, meta: { requiresAuth: true } },
  { path: '/claim/apply', component: ClaimApply, meta: { requiresAuth: true } },
  { path: '/claim/list', component: ClaimList,meta: { requiresAuth: true } },
  { path: '/claim/detail/:id', component: ClaimDetail,meta: { requiresAuth: true } },
  { path: '/profile', component: Profile,meta: { requiresAuth: true } },
  { path: '/:pathMatch(.*)*', component: NotFound }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  console.log('路由守卫 - 目标路径:', to.path)
  console.log('路由守卫 - token:', token)
  console.log('路由守卫 - requiresAuth:', to.meta.requiresAuth)
  if (to.meta.requiresAuth && !token) {
    console.log('路由守卫 - 未登录，重定向到登录页')
    next('/login')
  } else {
    console.log('路由守卫 - 已登录或无需认证，放行')
    next()
  }
})

export default router