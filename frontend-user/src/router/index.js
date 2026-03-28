import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'AppList',
    component: () => import('@/views/AppList.vue'),
    meta: { title: '应用商店' }
  },
  {
    path: '/app/:id',
    name: 'AppDetail',
    component: () => import('@/views/AppDetail.vue'),
    meta: { title: '应用详情' }
  },
  {
    path: '/history',
    name: 'DownloadHistory',
    component: () => import('@/views/DownloadHistory.vue'),
    meta: { title: '下载历史' }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title || 'App Store'
  next()
})

export default router
