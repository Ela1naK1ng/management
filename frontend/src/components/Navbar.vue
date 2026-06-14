<template>
  <el-header class="navbar">
    <div class="navbar-left">
      <span class="logo">🏠 民宿管理系统</span>
    </div>
    <div class="navbar-right">
      <el-button v-if="!isLoggedIn" @click="goToLogin" type="text">登录</el-button>
      <el-button v-if="!isLoggedIn" @click="goToRegister" type="primary">注册</el-button>
      <el-dropdown v-else>
        <span class="user-info">
          <el-icon class="user-icon"><User /></el-icon>
          {{ userInfo.nickname || '用户' }}
          <el-icon class="arrow-icon"><ArrowDown /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="goToProfile">个人中心</el-dropdown-item>
            <el-dropdown-item @click="handleLogout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </el-header>
</template>

<script setup>
import { ref, computed } from 'vue'
import { User, ArrowDown } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { getUserInfo, clearUserInfo } from '../utils/storage'

const router = useRouter()
const userInfo = ref(getUserInfo())

const isLoggedIn = computed(() => {
  return localStorage.getItem('token') !== null
})

const goToLogin = () => {
  router.push('/login')
}

const goToRegister = () => {
  router.push('/register')
}

const goToProfile = () => {
  const role = localStorage.getItem('role')
  if (role === '管理员') {
    router.push('/admin')
  } else if (role === '房东') {
    router.push('/owner/profile')
  } else {
    router.push('/profile')
  }
}

const handleLogout = () => {
  clearUserInfo()
  router.push('/login')
}
</script>

<style scoped>
.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.navbar-left .logo {
  font-size: 18px;
  font-weight: bold;
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 20px;
  transition: background 0.3s;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.2);
}

.user-icon, .arrow-icon {
  font-size: 16px;
}

.el-button--text {
  color: white;
}

.el-button--text:hover {
  color: rgba(255, 255, 255, 0.8);
}

.el-button--primary {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.el-button--primary:hover {
  background: rgba(255, 255, 255, 0.3);
}
</style>