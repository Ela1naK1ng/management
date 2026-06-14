<template>
  <div class="owner-profile">
    <div class="layout">
      <Sidebar :activeMenu="'profile'" @menu-change="handleMenuChange" />
      <div class="main-content">
        <div class="header">
          <h1>个人资料</h1>
        </div>

        <div class="profile-card">
          <div class="card-section">
            <h3>基本信息</h3>
            <el-form :model="profileForm">
              <el-form-item label="昵称">
                <el-input v-model="profileForm.nickname" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="profileForm.phone" disabled />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="updateProfile">保存修改</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div class="card-section">
            <h3>收款账户</h3>
            <el-form :model="bankForm">
              <el-form-item label="开户名">
                <el-input v-model="bankForm.realName" />
              </el-form-item>
              <el-form-item label="银行卡号">
                <el-input v-model="bankForm.bankCard" />
              </el-form-item>
              <el-form-item label="开户行">
                <el-input v-model="bankForm.bankName" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="updateBank">保存账户</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div class="card-section">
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
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Sidebar from '../../components/Sidebar.vue'

const profileForm = ref({
  nickname: '',
  phone: ''
})

const bankForm = ref({
  realName: '',
  bankCard: '',
  bankName: ''
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

onMounted(() => {
  profileForm.value.nickname = localStorage.getItem('nickname') || '房东'
})

const handleMenuChange = (menu) => {}

const updateProfile = () => {
  localStorage.setItem('nickname', profileForm.value.nickname)
  alert('修改成功')
}

const updateBank = () => {
  alert('账户信息已保存')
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
</script>

<style scoped>
.owner-profile {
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
  margin-bottom: 20px;
}

.profile-card {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.card-section {
  background: white;
  padding: 20px;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.card-section h3 {
  margin-bottom: 20px;
}
</style>
