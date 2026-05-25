
<script setup lang="ts">
import { ref, reactive } from 'vue'
import { LayoutMenu, Plus, Edit, Trash2, ChevronRight } from '@element-plus/icons-vue'
import { ElMessage, ElDialog } from 'element-plus'

interface Menu {
  id: number
  parentId: number
  name: string
  path: string
  component: string
  icon: string
  sort: number
  status: number
  children?: Menu[]
}

const menus = ref<Menu[]>([
  { id: 1, parentId: 0, name: '系统管理', path: '/system', component: '', icon: 'Setting', sort: 1, status: 1, children: [
    { id: 11, parentId: 1, name: '用户管理', path: '/users', component: 'Users', icon: 'User', sort: 1, status: 1 },
    { id: 12, parentId: 1, name: '角色管理', path: '/roles', component: 'Roles', icon: 'Shield', sort: 2, status: 1 },
    { id: 13, parentId: 1, name: '菜单管理', path: '/menus', component: 'Menus', icon: 'Menu', sort: 3, status: 1 }
  ]},
  { id: 2, parentId: 0, name: '首页', path: '/', component: 'Home', icon: 'Home', sort: 0, status: 1 }
])

const showAddDialog = ref(false)
const showEditDialog = ref(false)
const expandedMenuIds = ref<number[]>([1])

const form = reactive({
  parentId: 0,
  name: '',
  path: '',
  component: '',
  icon: '',
  sort: 0,
  status: 1
})

const editingMenu = ref<Menu | null>(null)

function toggleExpand(id: number) {
  const index = expandedMenuIds.value.indexOf(id)
  if (index > -1) {
    expandedMenuIds.value.splice(index, 1)
  } else {
    expandedMenuIds.value.push(id)
  }
}

function hasChildren(menu: Menu): boolean {
  return menu.children && menu.children.length > 0
}

function isExpanded(id: number): boolean {
  return expandedMenuIds.value.includes(id)
}

function getParentOptions(): { value: number; label: string }[] {
  const options = [{ value: 0, label: '顶级菜单' }]
  function addOptions(menuList: Menu[], prefix = '') {
    menuList.forEach(menu => {
      options.push({ value: menu.id, label: prefix + menu.name })
      if (menu.children) {
        addOptions(menu.children, prefix + '├─ ')
      }
    })
  }
  addOptions(menus.value)
  return options
}

function openAddDialog() {
  showAddDialog.value = true
  Object.assign(form, { parentId: 0, name: '', path: '', component: '', icon: '', sort: 0, status: 1 })
}

function openEditDialog(menu: Menu) {
  editingMenu.value = menu
  Object.assign(form, {
    parentId: menu.parentId,
    name: menu.name,
    path: menu.path,
    component: menu.component,
    icon: menu.icon,
    sort: menu.sort,
    status: menu.status
  })
  showEditDialog.value = true
}

function handleAdd() {
  if (!form.name) {
    ElMessage.error('请填写菜单名称')
    return
  }
  const newMenu: Menu = {
    id: Date.now(),
    parentId: form.parentId,
    name: form.name,
    path: form.path,
    component: form.component,
    icon: form.icon,
    sort: form.sort,
    status: form.status
  }
  if (form.parentId === 0) {
    menus.value.push(newMenu)
  } else {
    function findParent(menuList: Menu[]): Menu | null {
      for (const menu of menuList) {
        if (menu.id === form.parentId) return menu
        if (menu.children) {
          const found = findParent(menu.children)
          if (found) return found
        }
      }
      return null
    }
    const parent = findParent(menus.value)
    if (parent) {
      if (!parent.children) parent.children = []
      parent.children.push(newMenu)
    }
  }
  showAddDialog.value = false
  ElMessage.success('添加成功')
}

function handleEdit() {
  if (!editingMenu.value) return
  function updateMenu(menuList: Menu[]): boolean {
    for (const menu of menuList) {
      if (menu.id === editingMenu.value!.id) {
        menu.name = form.name
        menu.path = form.path
        menu.component = form.component
        menu.icon = form.icon
        menu.sort = form.sort
        menu.status = form.status
        return true
      }
      if (menu.children && updateMenu(menu.children)) {
        return true
      }
    }
    return false
  }
  updateMenu(menus.value)
  showEditDialog.value = false
  ElMessage.success('修改成功')
}

function handleDelete(id: number) {
  ElDialog.confirm({
    title: '确认删除',
    message: '确定要删除该菜单吗？',
    onConfirm: () => {
      menus.value = menus.value.filter(m => m.id !== id)
      menus.value.forEach(menu => {
        if (menu.children) {
          menu.children = menu.children.filter(m => m.id !== id)
        }
      })
      ElMessage.success('删除成功')
    }
  })
}
</script>

