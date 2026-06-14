<template>
  <div class="order-list-page">
    <Navbar />
    <div class="list-content">
      <div class="tabs">
        <span 
          v-for="tab in tabs" 
          :key="tab.value" 
          class="tab" 
          :class="{ active: activeTab === tab.value }"
          @click="activeTab = tab.value"
        >
          {{ tab.label }}
        </span>
      </div>

      <div class="order-list">
        <div v-for="order in orders" :key="order.id" class="order-card">
          <div class="order-header">
            <span class="order-no">订单编号：{{ order.orderNo }}</span>
            <span class="order-status" :class="getStatusClass(order.status)">{{ getStatusText(order.status) }}</span>
          </div>
          
          <div class="order-body" @click="goToDetail(order.id)">
            <img :src="order.roomImage" class="room-image" />
            <div class="order-info">
              <h3>{{ order.hotelName }}</h3>
              <p>{{ order.roomName }}</p>
              <div class="order-dates">
                <span>📅 {{ order.checkInDate }} - {{ order.checkOutDate }}</span>
                <span class="nights">共{{ order.nights }}晚</span>
              </div>
            </div>
            <div class="order-price">
              <span class="price">¥{{ order.totalAmount }}</span>
            </div>
          </div>

          <div class="order-footer">
            <span class="order-time">{{ order.createdAt }}</span>
            <div class="order-actions">
              <el-button v-if="order.status === '待付款'" type="primary" @click="goToPayment(order.id)">去支付</el-button>
              <el-button v-if="order.status === '待付款'" @click="handleCancel(order.id)">取消订单</el-button>
              <el-button v-if="order.status === '已完成' && !order.reviewed" @click="goToReview(order.id)">去评价</el-button>
              <el-button v-else @click="goToDetail(order.id)">查看详情</el-button>
            </div>
          </div>
        </div>
      </div>

      <el-pagination
        v-if="total > 0"
        :current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        @current-change="handlePageChange"
        layout="prev, pager, next, jumper"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Navbar from '../../components/Navbar.vue'
import { getOrdersByUser, cancelOrder } from '../../api/order'

const router = useRouter()
const tabs = [
  { label: '全部', value: '' },
  { label: '待付款', value: '待付款' },
  { label: '已预订', value: '已预订' },
  { label: '已入住', value: '已入住' },
  { label: '已完成', value: '已完成' },
  { label: '已取消', value: '已取消' }
]

const activeTab = ref('')
const orders = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

onMounted(async () => {
  await loadOrders()
})

const loadOrders = async () => {
  try {
    const response = await getOrdersByUser({
      status: activeTab.value,
      page: currentPage.value,
      size: pageSize.value
    })
    if (response.code === 200) {
      orders.value = response.data.records
      total.value = response.data.total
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

const handlePageChange = (page) => {
  currentPage.value = page
  loadOrders()
}

const goToDetail = (orderId) => {
  router.push(`/orders/${orderId}`)
}

const goToPayment = (orderId) => {
  router.push(`/payment/${orderId}`)
}

const goToReview = (orderId) => {
  router.push(`/review/${orderId}`)
}

const handleCancel = async (orderId) => {
  if (confirm('确定要取消订单吗？')) {
    try {
      const response = await cancelOrder(orderId)
      if (response.code === 200) {
        alert('订单已取消')
        loadOrders()
      } else {
        alert(response.message)
      }
    } catch (error) {
      alert('取消失败')
    }
  }
}
</script>

<style scoped>
.order-list-page {
  min-height: 100vh;
}

.list-content {
  padding: 20px;
  max-width: 1000px;
  margin: 0 auto;
}

.tabs {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
}

.tab {
  padding: 10px 25px;
  background: white;
  border-radius: 25px;
  cursor: pointer;
  transition: all 0.3s;
}

.tab:hover {
  background: #f0f0f0;
}

.tab.active {
  background: #667eea;
  color: white;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card {
  background: white;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
}

.order-no {
  font-size: 14px;
  color: #666;
}

.order-status {
  padding: 5px 15px;
  border-radius: 15px;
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

.order-body {
  display: flex;
  padding: 20px;
  cursor: pointer;
}

.room-image {
  width: 150px;
  height: 120px;
  object-fit: cover;
  border-radius: 10px;
}

.order-info {
  flex: 1;
  padding: 0 20px;
}

.order-info h3 {
  margin-bottom: 10px;
}

.order-info p {
  color: #666;
  margin-bottom: 10px;
}

.order-dates {
  display: flex;
  flex-direction: column;
}

.nights {
  color: #999;
  font-size: 14px;
}

.order-price {
  display: flex;
  align-items: flex-end;
  justify-content: flex-end;
}

.price {
  font-size: 24px;
  font-weight: bold;
  color: #e74c3c;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #fafafa;
}

.order-time {
  color: #999;
  font-size: 14px;
}

.order-actions {
  display: flex;
  gap: 10px;
}

.order-actions .el-button {
  padding: 8px 20px;
}
</style>
