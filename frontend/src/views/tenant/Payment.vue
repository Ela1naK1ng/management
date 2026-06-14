<template>
  <div class="payment-page">
    <Navbar />
    <div class="payment-content" v-if="order">
      <h2>支付订单</h2>
      
      <div class="order-summary">
        <h3>订单信息</h3>
        <div class="summary-row">
          <span class="label">订单编号</span>
          <span>{{ order.orderNo }}</span>
        </div>
        <div class="room-info">
          <img :src="order.roomImage" class="room-image" />
          <div class="room-detail">
            <h4>{{ order.hotelName }}</h4>
            <p>{{ order.roomName }}</p>
            <span>{{ order.checkInDate }} - {{ order.checkOutDate }} 共{{ order.nights }}晚</span>
          </div>
        </div>
      </div>

      <div class="payment-info">
        <h3>费用明细</h3>
        <div class="info-row">
          <span class="label">房费</span>
          <span>¥{{ order.roomPrice }} x {{ order.nights }}晚</span>
        </div>
        <div class="info-row">
          <span class="label">押金</span>
          <span>¥{{ order.deposit }}</span>
        </div>
        <div class="total-row">
          <span class="label">应付总额</span>
          <span class="total">¥{{ order.totalAmount }}</span>
        </div>
      </div>

      <div class="payment-method">
        <h3>支付方式</h3>
        <div class="methods">
          <div class="method-item" :class="{ active: paymentMethod === 'alipay' }" @click="paymentMethod = 'alipay'">
            <span class="method-icon">💳</span>
            <span>支付宝</span>
          </div>
          <div class="method-item" :class="{ active: paymentMethod === 'wechat' }" @click="paymentMethod = 'wechat'">
            <span class="method-icon">💬</span>
            <span>微信支付</span>
          </div>
        </div>
      </div>

      <div class="action-section">
        <el-button type="primary" @click="handlePayment" class="pay-btn">立即支付 ¥{{ order.totalAmount }}</el-button>
      </div>

      <div v-if="showResult" class="payment-result" :class="paymentSuccess ? 'success' : 'failed'">
        <div class="result-icon">{{ paymentSuccess ? '✅' : '❌' }}</div>
        <h3>{{ paymentSuccess ? '支付成功' : '支付失败' }}</h3>
        <p>{{ paymentSuccess ? '您的订单已支付成功' : '支付失败，请重试' }}</p>
        <div class="result-actions">
          <el-button v-if="paymentSuccess" type="primary" @click="goToOrderDetail">查看订单</el-button>
          <el-button v-else @click="handlePayment">重新支付</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Navbar from '../../components/Navbar.vue'
import { getOrderById } from '../../api/order'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const paymentMethod = ref('alipay')
const showResult = ref(false)
const paymentSuccess = ref(false)

onMounted(async () => {
  await loadOrder()
})

const loadOrder = async () => {
  try {
    const response = await getOrderById(route.params.orderId)
    if (response.code === 200) {
      order.value = response.data
    }
  } catch (error) {
    console.error(error)
  }
}

const handlePayment = async () => {
  try {
    showResult.value = true
    paymentSuccess.value = true
    setTimeout(() => {
      router.push('/')
    }, 2000)
  } catch (error) {
    showResult.value = true
    paymentSuccess.value = false
  }
}

const goToOrderDetail = () => {
  router.push('/')
}
</script>

<style scoped>
.payment-page {
  min-height: 100vh;
}

.payment-content {
  padding: 20px;
  max-width: 600px;
  margin: 0 auto;
}

.payment-content h2 {
  margin-bottom: 30px;
}

.order-summary,
.payment-info,
.payment-method {
  background: white;
  padding: 25px;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.order-summary h3,
.payment-info h3,
.payment-method h3 {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.label {
  color: #999;
}

.room-info {
  display: flex;
  background: #fafafa;
  padding: 15px;
  border-radius: 10px;
}

.room-image {
  width: 100px;
  height: 80px;
  object-fit: cover;
  border-radius: 10px;
}

.room-detail {
  flex: 1;
  padding-left: 15px;
}

.room-detail h4 {
  margin-bottom: 5px;
}

.room-detail p {
  color: #666;
  margin-bottom: 5px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
}

.total-row {
  display: flex;
  justify-content: space-between;
  padding-top: 15px;
  border-top: 1px dashed #ddd;
  margin-top: 10px;
}

.total-row .label {
  font-weight: bold;
  color: #333;
}

.total {
  font-size: 28px;
  font-weight: bold;
  color: #e74c3c;
}

.methods {
  display: flex;
  gap: 20px;
}

.method-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  border: 2px solid #ddd;
  border-radius: 15px;
  cursor: pointer;
  transition: all 0.3s;
}

.method-item:hover {
  border-color: #667eea;
}

.method-item.active {
  border-color: #667eea;
  background: #f0f4ff;
}

.method-icon {
  font-size: 36px;
  margin-bottom: 10px;
}

.action-section {
  margin-top: 30px;
}

.pay-btn {
  width: 100%;
  height: 50px;
  font-size: 18px;
}

.payment-result {
  text-align: center;
  padding: 50px 20px;
  background: white;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.payment-result.success {
  border: 2px solid #28a745;
}

.payment-result.failed {
  border: 2px solid #dc3545;
}

.result-icon {
  font-size: 60px;
  margin-bottom: 20px;
}

.payment-result h3 {
  margin-bottom: 10px;
}

.payment-result p {
  color: #666;
  margin-bottom: 30px;
}

.result-actions .el-button {
  padding: 12px 40px;
  font-size: 16px;
}
</style>
