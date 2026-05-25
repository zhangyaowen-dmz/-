<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  Menu as MenuIcon,
  X as XIcon,
  Home,
  Users,
  Shield,
  LayoutMenu,
  LogOut
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const collapsed = ref(false)
const mobileMenuOpen = ref(false)
const isMobile = ref(false)

function checkMobile() {
  isMobile.value = window.innerWidth < 768
  if (isMobile.value) {
    collapsed.value = true
  }
}

function handleResize() {
  checkMobile()
}

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})

const menuItems = [
  { path: '/', name: '首页', icon: Home },
  { path: '/users', name: '用户管理', icon: Users },
  { path: '/roles', name: '角色管理', icon: Shield },
  { path: '/menus', name: '菜单管理', icon: LayoutMenu }
]

function handleLogout() {
  userStore.logout()
  router.push('/login')
}

function isActive(path: string): boolean {
  return route.path === path
}

function closeMobileMenu() {
  mobileMenuOpen.value = false
}
</script>

<template>
  <div class="flex h-screen bg-gray-50">
    <aside
      v-show="!isMobile || mobileMenuOpen"
      class="fixed inset-y-0 left-0 z-50 flex flex-col bg-white shadow-lg transition-transform duration-300 md:relative md:z-auto"
      :class="[
        collapsed && !mobileMenuOpen ? 'w-16' : 'w-64',
        mobileMenuOpen ? 'translate-x-0' : '-translate-x-full md:translate-x-0'
      ]"
    >
      <div class="flex items-center justify-between h-16 px-4 border-b">
        <span
          class="text-xl font-bold text-blue-600 truncate"
          :class="collapsed && !mobileMenuOpen ? 'text-center w-full' : ''"
        >
          {{ (collapsed && !mobileMenuOpen) ? '系统' : '项目模板' }}
        </span>
        <button
          v-if="mobileMenuOpen"
          class="p-2 rounded-lg text-gray-600 hover:bg-gray-100 transition-colors"
          @click="mobileMenuOpen = false"
        >
          <XIcon class="w-5 h-5" />
        </button>
      </div>
      <nav class="flex-1 py-4 overflow-y-auto">
        <ul class="space-y-2 px-2">
          <li v-for="item in menuItems" :key="item.path">
            <router-link
              :to="item.path"
              class="flex items-center px-3 py-2.5 rounded-lg transition-colors"
              :class="isActive(item.path) ? 'bg-blue-50 text-blue-600' : 'text-gray-600 hover:bg-gray-100 hover:text-gray-900'"
              @click="closeMobileMenu"
            >
              <component :is="item.icon" class="w-5 h-5 flex-shrink-0" />
              <span v-if="!collapsed || mobileMenuOpen" class="ml-3 text-sm font-medium">{{ item.name }}</span>
            </router-link>
          </li>
        </ul>
      </nav>
      <div class="p-2 border-t">
        <button
          class="w-full flex items-center px-3 py-2.5 rounded-lg text-gray-600 hover:bg-gray-100 hover:text-gray-900 transition-colors"
          @click="handleLogout"
        >
          <LogOut class="w-5 h-5 flex-shrink-0" />
          <span v-if="!collapsed || mobileMenuOpen" class="ml-3 text-sm font-medium">退出登录</span>
        </button>
      </div>
    </aside>
    
    <div v-if="mobileMenuOpen" class="fixed inset-0 bg-black/50 z-40" @click="mobileMenuOpen = false"></div>
    
    <div class="flex-1 flex flex-col overflow-hidden">
      <header class="flex items-center justify-between h-16 px-4 md:px-6 bg-white shadow-sm">
        <button
          class="p-2 rounded-lg text-gray-600 hover:bg-gray-100 transition-colors md:hidden"
          @click="mobileMenuOpen = true"
        >
          <MenuIcon class="w-6 h-6" />
        </button>
        <button
          v-show="!isMobile"
          class="p-2 rounded-lg text-gray-600 hover:bg-gray-100 transition-colors"
          @click="collapsed = !collapsed"
        >
          <MenuIcon v-if="collapsed" class="w-5 h-5" />
          <XIcon v-else class="w-5 h-5" />
        </button>
        <h1 class="text-lg font-semibold text-gray-800 hidden sm:block">
          {{ menuItems.find(item => item.path === route.path)?.name || '首页' }}
        </h1>
        <div class="flex items-center gap-2 md:gap-4">
          <span class="text-sm text-gray-600">{{ userStore.userInfo?.nickname || '用户' }}</span>
        </div>
      </header>
      <main class="flex-1 overflow-auto p-4 md:p-6">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
@media screen and (max-width: 768px) {
  aside {
    width: 240px !important;
  }
}
</style>