<template>
  <div class="bg-white rounded-xl shadow-sm">
    <div class="flex items-center justify-between p-6 border-b">
      <div class="flex items-center gap-3">
        <div class="p-2 bg-purple-100 rounded-lg">
          <LayoutMenu class="w-6 h-6 text-purple-600" />
        </div>
        <div>
          <h1 class="text-lg font-semibold text-gray-800">菜单管理</h1>
          <p class="text-sm text-gray-500">管理系统菜单</p>
        </div>
      </div>
      <button
        class="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
        @click="openAddDialog"
      >
        <Plus class="w-4 h-4" />
        添加菜单
      </button>
    </div>
    <div class="p-6">
      <div class="space-y-2">
        <template v-for="menu in menus" :key="menu.id">
          <div class="flex items-center gap-2 p-3 bg-gray-50 rounded-lg">
            <button
              v-if="hasChildren(menu)"
              class="p-1 text-gray-400 hover:text-gray-600"
              @click="toggleExpand(menu.id)"
            >
              <ChevronRight
                class="w-4 h-4 transition-transform"
                :class="isExpanded(menu.id) ? 'rotate-90' : ''"
              />
            </button>
            <span v-else class="w-6"></span>
            <span class="flex-1 text-sm font-medium text-gray-800">{{ menu.name }}</span>
            <span class="text-xs text-gray-500">{{ menu.path || '无路径' }}</span>
            <span
              class="px-2 py-1 text-xs font-medium rounded-full"
              :class="menu.status === 1 ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'"
            >
              {{ menu.status === 1 ? '启用' : '禁用' }}
            </span>
            <div class="flex items-center gap-2 ml-4">
              <button
                class="p-1.5 text-blue-600 hover:bg-blue-50 rounded"
                @click="openEditDialog(menu)"
              >
                <Edit class="w-4 h-4" />
              </button>
              <button
                class="p-1.5 text-red-600 hover:bg-red-50 rounded"
                @click="handleDelete(menu.id)"
              >
                <Trash2 class="w-4 h-4" />
              </button>
            </div>
          </div>
          <div
            v-if="hasChildren(menu) && isExpanded(menu.id)"
            class="ml-6 space-y-2"
          >
            <div
              v-for="child in menu.children"
              :key="child.id"
              class="flex items-center gap-2 p-3 bg-gray-50 rounded-lg"
            >
              <span class="text-gray-300">├─</span>
              <span class="flex-1 text-sm text-gray-700">{{ child.name }}</span>
              <span class="text-xs text-gray-500">{{ child.path }}</span>
              <span
                class="px-2 py-1 text-xs font-medium rounded-full"
                :class="child.status === 1 ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'"
              >
                {{ child.status === 1 ? '启用' : '禁用' }}
              </span>
              <div class="flex items-center gap-2 ml-4">
                <button
                  class="p-1.5 text-blue-600 hover:bg-blue-50 rounded"
                  @click="openEditDialog(child)"
                >
                  <Edit class="w-4 h-4" />
                </button>
                <button
                  class="p-1.5 text-red-600 hover:bg-red-50 rounded"
                  @click="handleDelete(child.id)"
                >
                  <Trash2 class="w-4 h-4" />
                </button>
              </div>
            </div>
          </div>
        </template>
      </div>
    </div>
    <ElDialog title="添加菜单" v-model="showAddDialog" @confirm="handleAdd">
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">上级菜单</label>
          <select v-model="form.parentId" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
            <option v-for="option in getParentOptions()" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">菜单名称</label>
          <input v-model="form.name" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">路由路径</label>
          <input v-model="form.path" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">组件路径</label>
          <input v-model="form.component" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">图标</label>
          <input v-model="form.icon" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">排序</label>
          <input v-model.number="form.sort" type="number" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">状态</label>
          <select v-model="form.status" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
            <option :value="1">启用</option>
            <option :value="0">禁用</option>
          </select>
        </div>
      </div>
    </ElDialog>
    <ElDialog title="编辑菜单" v-model="showEditDialog" @confirm="handleEdit">
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">上级菜单</label>
          <select v-model="form.parentId" class="w-full px-3 py-2 border border-gray-300 rounded-lg" :disabled="true">
            <option v-for="option in getParentOptions()" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">菜单名称</label>
          <input v-model="form.name" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">路由路径</label>
          <input v-model="form.path" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">组件路径</label>
          <input v-model="form.component" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">图标</label>
          <input v-model="form.icon" type="text" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">排序</label>
          <input v-model.number="form.sort" type="number" class="w-full px-3 py-2 border border-gray-300 rounded-lg" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">状态</label>
          <select v-model="form.status" class="w-full px-3 py-2 border border-gray-300 rounded-lg">
            <option :value="1">启用</option>
            <option :value="0">禁用</option>
          </select>
        </div>
      </div>
    </ElDialog>
  </div>
</template>
