<template>
  <div class="sidebar">
    <div class="sidebar-header">
      <span class="sidebar-logo">⚙️ 管理后台</span>
    </div>
    <el-menu :default-active="activeMenu" class="sidebar-menu" @select="handleSelect">
      <el-menu-item index="dashboard">
        <el-icon><DataBoard /></el-icon>
        <span>数据看板</span>
      </el-menu-item>
      <el-menu-item index="tenants">
        <el-icon><User /></el-icon>
        <span>租客管理</span>
      </el-menu-item>
      <el-menu-item index="owners">
        <el-icon><OfficeBuilding /></el-icon>
        <span>房东管理</span>
      </el-menu-item>
      <el-menu-item index="hotels">
        <el-icon><House /></el-icon>
        <span>民宿审核</span>
      </el-menu-item>
      <el-menu-item index="orders">
        <el-icon><List /></el-icon>
        <span>订单管理</span>
      </el-menu-item>
      <el-menu-item index="reviews">
        <el-icon><Comment /></el-icon>
        <span>评价管理</span>
      </el-menu-item>
      <el-menu-item index="logout">
        <el-icon><ArrowRightBold /></el-icon>
        <span>退出登录</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup>
import { DataBoard, User, OfficeBuilding, House, List, Comment, ArrowRightBold } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { clearUserInfo } from '../utils/storage'

const props = defineProps({
  activeMenu: {
    type: String,
    default: 'dashboard'
  }
})

const emit = defineEmits(['menu-change'])
const router = useRouter()

const handleSelect = (key) => {
  if (key === 'logout') {
    handleLogout()
    return
  }
  emit('menu-change', key)
  const routeMap = {
    dashboard: '/admin',
    tenants: '/admin/tenants',
    owners: '/admin/owners',
    hotels: '/admin/hotels',
    orders: '/admin/orders',
    reviews: '/admin/reviews'
  }
  if (routeMap[key]) {
    router.push(routeMap[key])
  }
}

const handleLogout = () => {
  clearUserInfo()
  router.push('/login')
}
</script>

<style scoped>
.sidebar {
  width: 220px;
  background: linear-gradient(180deg, #1890ff 0%, #096dd9 100%);
  min-height: 100vh;
  color: white !important;
}

.sidebar-header {
  padding: 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
}

.sidebar-logo {
  font-size: 18px;
  font-weight: bold;
}

.sidebar-menu {
  border-right: none;
  background: transparent !important;
}

.sidebar-menu .el-menu-item {
  color: white !important;
  border-radius: 0;
  background: transparent !important;
}

.sidebar-menu .el-menu-item span {
  color: white !important;
}

.sidebar-menu .el-menu-item:hover {
  background: rgba(255, 255, 255, 0.2) !important;
}

.sidebar-menu .el-menu-item.is-active {
  background: rgba(255, 255, 255, 0.3) !important;
}

.sidebar-menu .el-menu-item i {
  color: white !important;
}
</style>
