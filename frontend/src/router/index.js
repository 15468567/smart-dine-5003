import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useLocaleStore } from '../stores/locale'

const routes = [
  { path: '/', component: () => import('../views/HomeView.vue'), meta: { titleKey: 'title.home' } },
  { path: '/menu', component: () => import('../views/MenuView.vue'), meta: { titleKey: 'title.menu' } },
  { path: '/cart', component: () => import('../views/CartView.vue'), meta: { titleKey: 'title.cart' } },
  { path: '/login', component: () => import('../views/LoginView.vue'), meta: { titleKey: 'title.login' } },
  { path: '/register', component: () => import('../views/RegisterView.vue'), meta: { titleKey: 'title.register' } },
  { path: '/orders', component: () => import('../views/OrdersView.vue'), meta: { titleKey: 'title.orders', auth: true } },
  { path: '/profile', component: () => import('../views/ProfileView.vue'), meta: { titleKey: 'title.profile', auth: true } },
  { path: '/admin', component: () => import('../views/admin/AdminDashboard.vue'), meta: { titleKey: 'title.admin', admin: true } },
  { path: '/admin/dishes', component: () => import('../views/admin/AdminDishes.vue'), meta: { titleKey: 'title.adminDishes', admin: true } },
  { path: '/admin/categories', component: () => import('../views/admin/AdminCategories.vue'), meta: { titleKey: 'title.adminCategories', admin: true } },
  { path: '/admin/orders', component: () => import('../views/admin/AdminOrders.vue'), meta: { titleKey: 'title.adminOrders', admin: true } },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.admin && (!auth.isLoggedIn || !auth.isAdmin)) return '/login?admin=1'
  if (to.meta.auth && (!auth.isLoggedIn || auth.role !== 'member')) return '/login'
  if (to.path === '/login' && auth.isLoggedIn) return auth.isAdmin ? '/admin' : '/'
})

router.afterEach((to) => {
  const locale = useLocaleStore()
  const title = to.meta.titleKey ? locale.t(to.meta.titleKey) : 'Smart Dine'
  document.title = `${title} · Smart Dine`
})

export default router
