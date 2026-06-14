<template>
  <div class="reset-container">
    <div class="reset-box">
      <h2 class="reset-title">🔑 重置密码</h2>
      <el-form :model="resetForm" ref="resetFormRef" label-width="80px">
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="resetForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="验证码" prop="code">
          <div class="code-input">
            <el-input v-model="resetForm.code" placeholder="请输入验证码" />
            <el-button type="primary" @click="sendSmsCode" :disabled="countdown > 0">
              {{ countdown > 0 ? `${countdown}秒` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="新密码" prop="password">
          <el-input type="password" v-model="resetForm.password" placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleReset" class="reset-btn">重置密码</el-button>
        </el-form-item>
      </el-form>
      <div class="reset-links">
        <span @click="goToLogin" class="link">返回登录</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { sendSms, resetPassword } from '../../api/auth'

const router = useRouter()
const resetForm = ref({
  phone: '',
  code: '',
  password: ''
})
const countdown = ref(0)

const handleReset = async () => {
  try {
    const response = await resetPassword(resetForm.value)
    if (response.code === 200) {
      alert('密码重置成功，请登录')
      router.push('/login')
    } else {
      alert(response.message)
    }
  } catch (error) {
    alert('重置失败')
  }
}

const sendSmsCode = async () => {
  try {
    await sendSms(resetForm.value.phone)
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
.reset-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.reset-box {
  background: white;
  padding: 40px;
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  width: 400px;
}

.reset-title {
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

.reset-btn {
  width: 100%;
}

.reset-links {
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
