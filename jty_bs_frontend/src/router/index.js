/**
 * Vue Router — route definitions with auth guards.
 */
import { createRouter, createWebHistory } from 'vue-router'
import { isLoggedIn, isAdmin } from '@/utils/auth'

// ---- Layouts (lazy-loaded) ----
const AuthLayout = () => import('@/views/layout/AuthLayout.vue')
const MainLayout = () => import('@/views/layout/MainLayout.vue')
const AdminLayout = () => import('@/views/layout/AdminLayout.vue')

// ---- Auth views ----
const Login = () => import('@/views/auth/Login.vue')
const Register = () => import('@/views/auth/Register.vue')

// ---- Main views ----
const ChatView = () => import('@/views/chat/ChatView.vue')
const KnowledgeView = () => import('@/views/knowledge/KnowledgeView.vue')
const CollectView = () => import('@/views/collect/CollectView.vue')
const ProfileView = () => import('@/views/profile/ProfileView.vue')

// ---- Admin views ----
const Dashboard = () => import('@/views/admin/Dashboard.vue')
const UserManagement = () => import('@/views/admin/UserManagement.vue')
const ChatRecords = () => import('@/views/admin/ChatRecords.vue')
const KnowledgeManagement = () => import('@/views/admin/KnowledgeManagement.vue')

const routes = [
  // ---- Auth routes (no login required) ----
  {
    path: '/login',
    component: AuthLayout,
    children: [{ path: '', name: 'Login', component: Login }]
  },
  {
    path: '/register',
    component: AuthLayout,
    children: [{ path: '', name: 'Register', component: Register }]
  },

  // ---- Main routes (login required) ----
  {
    path: '/',
    component: MainLayout,
    meta: { requireAuth: true },
    redirect: '/chat',
    children: [
      { path: 'chat', name: 'Chat', component: ChatView },
      { path: 'knowledge', name: 'Knowledge', component: KnowledgeView },
      { path: 'collect', name: 'Collect', component: CollectView },
      { path: 'profile', name: 'Profile', component: ProfileView }
    ]
  },

  // ---- Admin routes (admin role required) ----
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requireAuth: true, requireAdmin: true },
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: Dashboard, meta: { title: '数据看板' } },
      { path: 'users', name: 'UserManagement', component: UserManagement, meta: { title: '用户管理' } },
      { path: 'chat-records', name: 'ChatRecords', component: ChatRecords, meta: { title: '聊天记录' } },
      { path: 'knowledge-docs', name: 'KnowledgeManagement', component: KnowledgeManagement, meta: { title: '知识库文档' } }
    ]
  },

  // ---- Public share view (no auth) ----
  {
    path: '/share/:token',
    name: 'Share',
    component: () => import('@/views/share/ShareView.vue')
  },

  // ---- Catch-all redirect ----
  { path: '/:pathMatch(.*)*', redirect: '/chat' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// ---- Global navigation guard ----
router.beforeEach((to, from, next) => {
  // Check auth
  if (to.meta.requireAuth && !isLoggedIn()) {
    return next('/login')
  }
  // Check admin
  if (to.meta.requireAdmin && !isAdmin()) {
    return next('/')
  }
  // Redirect logged-in users away from auth pages
  if (isLoggedIn() && (to.path === '/login' || to.path === '/register')) {
    return next('/chat')
  }
  next()
})

export default router
