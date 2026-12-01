import { createRouter, createWebHistory } from 'vue-router'
import { homePath, useAuthStore } from '../stores/auth'

const routes = [
  { path: '/login', component: () => import('../views/LoginView.vue'), meta: { public: true } },
  { path: '/', redirect: '/gear' },
  { path: '/gear', component: () => import('../views/GearListView.vue'), meta: { roles: ['BORROWER', 'STAFF', 'ADMIN'] } },
  { path: '/gear/:id', component: () => import('../views/GearDetailView.vue'), meta: { roles: ['BORROWER', 'STAFF', 'ADMIN'] } },
  { path: '/apply/:gearId', component: () => import('../views/ApplyView.vue'), meta: { roles: ['BORROWER'] } },
  { path: '/my-requests', component: () => import('../views/MyRequestsView.vue'), meta: { roles: ['BORROWER', 'STAFF', 'ADMIN'] } },
  { path: '/requests/:id', component: () => import('../views/RequestDetailView.vue'), meta: { roles: ['BORROWER', 'STAFF', 'ADMIN'] } },
  { path: '/approvals', component: () => import('../views/ApprovalView.vue'), meta: { roles: ['STAFF', 'ADMIN'] } },
  { path: '/checkout', component: () => import('../views/CheckoutView.vue'), meta: { roles: ['STAFF', 'ADMIN'] } },
  { path: '/return', component: () => import('../views/ReturnView.vue'), meta: { roles: ['STAFF', 'ADMIN'] } },
  { path: '/reminders', component: () => import('../views/ReminderView.vue'), meta: { roles: ['BORROWER', 'STAFF', 'ADMIN'] } },
  { path: '/damages', component: () => import('../views/DamageView.vue'), meta: { roles: ['STAFF', 'ADMIN'] } },
  { path: '/admin/stats', component: () => import('../views/admin/StatsView.vue'), meta: { roles: ['ADMIN'] } },
  { path: '/admin/gear', component: () => import('../views/admin/GearAdminView.vue'), meta: { roles: ['ADMIN'] } },
  { path: '/admin/users', component: () => import('../views/admin/UserAdminView.vue'), meta: { roles: ['ADMIN'] } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.public) {
    if (auth.token && to.path === '/login') return homePath(auth.role)
    return true
  }
  if (!auth.token) return '/login'
  if (to.meta.roles && !to.meta.roles.includes(auth.role)) return homePath(auth.role)
  return true
})

export default router
