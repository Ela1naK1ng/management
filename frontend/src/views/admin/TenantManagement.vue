<template>
  <div class="admin-tenant-management">
    <div class="layout">
      <AdminSidebar :activeMenu="'tenants'" @menu-change="handleMenuChange" />
      <div class="main-content">
        <div class="header">
          <h1>租客管理</h1>
          <el-input v-model="searchKeyword" placeholder="搜索租客" class="search-input" />
        </div>

        <div class="tenant-table">
          <el-table :data="filteredTenants" border>
            <el-table-column prop="id" label="ID" />
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="phone" label="手机号" />
            <el-table-column prop="nickname" label="昵称" />
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <span :class="['status-tag', scope.row.status === 1 ? 'enabled' : 'disabled']">
                  {{ scope.row.status === 1 ? '正常' : '禁用' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="注册时间">
              <template #default="scope">{{ formatDate(scope.row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作">
              <template #default="scope">
                <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
                <el-button v-if="scope.row.status === 1" size="small" type="danger" @click="handleDisableUser(scope.row.id)">禁用</el-button>
                <el-button v-if="scope.row.status === 0" size="small" type="primary" @click="handleEnableUser(scope.row.id)">启用</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import AdminSidebar from '../../components/AdminSidebar.vue'
import { getTenants, disableUser as disableUserApi, enableUser as enableUserApi } from '../../api/user'

const searchKeyword = ref('')
const tenants = ref([])

const filteredTenants = computed(() => {
  if (!searchKeyword.value) return tenants.value
  return tenants.value.filter(t => 
    t.username.includes(searchKeyword.value) || 
    t.phone.includes(searchKeyword.value) ||
    t.nickname.includes(searchKeyword.value)
  )
})

onMounted(async () => {
  await loadTenants()
})

const loadTenants = async () => {
  try {
    console.log('正在加载租客列表...')
    const token = localStorage.getItem('token')
    console.log('当前token:', token)
    const response = await getTenants({ pageNum: 1, pageSize: 10 })
    console.log('租客列表API响应:', response)
    if (response.code === 200) {
      tenants.value = response.data.records
      console.log('租客列表数据:', tenants.value)
    } else {
      console.error('API返回错误:', response.message)
    }
  } catch (error) {
    console.error('加载租客列表失败:', error)
    if (error.response) {
      console.error('响应状态:', error.response.status)
      console.error('响应数据:', error.response.data)
    }
  }
}

const handleMenuChange = (menu) => {}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const viewDetail = (tenant) => {
  console.log(tenant)
}

const handleDisableUser = async (id) => {
  if (!confirm('确定要禁用该用户吗？')) return
  try {
    await disableUserApi(id)
    loadTenants()
    alert('禁用成功')
  } catch (error) {
    alert('操作失败')
  }
}

const handleEnableUser = async (id) => {
  try {
    await enableUserApi(id)
    loadTenants()
    alert('启用成功')
  } catch (error) {
    alert('操作失败')
  }
}
</script>

<style scoped>
.admin-tenant-management {
  min-height: 100vh;
  background: #f5f7fa;
}

.layout {
  display: flex;
}

.main-content {
  flex: 1;
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-input {
  width: 300px;
}

.tenant-table {
  background: white;
  border-radius: 15px;
  padding: 20px;
}

.status-tag {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
}

.status-tag.enabled {
  background: #d4edda;
  color: #155724;
}

.status-tag.disabled {
  background: #f8d7da;
  color: #721c24;
}
</style>