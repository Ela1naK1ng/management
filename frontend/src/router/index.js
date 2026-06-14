import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/auth/Login.vue'),
    meta: { requiresGuest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/auth/Register.vue'),
    meta: { requiresGuest: true }
  },
  {
    path: '/reset-password',
    name: 'ResetPassword',
    component: () => import('../views/auth/ResetPassword.vue'),
    meta: { requiresGuest: true }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/tenant/Home.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/hotels',
    name: 'HotelList',
    component: () => import('../views/tenant/HotelList.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/hotels/:id',
    name: 'HotelDetail',
    component: () => import('../views/tenant/HotelDetail.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('../views/tenant/OrderList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: () => import('../views/tenant/OrderDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/order/create',
    name: 'OrderCreate',
    component: () => import('../views/tenant/OrderCreate.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/payment/:orderId',
    name: 'Payment',
    component: () => import('../views/tenant/Payment.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/review/:orderId',
    name: 'Review',
    component: () => import('../views/tenant/Review.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/tenant/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/owner',
    name: 'OwnerDashboard',
    component: () => import('../views/owner/Dashboard.vue'),
    meta: { requiresAuth: true, role: 'owner' }
  },
  {
    path: '/owner/hotels',
    name: 'OwnerHotels',
    component: () => import('../views/owner/HotelManagement.vue'),
    meta: { requiresAuth: true, role: 'owner' }
  },
  {
    path: '/owner/hotels/:id/rooms',
    name: 'OwnerRooms',
    component: () => import('../views/owner/RoomManagement.vue'),
    meta: { requiresAuth: true, role: 'owner' }
  },
  {
    path: '/owner/orders',
    name: 'OwnerOrders',
    component: () => import('../views/owner/OrderManagement.vue'),
    meta: { requiresAuth: true, role: 'owner' }
  },
  {
    path: '/owner/reviews',
    name: 'OwnerReviews',
    component: () => import('../views/owner/ReviewManagement.vue'),
    meta: { requiresAuth: true, role: 'owner' }
  },
  {
    path: '/owner/profile',
    name: 'OwnerProfile',
    component: () => import('../views/owner/Profile.vue'),
    meta: { requiresAuth: true, role: 'owner' }
  },
  {
    path: '/admin',
    name: 'AdminDashboard',
    component: () => import('../views/admin/Dashboard.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/admin/tenants',
    name: 'AdminTenants',
    component: () => import('../views/admin/TenantManagement.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/admin/owners',
    name: 'AdminOwners',
    component: () => import('../views/admin/OwnerManagement.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/admin/hotels',
    name: 'AdminHotels',
    component: () => import('../views/admin/HotelAudit.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/admin/orders',
    name: 'AdminOrders',
    component: () => import('../views/admin/OrderManagement.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/admin/reviews',
    name: 'AdminReviews',
    component: () => import('../views/admin/ReviewManagement.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('../views/error/Forbidden.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userRole = localStorage.getItem('role')
  
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }
  
  if (to.meta.requiresGuest && token) {
    next('/')
    return
  }
  
  if (to.meta.role && userRole !== to.meta.role) {
    next('/403')
    return
  }
  
  next()
})

export default router
