<template>
  <div class="profile-page">
    <Navbar />
    <div class="profile-content">
      <div class="profile-header">
        <div class="avatar-section">
          <el-avatar :size="120" :src="userInfo.avatar">
            <User />
          </el-avatar>
          <h2>{{ userInfo.nickname || '用户' }}</h2>
          <p>{{ userInfo.role === 'tenant' ? '租客' : userInfo.role }}</p>
        </div>
      </div>

      <div class="menu-section">
        <div class="menu-item" @click="activeMenu = 'info'">
          <el-icon><User /></el-icon>
          <span>个人信息</span>
        </div>
        <div class="menu-item" @click="activeMenu = 'password'">
          <el-icon><Lock /></el-icon>
          <span>修改密码</span>
        </div>
        <div class="menu-item" @click="activeMenu = 'orders'">
          <el-icon><ShoppingCart /></el-icon>
          <span>我的订单</span>
        </div>
      </div>

      <div class="content-section">
        <div v-if="activeMenu === 'info'" class="info-form">
          <h3>个人信息</h3>
          <el-form :model="infoForm">
            <el-form-item label="昵称">
              <el-input v-model="infoForm.nickname" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="infoForm.phone" disabled />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="updateInfo">保存修改</el-button>
            </el-form-item>
          </el-form>
        </div>

        <div v-if="activeMenu === 'password'" class="password-form">
          <h3>修改密码</h3>
          <el-form :model="passwordForm">
            <el-form-item label="原密码">
              <el-input type="password" v-model="passwordForm.oldPassword" />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input type="password" v-model="passwordForm.newPassword" />
            </el-form-item>
            <el-form-item label="确认密码">
              <el-input type="password" v-model="passwordForm.confirmPassword" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="updatePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </div>

        <div v-if="activeMenu === 'orders'" class="orders-link">
          <el-button type="primary" @click="goToOrders">查看我的订单</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, ShoppingCart } from '@element-plus/icons-vue'
import Navbar from '../../components/Navbar.vue'

const router = useRouter()
const activeMenu = ref('info')
const userInfo = ref({
  nickname: '',
  phone: '',
  role: ''
})

const infoForm = ref({
  nickname: '',
  phone: ''
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

onMounted(() => {
  userInfo.value.nickname = localStorage.getItem('nickname') || '用户'
  userInfo.value.role = localStorage.getItem('role') || 'tenant'
  infoForm.value.nickname = userInfo.value.nickname
})

const updateInfo = () => {
  localStorage.setItem('nickname', infoForm.value.nickname)
  userInfo.value.nickname = infoForm.value.nickname
  alert('修改成功')
}

const updatePassword = () => {
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    alert('两次密码不一致')
    return
  }
  alert('密码修改成功')
  passwordForm.value = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
}

const goToOrders = () => {
  router.push('/orders')
}
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
}

.profile-content {
  max-width: 800px;
  margin: 0 auto;
  padding: 30px;
}

.profile-header {
  text-align: center;
  margin-bottom: 30px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar-section h2 {
  margin-top: 20px;
  margin-bottom: 5px;
}

.avatar-section p {
  color: #999;
}

.menu-section {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
}

.menu-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 20px;
  background: white;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: background 0.3s;
}

.menu-item:hover {
  background: #f8f9fa;
}

.content-section {
  background: white;
  padding: 30px;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.info-form h3, .password-form h3 {
  margin-bottom: 20px;
}

.orders-link {
  text-align: center;
  padding: 40px;
}
</style>