<template>
  <div class="forbidden-page">
    <div class="error-content">
      <el-icon class="error-icon"><Lock /></el-icon>
      <h1>403</h1>
      <p>抱歉，您没有访问权限</p>
      <p>您的账户没有权限访问此页面</p>
      <el-button type="primary" @click="goBack">返回首页</el-button>
    </div>
  </div>
</template>

<script setup>
import { Lock } from '@element-plus/icons-vue'

const goBack = () => {
  window.location.href = '/'
}
</script>

<style scoped>
.forbidden-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #f5f7fa;
}

.error-content {
  text-align: center;
}

.error-icon {
  font-size: 80px;
  color: #e74c3c;
  margin-bottom: 20px;
}

h1 {
  font-size: 64px;
  margin-bottom: 20px;
  color: #333;
}

p {
  color: #666;
  margin-bottom: 10px;
}

.el-button {
  margin-top: 30px;
}
</style>
