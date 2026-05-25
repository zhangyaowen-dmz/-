
<script setup lang="ts">
import { ref, reactive } from 'vue'
import { Shield, Plus, Edit, Trash2, Search } from '@element-plus/icons-vue'
import { ElMessage, ElDialog } from 'element-plus'

interface Role {
  id: number
  name: string
  code: string
  description: string
  createdAt: string
}

const roles = ref<Role[]>([
  { id: 1, name: '超级管理员', code: 'admin', description: '系统最高权限', createdAt: '2024-01-01 10:00:00' },
  { id: 2, name: '管理员', code: 'manager', description: '管理权限', createdAt: '2024-01-02 10:00:00' },
  { id: 3, name: '普通用户', code: 'user', description: '普通权限', createdAt: '2024-01-03 10:00:00' }
])

const searchQuery = ref('')
const showAddDialog = ref(false)
const showEditDialog = ref(false)

const form = reactive({
  name: '',
  code: '',
  description: ''
})

const editingRole = ref<Role | null>(null)

const filteredRoles = ref(roles.value)

function handleSearch() {
  if (!searchQuery.value) {
    filteredRoles.value = roles.value
    return
  }
  filteredRoles.value = roles.value.filter(role =>
    role.name.includes(searchQuery.value) ||
    role.code.includes(searchQuery.value)
  )
}

function openAddDialog() {
  showAddDialog.value = true
  Object.assign(form, { name: '', code: '', description: '' })
}

function openEditDialog(role: Role) {
  editingRole.value = role
  Object.assign(form, { name: role.name, code: role.code, description: role.description })
  showEditDialog.value = true
}

function handleAdd() {
  if (!form.name || !form.code) {
    ElMessage.error('请填写角色名称和编码')
    return
  }
  const newRole: Role = {
    id: Date.now(),
    name: form.name,
    code: form.code,
    description: form.description,
    createdAt: new Date().toLocaleString('zh-CN')
  }
  roles.value.push(newRole)
  filteredRoles.value = roles.value
  showAddDialog.value = false
  ElMessage.success('添加成功')
}

function handleEdit() {
  if (!editingRole.value) return
  const index = roles.value.findIndex(r => r.id === editingRole.value!.id)
  if (index !== -1) {
    roles.value[index].name = form.name
    roles.value[index].code = form.code
    roles.value[index].description = form.description
  }
  filteredRoles.value = roles.value
  showEditDialog.value = false
  ElMessage.success('修改成功')
}

function handleDelete(id: number) {
  ElDialog.confirm({
    title: '确认删除',
    message: '确定要删除该角色吗？',
    onConfirm: () => {
      roles.value = roles.value.filter(r => r.id !== id)
      filteredRoles.value = roles.value
      ElMessage.success('删除成功')
    }
  })
}
</script>

<template>
  <div class="bg-white rounded-xl shadow-sm">
    <div class="flex items-center justify-between p-6 border-b">
      <div class="flex items-center gap-3">
        <div class="p-2 bg-green-100 rounded-lg">
          <Shield class="w-6 h-6 text-green-600" />
        </div>
        <div>
          <h1 class="text-lg font-semibold text-gray-800">角色管理</h1>
          <p class="text-sm text-gray-500">管理系统角色</p>
        </div>
      </div>
      <button
        class="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
        @click="openAddDialog"
      >
        <Plus class="w-4 h-4" />
        添加角色
      </button>
    </div>
    <div class="p-6">
      <div class="relative mb-4">
        <Search class="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" />
        <input
          v-model="searchQuery"
          type="text"
          placeholder="搜索角色名称或编码..."
          class="w-full pl-10 pr-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
          @keyup.enter="handleSearch"
        />
      </div>
      <div class="overflow-x-auto">
        <table class="w-full">
          <thead>
            <tr class="bg-gray-50">
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">角色名称</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">角色编码</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">描述</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">创建时间</th>
              <th class="px-4 py-3 text-right text-sm font-medium text-gray-600">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="role in filteredRoles" :key="role.id" class="border-b">
              <td class="px-4 py-3 text-sm text-gray-800">{{ role.name }}</td>
              <td class="px-4 py-3 text-sm text-gray-800">{{ role.code }}</td>
              <td class="px-4 py-3 text-sm text-gray-800">{{ role.description }}</td>
              <td class="px-4 py-3 text-sm text-gray-600">{{ role.createdAt }}</td>
              <td class="px-4 py-3">
                <div class="flex items-center justify-end gap-2">
                  <button
                    class="p-2 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                    @click="openEditDialog(role)"
                  >
                    <Edit class="w-4 h-4" />
                  </button>
                  <button
                    class="p-2 text-red-600 hover:bg-red-50 rounded-lg transition-colors"
                    @click="handleDelete(role.id)"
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
    <ElDialog title="添加角色" v-model="showAddDialog" @confirm="handleAdd">
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">角色名称</label>
          <input v-model="form.name" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">角色编码</label>
          <input v-model="form.code" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">描述</label>
          <textarea v-model="form.description" class="w-full px-3 py-2 border border-gray-300 rounded-lg" rows="3"></textarea>
        </div>
      </div>
    </ElDialog>
    <ElDialog title="编辑角色" v-model="showEditDialog" @confirm="handleEdit">
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">角色名称</label>
          <input v-model="form.name" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">角色编码</label>
          <input v-model="form.code" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">描述</label>
          <textarea v-model="form.description" class="w-full px-3 py-2 border border-gray-300 rounded-lg" rows="3"></textarea>
        </div>
      </div>
    </ElDialog>
  </div>
</template>
