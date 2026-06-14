<template>
  <div class="register-container">
    <div class="register-box">
      <h2 class="register-title">🏠 注册账号</h2>
      <el-form :model="registerForm" ref="registerFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="registerForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="验证码" prop="code">
          <div class="code-input">
            <el-input v-model="registerForm.code" placeholder="请输入验证码" />
            <el-button type="primary" @click="sendSmsCode" :disabled="countdown > 0">
              {{ countdown > 0 ? `${countdown}秒` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input type="password" v-model="registerForm.password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="registerForm.role">
            <el-option label="租客" value="tenant" />
            <el-option label="房东" value="owner" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRegister" class="register-btn">注册</el-button>
        </el-form-item>
      </el-form>
      <div class="register-links">
        <span @click="goToLogin" class="link">已有账号？立即登录</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { register, sendSms } from '../../api/auth'

const router = useRouter()
const registerForm = ref({
  username: '',
  phone: '',
  code: '',
  password: '',
  role: 'tenant'
})
const countdown = ref(0)

const handleRegister = async () => {
  try {
    const response = await register(registerForm.value)
    if (response.code === 200) {
      alert('注册成功，请登录')
      router.push('/login')
    } else {
      alert(response.message)
    }
  } catch (error) {
    alert('注册失败')
  }
}

const sendSmsCode = async () => {
  try {
    await sendSms(registerForm.value.phone)
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (error) {
    alert('发送失败')
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.register-box {
  background: white;
  padding: 40px;
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  width: 400px;
}

.register-title {
  text-align: center;
  margin-bottom: 30px;
}

.code-input {
  display: flex;
  gap: 10px;
}

.code-input .el-input {
  flex: 1;
}

.register-btn {
  width: 100%;
}

.register-links {
  text-align: center;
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
