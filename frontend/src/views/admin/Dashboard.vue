<template>
  <div class="admin-dashboard">
    <div class="dashboard-layout">
      <AdminSidebar :activeMenu="activeMenu" @menu-change="handleMenuChange" />
      <div class="main-content">
        <div class="header">
          <h1>管理员后台</h1>
          <span class="user-name">欢迎，{{ nickname }}</span>
        </div>
        
        <div class="stats-grid">
          <div class="stat-card">
            <el-icon class="stat-icon"><UserFilled /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ stats.totalUsers || 0 }}</span>
              <span class="stat-label">平台总数</span>
            </div>
          </div>
          <div class="stat-card">
            <el-icon class="stat-icon"><User /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ stats.tenantCount || 0 }}</span>
              <span class="stat-label">租客总数</span>
            </div>
          </div>
          <div class="stat-card">
            <el-icon class="stat-icon"><OfficeBuilding /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ stats.ownerCount || 0 }}</span>
              <span class="stat-label">房东总数</span>
            </div>
          </div>
          <div class="stat-card">
            <el-icon class="stat-icon"><House /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ stats.hotelCount || 0 }}</span>
              <span class="stat-label">民宿总数</span>
            </div>
          </div>
          <div class="stat-card">
            <el-icon class="stat-icon"><List /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ stats.orderCount || 0 }}</span>
              <span class="stat-label">总订单量</span>
            </div>
          </div>
          <div class="stat-card">
            <el-icon class="stat-icon"><Wallet /></el-icon>
            <div class="stat-info">
              <span class="stat-value">¥{{ stats.revenue || 0 }}</span>
              <span class="stat-label">营收数据</span>
            </div>
          </div>
        </div>

        <div class="quick-actions">
          <div class="action-card" @click="goToTenantManagement">
            <el-icon><User /></el-icon>
            <span>租客管理</span>
          </div>
          <div class="action-card" @click="goToOwnerManagement">
            <el-icon><OfficeBuilding /></el-icon>
            <span>房东管理</span>
          </div>
          <div class="action-card" @click="goToHotelAudit">
            <el-icon><DocumentChecked /></el-icon>
            <span>民宿审核</span>
          </div>
          <div class="action-card" @click="goToOrderManagement">
            <el-icon><List /></el-icon>
            <span>订单管理</span>
          </div>
          <div class="action-card" @click="goToReviewManagement">
            <el-icon><Comment /></el-icon>
            <span>评价管理</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { UserFilled, User, OfficeBuilding, House, List, Wallet, DocumentChecked, Comment } from '@element-plus/icons-vue'
import AdminSidebar from '../../components/AdminSidebar.vue'
import axios from '../../api/axios.js'

const router = useRouter()
const activeMenu = ref('dashboard')
const nickname = ref('')
const stats = ref({
  totalUsers: 0,
  tenantCount: 0,
  ownerCount: 0,
  hotelCount: 0,
  orderCount: 0,
  revenue: 0
})

onMounted(() => {
  nickname.value = localStorage.getItem('nickname') || '管理员'
  loadStats()
})

const loadStats = async () => {
  try {
    console.log('=== 开始获取统计数据 ===')
    console.log('请求URL:', '/admin/stats')
    console.log('当前token:', localStorage.getItem('token'))
    
    const response = await axios.get('/admin/stats')
    
    console.log('响应数据:', response)
    
    if (response.code === 200) {
      stats.value = response.data
      console.log('统计数据加载成功:', stats.value)
    } else {
      console.error('响应码不为200:', response.code, response.message)
    }
  } catch (error) {
    console.error('=== 获取统计数据失败 ===')
    console.error('错误对象:', error)
    if (error.response) {
      console.error('响应状态:', error.response.status)
      console.error('响应数据:', error.response.data)
      console.error('响应头:', error.response.headers)
    } else if (error.request) {
      console.error('请求对象:', error.request)
    } else {
      console.error('错误信息:', error.message)
    }
    console.error('错误配置:', error.config)
  }
}

const handleMenuChange = (menu) => {
  activeMenu.value = menu
}

const goToTenantManagement = () => {
  router.push('/admin/tenants')
}

const goToOwnerManagement = () => {
  router.push('/admin/owners')
}

const goToHotelAudit = () => {
  router.push('/admin/hotels')
}

const goToOrderManagement = () => {
  router.push('/admin/orders')
}

const goToReviewManagement = () => {
  router.push('/admin/reviews')
}
</script>

<style scoped>
.admin-dashboard {
  min-height: 100vh;
  background: #f5f7fa;
}

.dashboard-layout {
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
  margin-bottom: 30px;
}

.user-name {
  color: #666;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 15px;
  background: white;
  padding: 20px;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  font-size: 32px;
  color: #1890ff;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  color: #999;
  font-size: 14px;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
}

.action-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 25px;
  background: white;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: transform 0.3s;
}

.action-card:hover {
  transform: translateY(-5px);
}

.action-card .el-icon {
  font-size: 28px;
  color: #1890ff;
}

.action-card span {
  font-weight: 500;
}
</style>