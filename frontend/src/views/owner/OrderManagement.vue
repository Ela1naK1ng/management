<template>
  <div class="owner-order-management">
    <div class="layout">
      <Sidebar :activeMenu="'orders'" @menu-change="handleMenuChange" />
      <div class="main-content">
        <div class="header">
          <h1>订单管理</h1>
        </div>

        <div class="filter-bar">
          <el-select v-model="statusFilter" placeholder="状态筛选">
            <el-option label="全部" value="" />
            <el-option label="待确认" value="pending" />
            <el-option label="已确认" value="confirmed" />
            <el-option label="已入住" value="checkin" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
          <el-select v-model="hotelFilter" placeholder="选择民宿">
            <el-option label="全部" value="" />
            <el-option v-for="hotel in hotels" :key="hotel.id" :label="hotel.name" :value="hotel.id" />
          </el-select>
        </div>

        <div class="order-table">
          <el-table :data="filteredOrders" border>
            <el-table-column prop="orderNo" label="订单编号" />
            <el-table-column prop="hotelName" label="民宿名称" />
            <el-table-column prop="roomName" label="房间" />
            <el-table-column prop="checkInDate" label="入住日期">
              <template #default="scope">{{ formatDate(scope.row.checkInDate) }}</template>
            </el-table-column>
            <el-table-column prop="checkOutDate" label="退房日期">
              <template #default="scope">{{ formatDate(scope.row.checkOutDate) }}</template>
            </el-table-column>
            <el-table-column prop="guestName" label="入住人姓名" />
            <el-table-column prop="totalPrice" label="金额">
              <template #default="scope">¥{{ scope.row.totalPrice }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <span :class="['status-tag', scope.row.status]">{{ getStatusText(scope.row.status) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作">
              <template #default="scope">
                <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
                <el-button v-if="scope.row.status === 'pending'" size="small" type="primary" @click="handleConfirmOrder(scope.row.id)">确认预订</el-button>
                <el-button v-if="scope.row.status === 'confirmed'" size="small" type="primary" @click="handleCheckIn(scope.row.id)">办理入住</el-button>
                <el-button v-if="scope.row.status === 'checkin'" size="small" type="primary" @click="handleCheckOut(scope.row.id)">办理退房</el-button>
                <el-button v-if="scope.row.status === 'completed'" size="small" @click="handleRefund(scope.row.id)">发起退款</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import Sidebar from '../../components/Sidebar.vue'
import { getOrdersByHotel, confirmOrder as confirmOrderApi, checkIn, checkOut } from '../../api/order'
import { refund } from '../../api/payment'
import { getOwnerHotels } from '../../api/hotel'

const statusFilter = ref('')
const hotelFilter = ref('')
const orders = ref([])
const hotels = ref([])

const statusMap = {
  pending: '待确认',
  confirmed: '已确认',
  checkin: '已入住',
  completed: '已完成',
  cancelled: '已取消'
}

const filteredOrders = computed(() => {
  let result = orders.value
  if (statusFilter.value) {
    result = result.filter(o => o.status === statusFilter.value)
  }
  if (hotelFilter.value) {
    result = result.filter(o => o.hotelId === parseInt(hotelFilter.value))
  }
  return result
})

onMounted(async () => {
  await loadHotels()
  await loadOrders()
})

const loadHotels = async () => {
  try {
    const response = await getOwnerHotels()
    if (response.code === 200) {
      hotels.value = response.data.records
    }
  } catch (error) {
    console.error(error)
  }
}

const loadOrders = async () => {
  try {
    const allOrders = []
    for (const hotel of hotels.value) {
      const response = await getOrdersByHotel(hotel.id)
      if (response.code === 200) {
        allOrders.push(...response.data)
      }
    }
    orders.value = allOrders
  } catch (error) {
    console.error(error)
  }
}

const getStatusText = (status) => {
  return statusMap[status] || status
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}-${date.getDate()}`
}

const handleMenuChange = (menu) => {}

const viewDetail = (order) => {
  console.log(order)
}

const handleConfirmOrder = async (orderId) => {
  try {
    await confirmOrderApi(orderId)
    loadOrders()
    alert('确认成功')
  } catch (error) {
    alert('操作失败')
  }
}

const handleCheckIn = async (orderId) => {
  try {
    await checkIn(orderId)
    loadOrders()
    alert('入住成功')
  } catch (error) {
    alert('操作失败')
  }
}

const handleCheckOut = async (orderId) => {
  try {
    await checkOut(orderId)
    loadOrders()
    alert('退房成功')
  } catch (error) {
    alert('操作失败')
  }
}

const handleRefund = async (orderId) => {
  if (!confirm('确定要发起退款吗？')) return
  try {
    await refund(orderId)
    loadOrders()
    alert('退款申请已提交')
  } catch (error) {
    alert('操作失败')
  }
}
</script>

<style scoped>
.owner-order-management {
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

.filter-bar {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.order-table {
  background: white;
  border-radius: 15px;
  padding: 20px;
}

.status-tag {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
}

.status-tag.pending {
  background: #fff3cd;
  color: #856404;
}

.status-tag.confirmed {
  background: #cce5ff;
  color: #004085;
}

.status-tag.checkin {
  background: #d4edda;
  color: #155724;
}

.status-tag.completed {
  background: #f8d7da;
  color: #721c24;
}

.status-tag.cancelled {
  background: #e2e3e5;
  color: #6c757d;
}
</style>