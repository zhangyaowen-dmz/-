
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { Activity, Users, FileText, TrendingUp } from '@element-plus/icons-vue'

const userStore = useUserStore()
const stats = ref([
  { label: '用户总数', value: 0, icon: Users, color: 'bg-blue-500' },
  { label: '角色数量', value: 0, icon: Activity, color: 'bg-green-500' },
  { label: '菜单数量', value: 0, icon: FileText, color: 'bg-purple-500' },
  { label: '在线用户', value: 0, icon: TrendingUp, color: 'bg-orange-500' }
])

onMounted(() => {
  stats.value = [
    { label: '用户总数', value: 128, icon: Users, color: 'bg-blue-500' },
    { label: '角色数量', value: 8, icon: Activity, color: 'bg-green-500' },
    { label: '菜单数量', value: 45, icon: FileText, color: 'bg-purple-500' },
    { label: '在线用户', value: 23, icon: TrendingUp, color: 'bg-orange-500' }
  ]
})
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">欢迎回来</h1>
        <p class="text-gray-500 mt-1">{{ userStore.userInfo?.nickname || '用户' }}，今天也是美好的一天！</p>
      </div>
      <div class="text-right">
        <p class="text-sm text-gray-500">当前时间</p>
        <p class="text-lg font-medium text-gray-800">{{ new Date().toLocaleString('zh-CN') }}</p>
      </div>
    </div>
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
      <div
        v-for="stat in stats"
        :key="stat.label"
        class="bg-white rounded-xl p-6 shadow-sm hover:shadow-md transition-shadow"
      >
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-gray-500">{{ stat.label }}</p>
            <p class="text-2xl font-bold text-gray-800 mt-1">{{ stat.value }}</p>
          </div>
          <div :class="[stat.color, 'p-3 rounded-lg']">
            <component :is="stat.icon" class="w-6 h-6 text-white" />
          </div>
        </div>
      </div>
    </div>
    <div class="bg-white rounded-xl p-6 shadow-sm">
      <h2 class="text-lg font-semibold text-gray-800 mb-4">系统概览</h2>
      <div class="border-t pt-4">
        <p class="text-gray-600">这是一个基于 Spring Boot 3 + Vue 3 + TypeScript 的企业级项目模板，适用于中小规模信息化项目开发。</p>
      </div>
    </div>
  </div>
</template>
