<template>
  <div class="admin-owner-management">
    <div class="layout">
      <AdminSidebar :activeMenu="'owners'" @menu-change="handleMenuChange" />
      <div class="main-content">
        <div class="header">
          <h1>房东管理</h1>
          <el-input v-model="searchKeyword" placeholder="搜索房东" class="search-input" />
        </div>

        <div class="owner-table">
          <el-table :data="filteredOwners" border>
            <el-table-column prop="id" label="ID" />
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="phone" label="手机号" />
            <el-table-column prop="nickname" label="昵称" />
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <span :class="['status-tag', Number(scope.row.status) !== 0 ? 'enabled' : 'disabled']">
                  {{ Number(scope.row.status) !== 0 ? '正常' : '禁用' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="auditStatus" label="审核状态">
              <template #default="scope">
                <span :class="['audit-tag', getAuditClass(scope.row.auditStatus)]">
                  {{ getAuditText(scope.row.auditStatus) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="注册时间">
              <template #default="scope">{{ formatDate(scope.row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作">
              <template #default="scope">
                <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
                <el-button size="small" @click="handleResetPassword(scope.row.id)">重置密码</el-button>
                <el-button v-if="Number(scope.row.status) !== 0" size="small" type="danger" @click="handleDisableUser(scope.row.id)">禁用</el-button>
                <el-button v-if="Number(scope.row.status) === 0" size="small" type="primary" @click="handleEnableUser(scope.row.id)">启用</el-button>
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
import { getOwners, disableUser as disableUserApi, enableUser as enableUserApi, resetPassword as resetPasswordApi } from '../../api/user'

const searchKeyword = ref('')
const owners = ref([])

const filteredOwners = computed(() => {
  if (!searchKeyword.value) return owners.value
  return owners.value.filter(o => 
    o.username.includes(searchKeyword.value) || 
    o.phone.includes(searchKeyword.value) ||
    o.nickname.includes(searchKeyword.value)
  )
})

onMounted(async () => {
  await loadOwners()
})

const loadOwners = async () => {
  try {
    console.log('正在加载房东列表...')
    const token = localStorage.getItem('token')
    console.log('当前token:', token)
    const response = await getOwners({ pageNum: 1, pageSize: 10 })
    console.log('房东列表API响应:', response)
    if (response.code === 200) {
      owners.value = response.data.records
      console.log('房东列表数据:', owners.value)
      // 打印每条数据的状态值和类型
      owners.value.forEach((item, index) => {
        console.log(`房东${index + 1}: status=${item.status}, 类型=${typeof item.status}`)
      })
    } else {
      console.error('API返回错误:', response.message)
    }
  } catch (error) {
    console.error('加载房东列表失败:', error)
    if (error.response) {
      console.error('响应状态:', error.response.status)
      console.error('响应数据:', error.response.data)
    }
  }
}

const handleMenuChange = (menu) => {}

const getAuditText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已驳回' }
  return map[status] || status
}

const getAuditClass = (status) => {
  const map = { 0: 'pending', 1: 'approved', 2: 'rejected' }
  return map[status] || ''
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const viewDetail = (owner) => {
  console.log(owner)
}

const handleResetPassword = async (id) => {
  if (!confirm('确定要重置密码吗？新密码将发送到用户手机')) return
  try {
    await resetPasswordApi(id)
    alert('密码已重置')
  } catch (error) {
    alert('操作失败')
  }
}

const handleDisableUser = async (id) => {
  if (!confirm('确定要禁用该用户吗？')) return
  try {
    await disableUserApi(id)
    loadOwners()
    alert('禁用成功')
  } catch (error) {
    alert('操作失败')
  }
}

const handleEnableUser = async (id) => {
  try {
    await enableUserApi(id)
    loadOwners()
    alert('启用成功')
  } catch (error) {
    alert('操作失败')
  }
}
</script>

<style scoped>
.admin-owner-management {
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

.owner-table {
  background: white;
  border-radius: 15px;
  padding: 20px;
}

.status-tag, .audit-tag {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
}

.status-tag.enabled, .audit-tag.approved {
  background: #d4edda;
  color: #155724;
}

.status-tag.disabled {
  background: #f8d7da;
  color: #721c24;
}

.audit-tag.pending {
  background: #fff3cd;
  color: #856404;
}

.audit-tag.rejected {
  background: #f8d7da;
  color: #721c24;
}
</style>