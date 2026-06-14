<template>
  <div class="order-detail-page">
    <Navbar />
    <div class="detail-content" v-if="order">
      <div class="order-header">
        <h2>订单详情</h2>
        <span class="order-status" :class="getStatusClass(order.status)">{{ getStatusText(order.status) }}</span>
      </div>

      <div class="order-info">
        <div class="info-section">
          <h3>订单信息</h3>
          <div class="info-row">
            <span class="label">订单编号</span>
            <span>{{ order.orderNo }}</span>
          </div>
          <div class="info-row">
            <span class="label">下单时间</span>
            <span>{{ order.createdAt }}</span>
          </div>
          <div class="info-row">
            <span class="label">入住人</span>
            <span>{{ order.guestName }}</span>
          </div>
          <div class="info-row">
            <span class="label">联系电话</span>
            <span>{{ order.guestPhone }}</span>
          </div>
        </div>

        <div class="info-section">
          <h3>房型信息</h3>
          <div class="room-card" @click="goToHotel(order.hotelId)">
            <img :src="order.roomImage" class="room-image" />
            <div class="room-info">
              <h4>{{ order.hotelName }}</h4>
              <p>{{ order.roomName }}</p>
              <div class="room-dates">
                <span>📅 {{ order.checkInDate }} - {{ order.checkOutDate }}</span>
                <span class="nights">共 {{ order.nights }} 晚</span>
              </div>
            </div>
          </div>
        </div>

        <div class="info-section">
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

        <div class="info-section">
          <h3>支付信息</h3>
          <div class="info-row">
            <span class="label">支付状态</span>
            <span :class="order.paymentStatus === '已支付' ? 'paid' : 'unpaid'">{{ order.paymentStatus }}</span>
          </div>
          <div v-if="order.paymentTime" class="info-row">
            <span class="label">支付时间</span>
            <span>{{ order.paymentTime }}</span>
          </div>
        </div>
      </div>

      <div class="action-section">
        <div v-if="order.status === '待付款'" class="actions">
          <el-button type="primary" @click="goToPayment">去支付</el-button>
          <el-button @click="handleCancel">取消订单</el-button>
        </div>
        <div v-else-if="order.status === '已完成' && !reviewed" class="actions">
          <el-button type="primary" @click="goToReview">去评价</el-button>
        </div>
        <div v-else class="actions">
          <el-button @click="goBack">返回列表</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Navbar from '../../components/Navbar.vue'
import { getOrderById, cancelOrder } from '../../api/order'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const reviewed = ref(false)

onMounted(async () => {
  await loadOrder()
})

const loadOrder = async () => {
  try {
    const response = await getOrderById(route.params.id)
    if (response.code === 200) {
      order.value = response.data
      reviewed.value = response.data.reviewed || false
    }
  } catch (error) {
    console.error(error)
  }
}

const getStatusText = (status) => {
  const statusMap = {
    '待付款': '待付款',
    '已预订': '已预订',
    '已入住': '已入住',
    '已完成': '已完成',
    '已取消': '已取消'
  }
  return statusMap[status] || status
}

const getStatusClass = (status) => {
  const classMap = {
    '待付款': 'status-pending',
    '已预订': 'status-booked',
    '已入住': 'status-checkin',
    '已完成': 'status-completed',
    '已取消': 'status-canceled'
  }
  return classMap[status] || ''
}

const goToHotel = (hotelId) => {
  router.push(`/hotels/${hotelId}`)
}

const goToPayment = () => {
  router.push(`/payment/${order.value.id}`)
}

const handleCancel = async () => {
  if (confirm('确定要取消订单吗？')) {
    try {
      const response = await cancelOrder(order.value.id)
      if (response.code === 200) {
        alert('订单已取消')
        router.push('/orders')
      } else {
        alert(response.message)
      }
    } catch (error) {
      alert('取消失败')
    }
  }
}

const goToReview = () => {
  router.push(`/review/${order.value.id}`)
}

const goBack = () => {
  router.push('/orders')
}
</script>

<style scoped>
.order-detail-page {
  min-height: 100vh;
}

.detail-content {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.order-status {
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 14px;
}

.status-pending {
  background: #fff3cd;
  color: #856404;
}

.status-booked {
  background: #cce5ff;
  color: #004085;
}

.status-checkin {
  background: #d4edda;
  color: #155724;
}

.status-completed {
  background: #d1ecf1;
  color: #0c5460;
}

.status-canceled {
  background: #f8d7da;
  color: #721c24;
}

.order-info {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-section {
  background: white;
  padding: 25px;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.info-section h3 {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
}

.label {
  color: #999;
}

.room-card {
  display: flex;
  background: #fafafa;
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
}

.room-image {
  width: 150px;
  height: 120px;
  object-fit: cover;
}

.room-info {
  flex: 1;
  padding: 15px;
}

.room-info h4 {
  margin-bottom: 10px;
}

.room-info p {
  color: #666;
  margin-bottom: 10px;
}

.room-dates {
  display: flex;
  flex-direction: column;
}

.nights {
  color: #999;
  font-size: 14px;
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
  font-size: 24px;
  font-weight: bold;
  color: #e74c3c;
}

.paid {
  color: #28a745;
  font-weight: bold;
}

.unpaid {
  color: #dc3545;
  font-weight: bold;
}

.action-section {
  margin-top: 30px;
}

.actions {
  display: flex;
  gap: 20px;
}

.actions .el-button {
  padding: 12px 30px;
  font-size: 16px;
}
</style>
