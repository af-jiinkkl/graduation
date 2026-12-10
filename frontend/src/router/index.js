import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/concerts',
    name: 'ConcertList',
    component: () => import('../views/ConcertList.vue')
  },
  {
    path: '/concerts/:id',
    name: 'ConcertDetail',
    component: () => import('../views/ConcertDetail.vue')
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('../views/OrderList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: () => import('../views/OrderDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/tickets',
    name: 'Tickets',
    component: () => import('../views/Tickets.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/tickets/:id',
    name: 'TicketDetail',
    component: () => import('../views/TicketDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/messages',
    name: 'Messages',
    component: () => import('../views/Messages.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/payment/success',
    name: 'PaymentSuccess',
    component: () => import('../views/PaymentSuccess.vue'),
    meta: { requiresAuth: false } // 支付回调页面不需要强制登录验证，因为可能session过期
  },
  {
    path: '/admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('../views/admin/Dashboard.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'venues',
        name: 'VenueManagement',
        component: () => import('../views/admin/VenueManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'artists',
        name: 'ArtistManagement',
        component: () => import('../views/admin/ArtistManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'concerts',
        name: 'ConcertManagement',
        component: () => import('../views/admin/ConcertManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'orders',
        name: 'OrderManagement',
        component: () => import('../views/admin/OrderManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'refunds',
        name: 'RefundManagement',
        component: () => import('../views/admin/RefundManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'users',
        name: 'UserManagement',
        component: () => import('../views/admin/UserManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'logs',
        name: 'LogManagement',
        component: () => import('../views/admin/LogManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'tickets',
        name: 'TicketManagement',
        component: () => import('../views/admin/TicketManagement.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
      }
    ]
  },
  {
    path: '/verifier',
    name: 'VerifierHome',
    component: () => import('../views/verifier/VerifierHome.vue'),
    meta: { requiresAuth: true, requiresVerifier: true }
  },
  {
    path: '/verifier/scan/:concertId',
    name: 'Scanner',
    component: () => import('../views/verifier/Scanner.vue'),
    meta: { requiresAuth: true, requiresVerifier: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Route guard for authentication
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')
  
  // 管理员访问根路径时自动重定向到后台管理
  if (to.path === '/' && token && role === '1') {
    next('/admin/dashboard')
    return
  }
  
  // 核销员访问根路径时自动重定向到核销首页
  if (to.path === '/' && token && role === '3') {
    next('/verifier')
    return
  }

  // 如果目标路由需要登录但没有token
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }
  
  // 如果目标路由需要管理员权限但role不是'1'
  if (to.meta.requiresAdmin && role !== '1') {
    ElMessage.error('需要管理员权限')
    next('/')
    return
  }
  
  // 如果目标路由需要核销员权限但role不是'3' 且不是管理员
  if (to.meta.requiresVerifier && role !== '3' && role !== '1') {
    ElMessage.error('需要核销员权限')
    next('/')
    return
  }
  
  next()
})

export default router
