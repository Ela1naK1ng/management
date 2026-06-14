<template>
  <div class="owner-dashboard">
    <div class="dashboard-layout">
      <Sidebar :activeMenu="activeMenu" @menu-change="handleMenuChange" />
      <div class="main-content">
        <div class="header">
          <h1>房东后台</h1>
          <span class="user-name">欢迎，{{ nickname }}</span>
        </div>
        
        <div class="stats-grid">
          <div class="stat-card">
            <el-icon class="stat-icon"><Clock /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ stats.pendingOrders || 0 }}</span>
              <span class="stat-label">待处理订单</span>
            </div>
          </div>
          <div class="stat-card">
            <el-icon class="stat-icon"><Calendar /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ stats.todayOrders || 0 }}</span>
              <span class="stat-label">今日订单</span>
            </div>
          </div>
          <div class="stat-card">
            <el-icon class="stat-icon"><Wallet /></el-icon>
            <div class="stat-info">
              <span class="stat-value">¥{{ stats.totalRevenue || 0 }}</span>
              <span class="stat-label">总收入</span>
            </div>
          </div>
          <div class="stat-card">
            <el-icon class="stat-icon"><House /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ stats.hotelCount || 0 }}</span>
              <span class="stat-label">在售民宿</span>
            </div>
          </div>
        </div>

        <div class="quick-actions">
          <div class="action-card" @click="goToHotelManagement">
            <el-icon><Plus /></el-icon>
            <span>新增民宿</span>
          </div>
          <div class="action-card" @click="goToRoomManagement">
            <el-icon><Grid /></el-icon>
            <span>房间管理</span>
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
import { Clock, Calendar, Wallet, House, Plus, Grid, List, Comment } from '@element-plus/icons-vue'
import Sidebar from '../../components/Sidebar.vue'
import { getOwnerStats } from '../../api/stats'

const router = useRouter()
const activeMenu = ref('dashboard')
const nickname = ref('')
const stats = ref({
  pendingOrders: 0,
  todayOrders: 0,
  totalRevenue: 0,
  hotelCount: 0
})

onMounted(async () => {
  nickname.value = localStorage.getItem('nickname') || '房东'
  await loadStats()
})

const loadStats = async () => {
  try {
    console.log('=== 开始加载房东统计数据 ===')
    const response = await getOwnerStats()
    console.log('统计数据响应:', response)
    
    if (response.code === 200) {
      stats.value = {
        pendingOrders: response.data.pendingOrders || 0,
        todayOrders: response.data.todayOrders || 0,
        totalRevenue: response.data.totalRevenue || 0,
        hotelCount: response.data.hotelCount || 0
      }
      console.log('统计数据加载成功:', stats.value)
    } else {
      console.error('获取统计数据失败:', response.message)
    }
  } catch (error) {
    console.error('=== 加载统计数据异常 ===')
    console.error('错误对象:', error)
    console.error('错误响应:', error.response ? error.response.data : '无响应数据')
  }
}

const handleMenuChange = (menu) => {
  activeMenu.value = menu
}

const goToHotelManagement = () => {
  router.push('/owner/hotels')
}

const goToRoomManagement = () => {
  router.push('/owner/hotels/1/rooms')
}

const goToOrderManagement = () => {
  router.push('/owner/orders')
}

const goToReviewManagement = () => {
  router.push('/owner/reviews')
}
</script>

<style scoped>
.owner-dashboard {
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
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
  background: white;
  padding: 25px;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  font-size: 40px;
  color: #667eea;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  color: #999;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.action-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 30px;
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
  font-size: 32px;
  color: #667eea;
}

.action-card span {
  font-weight: 500;
}
</style>
