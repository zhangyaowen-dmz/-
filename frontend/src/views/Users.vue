
<script setup lang="ts">
import { ref, reactive } from 'vue'
import { User, Plus, Edit, Trash2, Search } from '@element-plus/icons-vue'
import { ElMessage, ElDialog } from 'element-plus'

interface User {
  id: number
  username: string
  nickname: string
  email: string
  phone: string
  status: number
  createdAt: string
}

const users = ref<User[]>([
  { id: 1, username: 'admin', nickname: '管理员', email: 'admin@example.com', phone: '13800138000', status: 1, createdAt: '2024-01-01 10:00:00' },
  { id: 2, username: 'user1', nickname: '用户1', email: 'user1@example.com', phone: '13800138001', status: 1, createdAt: '2024-01-02 10:00:00' },
  { id: 3, username: 'user2', nickname: '用户2', email: 'user2@example.com', phone: '13800138002', status: 0, createdAt: '2024-01-03 10:00:00' }
])

const searchQuery = ref('')
const showAddDialog = ref(false)
const showEditDialog = ref(false)

const form = reactive({
  username: '',
  password: '',
  nickname: '',
  email: '',
  phone: ''
})

const editingUser = ref<User | null>(null)

const filteredUsers = ref(users.value)

function handleSearch() {
  if (!searchQuery.value) {
    filteredUsers.value = users.value
    return
  }
  filteredUsers.value = users.value.filter(user =>
    user.username.includes(searchQuery.value) ||
    user.nickname.includes(searchQuery.value) ||
    user.email.includes(searchQuery.value)
  )
}

function openAddDialog() {
  showAddDialog.value = true
  Object.assign(form, { username: '', password: '', nickname: '', email: '', phone: '' })
}

function openEditDialog(user: User) {
  editingUser.value = user
  Object.assign(form, { username: user.username, nickname: user.nickname, email: user.email, phone: user.phone })
  showEditDialog.value = true
}

function handleAdd() {
  if (!form.username || !form.password) {
    ElMessage.error('请填写用户名和密码')
    return
  }
  const newUser: User = {
    id: Date.now(),
    username: form.username,
    password: form.password,
    nickname: form.nickname,
    email: form.email,
    phone: form.phone,
    status: 1,
    createdAt: new Date().toLocaleString('zh-CN')
  }
  users.value.push(newUser)
  filteredUsers.value = users.value
  showAddDialog.value = false
  ElMessage.success('添加成功')
}

function handleEdit() {
  if (!editingUser.value) return
  const index = users.value.findIndex(u => u.id === editingUser.value!.id)
  if (index !== -1) {
    users.value[index].username = form.username
    users.value[index].nickname = form.nickname
    users.value[index].email = form.email
    users.value[index].phone = form.phone
  }
  filteredUsers.value = users.value
  showEditDialog.value = false
  ElMessage.success('修改成功')
}

function handleDelete(id: number) {
  ElDialog.confirm({
    title: '确认删除',
    message: '确定要删除该用户吗？',
    onConfirm: () => {
      users.value = users.value.filter(u => u.id !== id)
      filteredUsers.value = users.value
      ElMessage.success('删除成功')
    }
  })
}
</script>

<template>
  <div class="bg-white rounded-xl shadow-sm">
    <div class="flex items-center justify-between p-6 border-b">
      <div class="flex items-center gap-3">
        <div class="p-2 bg-blue-100 rounded-lg">
          <User class="w-6 h-6 text-blue-600" />
        </div>
        <div>
          <h1 class="text-lg font-semibold text-gray-800">用户管理</h1>
          <p class="text-sm text-gray-500">管理系统用户</p>
        </div>
      </div>
      <button
        class="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
        @click="openAddDialog"
      >
        <Plus class="w-4 h-4" />
        添加用户
      </button>
    </div>
    <div class="p-6">
      <div class="relative mb-4">
        <Search class="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" />
        <input
          v-model="searchQuery"
          type="text"
          placeholder="搜索用户名、昵称或邮箱..."
          class="w-full pl-10 pr-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
          @keyup.enter="handleSearch"
        />
      </div>
      <div class="overflow-x-auto">
        <table class="w-full">
          <thead>
            <tr class="bg-gray-50">
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">用户名</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">昵称</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">邮箱</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">手机号</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">状态</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">创建时间</th>
              <th class="px-4 py-3 text-right text-sm font-medium text-gray-600">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in filteredUsers" :key="user.id" class="border-b">
              <td class="px-4 py-3 text-sm text-gray-800">{{ user.username }}</td>
              <td class="px-4 py-3 text-sm text-gray-800">{{ user.nickname }}</td>
              <td class="px-4 py-3 text-sm text-gray-800">{{ user.email }}</td>
              <td class="px-4 py-3 text-sm text-gray-800">{{ user.phone }}</td>
              <td class="px-4 py-3">
                <span
                  class="px-2 py-1 text-xs font-medium rounded-full"
                  :class="user.status === 1 ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'"
                >
                  {{ user.status === 1 ? '启用' : '禁用' }}
                </span>
              </td>
              <td class="px-4 py-3 text-sm text-gray-600">{{ user.createdAt }}</td>
              <td class="px-4 py-3">
                <div class="flex items-center justify-end gap-2">
                  <button
                    class="p-2 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                    @click="openEditDialog(user)"
                  >
                    <Edit class="w-4 h-4" />
                  </button>
                  <button
                    class="p-2 text-red-600 hover:bg-red-50 rounded-lg transition-colors"
                    @click="handleDelete(user.id)"
                  >
                    <Trash2 class="w-4 h-4" />
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
    <ElDialog title="添加用户" v-model="showAddDialog" @confirm="handleAdd">
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
          <input v-model="form.username" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">密码</label>
          <input v-model="form.password" type="password" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">昵称</label>
          <input v-model="form.nickname" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">邮箱</label>
          <input v-model="form.email" type="email" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">手机号</label>
          <input v-model="form.phone" type="tel" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
      </div>
    </ElDialog>
    <ElDialog title="编辑用户" v-model="showEditDialog" @confirm="handleEdit">
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
          <input v-model="form.username" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">昵称</label>
          <input v-model="form.nickname" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">邮箱</label>
          <input v-model="form.email" type="email" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">手机号</label>
          <input v-model="form.phone" type="tel" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
      </div>
    </ElDialog>
  </div>
</template>
