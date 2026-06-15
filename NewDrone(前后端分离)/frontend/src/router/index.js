import { createRouter, createWebHashHistory } from 'vue-router'
//导航层，定义页面的路由规则，控制页面跳转和访问权限。

const routes = [//，控制页面跳转和访问权限。
  { path: '/', redirect: '/login' }, //根路径重定向到登录页。
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/home', name: 'Home', component: () => import('../views/Home.vue'), meta: { requiresAuth: true } },
  { path: '/drone/list', name: 'DroneList', component: () => import('../views/DroneList.vue'), meta: { requiresAuth: true } },
  { path: '/drone/add', name: 'DroneAdd', component: () => import('../views/DroneForm.vue'), meta: { requiresAuth: true } },
  { path: '/drone/edit/:id', name: 'DroneEdit', component: () => import('../views/DroneForm.vue'), meta: { requiresAuth: true } },
  { path: '/drone/detail/:id', name: 'DroneDetail', component: () => import('../views/DroneDetail.vue'), meta: { requiresAuth: true } },
  { path: '/error', name: 'Error', component: () => import('../views/Error.vue') }
]

const router = createRouter({//创建路由实例。
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const user = sessionStorage.getItem('currentUser') // 获取登录状态。
  // 检查路由是否需要认证，如果需要但用户未登录，则重定向到登录页。
  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!user) {
      next({ name: 'Login' })
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router