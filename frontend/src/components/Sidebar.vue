<template>
  <div class="sidebar">
    <div class="sidebar-header">
      <span class="sidebar-logo">🏠 房东后台</span>
    </div>
    <el-menu :default-active="activeMenu" class="sidebar-menu" @select="handleSelect">
      <el-menu-item index="dashboard">
        <el-icon><DataBoard /></el-icon>
        <span>数据看板</span>
      </el-menu-item>
      <el-menu-item index="hotels">
        <el-icon><House /></el-icon>
        <span>民宿管理</span>
      </el-menu-item>
      <el-menu-item index="orders">
        <el-icon><List /></el-icon>
        <span>订单管理</span>
      </el-menu-item>
      <el-menu-item index="reviews">
        <el-icon><Comment /></el-icon>
        <span>评价管理</span>
      </el-menu-item>
      <el-menu-item index="profile">
        <el-icon><User /></el-icon>
        <span>个人资料</span>
      </el-menu-item>
      <el-menu-item index="ArrowRightBold" @click="handleArrowRightBold">
        <el-icon><ArrowRightBold /></el-icon>
        <span>退出登录</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup>
import { DataBoard, House, List, Comment, User, ArrowRightBold } from '@element-plus/icons-vue'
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
  if (key === 'ArrowRightBold') return
  emit('menu-change', key)
  const routeMap = {
    dashboard: '/owner',
    hotels: '/owner/hotels',
    orders: '/owner/orders',
    reviews: '/owner/reviews',
    profile: '/owner/profile'
  }
  if (routeMap[key]) {
    router.push(routeMap[key])
  }
}

const handleArrowRightBold = () => {
  clearUserInfo()
  router.push('/login')
}
</script>

<style scoped>
.sidebar {
  width: 220px;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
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
