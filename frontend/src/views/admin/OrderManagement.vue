<template>
  <div class="admin-order-management">
    <div class="layout">
      <AdminSidebar :activeMenu="'orders'" @menu-change="handleMenuChange" />
      <div class="main-content">
        <div class="header">
          <h1>全平台订单管理</h1>
          <el-input v-model="searchKeyword" placeholder="搜索订单编号" class="search-input" />
        </div>

        <div class="filter-bar">
          <el-select v-model="statusFilter" placeholder="状态筛选">
            <el-option label="全部" value="" />
            <el-option label="待付款" value="pending" />
            <el-option label="已预订" value="confirmed" />
            <el-option label="已入住" value="checkin" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
        </div>

        <div class="order-table">
          <el-table :data="filteredOrders" border>
            <el-table-column prop="orderNo" label="订单编号" />
            <el-table-column prop="hotelName" label="民宿名称" />
            <el-table-column prop="roomName" label="房间" />
            <el-table-column prop="guestName" label="入住人" />
            <el-table-column prop="guestPhone" label="联系电话" />
            <el-table-column prop="checkInDate" label="入住日期">
              <template #default="scope">{{ formatDate(scope.row.checkInDate) }}</template>
            </el-table-column>
            <el-table-column prop="checkOutDate" label="退房日期">
              <template #default="scope">{{ formatDate(scope.row.checkOutDate) }}</template>
            </el-table-column>
            <el-table-column prop="totalPrice" label="金额">
              <template #default="scope">¥{{ scope.row.totalPrice }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <span :class="['status-tag', scope.row.status]">{{ getStatusText(scope.row.status) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间">
              <template #default="scope">{{ formatDateTime(scope.row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作">
              <template #default="scope">
                <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
                <el-button v-if="scope.row.status === 'completed'" size="small" type="danger" @click="handleAbnormal(scope.row)">异常处理</el-button>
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
import AdminSidebar from '../../components/AdminSidebar.vue'
import { getAllOrders } from '../../api/order'

const searchKeyword = ref('')
const statusFilter = ref('')
const dateRange = ref('')
const orders = ref([])

const statusMap = {
  pending: '待付款',
  confirmed: '已预订',
  checkin: '已入住',
  completed: '已完成',
  cancelled: '已取消'
}

const filteredOrders = computed(() => {
  let result = orders.value
  if (searchKeyword.value) {
    result = result.filter(o => o.orderNo.includes(searchKeyword.value))
  }
  if (statusFilter.value) {
    result = result.filter(o => o.status === statusFilter.value)
  }
  return result
})

onMounted(async () => {
  await loadOrders()
})

const loadOrders = async () => {
  try {
    const response = await getAllOrders()
    if (response.code === 200) {
      orders.value = response.data.records
    }
  } catch (error) {
    console.error(error)
  }
}

const handleMenuChange = (menu) => {}

const getStatusText = (status) => {
  return statusMap[status] || status
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}-${date.getDate()}`
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const viewDetail = (order) => {
  console.log(order)
}

const handleAbnormal = (order) => {
  console.log('异常处理:', order)
}
</script>

<style scoped>
.admin-order-management {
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
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-input {
  width: 300px;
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