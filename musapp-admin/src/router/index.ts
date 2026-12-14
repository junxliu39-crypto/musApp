import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/LoginView.vue'),
      meta: { requiresAuth: false },
    },
    {
      path: '/',
      component: () => import('@/layouts/AdminLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        {
          path: '',
          redirect: '/dashboard',
        },
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/dashboard/DashboardView.vue'),
          meta: { title: '仪表盘' },
        },
        {
          path: 'music',
          name: 'MusicList',
          component: () => import('@/views/music/MusicList.vue'),
          meta: { title: '音乐管理' },
        },
        {
          path: 'music/upload',
          name: 'MusicUpload',
          component: () => import('@/views/music/MusicUpload.vue'),
          meta: { title: '上传音乐' },
        },
        {
          path: 'artists',
          name: 'ArtistList',
          component: () => import('@/views/music/ArtistList.vue'),
          meta: { title: '歌手管理' },
        },
        {
          path: 'users',
          name: 'UserList',
          component: () => import('@/views/user/UserList.vue'),
          meta: { title: '用户管理' },
        },
        {
          path: 'playlists',
          name: 'PlaylistList',
          component: () => import('@/views/playlist/PlaylistList.vue'),
          meta: { title: '歌单管理' },
        },
      ],
    },
  ],
})

// Navigation guard
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  const requiresAuth = to.meta.requiresAuth !== false

  if (requiresAuth && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
