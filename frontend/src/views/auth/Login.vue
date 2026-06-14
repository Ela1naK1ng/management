<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="login-title">🏠 民宿管理系统</h2>
      <p class="login-subtitle">欢迎登录</p>
      <el-form :model="loginForm" ref="loginFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input type="password" v-model="loginForm.password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" class="login-btn">登录</el-button>
        </el-form-item>
      </el-form>
      <div class="login-links">
        <span @click="goToRegister" class="link">立即注册</span>
        <span @click="goToResetPassword" class="link">忘记密码</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../../api/auth'
import { setToken, setUserInfo } from '../../utils/storage'

const router = useRouter()
const loginForm = ref({
  username: '',
  password: ''
})

const handleLogin = async () => {
  try {
    const response = await login(loginForm.value)
    if (response.code === 200) {
      console.log('登录成功，后端返回数据:', response.data)
      setToken(response.data.accessToken)
      setUserInfo({
        userId: response.data.userId,
        role: response.data.roleName,
        nickname: response.data.username
      })
      const role = response.data.roleName
      console.log('当前角色:', role)
      if (role === 'admin') {
        console.log('跳转到管理员后台')
        router.push('/admin')
      } else if (role === 'owner') {
        console.log('跳转到房东后台')
        router.push('/owner')
      } else {
        console.log('跳转到租客首页')
        router.push('/')
      }
    } else {
      alert(response.message)
    }
  } catch (error) {
    console.error('登录失败:', error)
    alert('登录失败')
  }
}

const goToRegister = () => {
  router.push('/register')
}

const goToResetPassword = () => {
  router.push('/reset-password')
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  background: white;
  padding: 40px;
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  width: 400px;
}

.login-title {
  text-align: center;
  margin-bottom: 5px;
}

.login-subtitle {
  text-align: center;
  color: #999;
  margin-bottom: 30px;
}

.login-btn {
  width: 100%;
}

.login-links {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

.link {
  color: #667eea;
  cursor: pointer;
}

.link:hover {
  text-decoration: underline;
}
</style>
