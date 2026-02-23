import { createRouter, createWebHistory } from 'vue-router'

// 登录 & 主页
import Login from '@/pages/Login.vue'
import HomePage from '@/pages/HomePage.vue'
import { useAuthStore } from '@/utils/auth'
import defaultPage from '@/pages/default.vue'
const routes = [
  { path: '/', redirect: '/login' },  // 默认跳转到登录页
  { path: '/login', name: 'Login', component: Login },

  {
    path: '/homepage',
    name: 'HomePage', 
    component: HomePage,
    meta: { requiresAuth: true },  // 需要登录
    children: [
      { path: '/homepage/default', name: 'defaultPage', component:defaultPage},
      //用户
      { path: '/user/manage', name: 'UsersManage', component: () => import('@/pages/Users/UsersManage.vue') },
      { path: '/student/manage', name: 'StudentManage', component: () => import('@/pages/Student/StudentManage.vue') },
      { path: '/student/skills', name: 'StudentSkills', component: () => import('@/pages/Student/Skills.vue') },
      { path: '/report/report',name:'AIReport',component: () => import('@/pages/Report/AIReport.vue') },
      { path: '/ai/chat', name: 'Chat', component: () => import('@/pages/AIConsulting/AIConsulting.vue') },
      //企业
      { path: '/company/manage', name: 'CompanyManage', component: () => import('@/pages/Company/companyManage.vue') },
      { path: '/company/jobposting', name: 'JobPosting', component: () => import('@/pages/Company/jobposting.vue') },
      { path: '/recommend/recommend', name: 'Recommend', component: () => import('@/pages/recommend/recommend.vue') },
      { path: '/data/data', name: 'DataView', component: () => import('@/pages/Data/DataView.vue') },
      { path: '/settings/profile', name: 'SettingsProfile', component: () => import('@/pages/Settings/Profile.vue') },
      { path: '/settings/password', name: 'SettingsPassword', component: () => import('@/pages/Settings/ChangePassword.vue') },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})


// **添加全局前置守卫**

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  console.log('🔍 当前路由:', to.path)
  console.log('🛡️ 用户 Token:', authStore.userToken)

  if (to.meta.requiresAuth && !authStore.userToken) {
    console.log('🚨 未登录，跳转至 /login')
    next('/login')
  } else {
    next()
  }
})
export default router
