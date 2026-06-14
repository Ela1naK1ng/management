<template>
  <div class="order-create-page">
    <Navbar />
    <div class="order-content">
      <div class="order-header">
        <h1>确认订单</h1>
      </div>
      
      <div class="order-form">
        <div class="form-section">
          <h3>房源信息</h3>
          <div class="hotel-info" v-if="bookingInfo">
            <img :src="(hotel?.images ? JSON.parse(hotel?.images)[0] : hotel?.coverImage) || 'https://via.placeholder.com/300x200?text=民宿'" class="hotel-img" />
            <div class="hotel-detail">
              <h4>{{ hotel?.name }}</h4>
              <p>{{ hotel?.address }}</p>
              <p>{{ room?.roomNo }} | {{ room?.type }} | 可住{{ room?.capacity }}人</p>
            </div>
          </div>
        </div>

        <div class="form-section">
          <h3>入住信息</h3>
          <div class="info-row">
            <span>入住日期：</span>
            <span>{{ formatDate(bookingInfo?.checkInDate) }}</span>
          </div>
          <div class="info-row">
            <span>退房日期：</span>
            <span>{{ formatDate(bookingInfo?.checkOutDate) }}</span>
          </div>
          <div class="info-row">
            <span>入住天数：</span>
            <span>{{ bookingInfo?.days }}天</span>
          </div>
        </div>

        <div class="form-section">
          <h3>入住人信息</h3>
          <el-form :model="guestForm">
            <el-form-item label="姓名">
              <el-input v-model="guestForm.name" placeholder="请输入姓名" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="guestForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="身份证号">
              <el-input v-model="guestForm.idCard" placeholder="请输入身份证号" />
            </el-form-item>
          </el-form>
        </div>

        <div class="form-section">
          <h3>费用明细</h3>
          <div class="fee-row">
            <span>房费 ({{ bookingInfo?.days }}天× ¥{{ room?.price }})</span>
            <span>¥{{ bookingInfo?.totalPrice }}</span>
          </div>
          <div class="fee-row">
            <span>押金</span>
            <span>¥{{ deposit }}</span>
          </div>
          <div class="fee-row total">
            <span>应付总额</span>
            <span>¥{{ totalAmount }}</span>
          </div>
        </div>

        <div class="submit-section">
          <el-button type="primary" class="submit-btn" @click="handleSubmit">提交订单</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import Navbar from '../../components/Navbar.vue'
import { getHotelById } from '../../api/hotel'
import { getRoomById } from '../../api/room'
import { createOrder } from '../../api/order'

const router = useRouter()
const route = useRoute()
const bookingInfo = ref(null)
const hotel = ref(null)
const room = ref(null)
const deposit = ref(200)

const guestForm = ref({
  name: '',
  phone: '',
  idCard: ''
})

const totalAmount = computed(() => {
  return (bookingInfo.value?.totalPrice || 0) + deposit.value
})

onMounted(async () => {
  console.log('=== OrderCreate 页面加载 ===')
  console.log('路由参数:', route.query)
  
  const info = localStorage.getItem('bookingInfo')
  
  if (info) {
    bookingInfo.value = JSON.parse(info)
    console.log('从localStorage获取预订信息:', bookingInfo.value)
  } else if (route.query.hotelId && route.query.roomId) {
    bookingInfo.value = {
      hotelId: parseInt(route.query.hotelId),
      roomId: parseInt(route.query.roomId),
      checkInDate: route.query.checkIn,
      checkOutDate: route.query.checkOut
    }
    console.log('从URL参数获取预订信息:', bookingInfo.value)
  }
  
  if (!bookingInfo.value) {
    router.push('/')
    return
  }
  
  await loadHotel()
  await loadRoom()
})

const loadHotel = async () => {
  try {
    const response = await getHotelById(bookingInfo.value.hotelId)
    if (response.code === 200) {
      hotel.value = response.data
      console.log('酒店信息:', hotel.value)
    }
  } catch (error) {
    console.error('加载酒店失败:', error)
  }
}

const loadRoom = async () => {
  try {
    const response = await getRoomById(bookingInfo.value.roomId)
    if (response.code === 200) {
      room.value = response.data
      console.log('房间信息:', room.value)
      calculatePrice()
    }
  } catch (error) {
    console.error('加载房间失败:', error)
  }
}

const calculatePrice = () => {
  if (bookingInfo.value && room.value) {
    const checkIn = new Date(bookingInfo.value.checkInDate)
    const checkOut = new Date(bookingInfo.value.checkOutDate)
    const days = Math.ceil((checkOut - checkIn) / (1000 * 60 * 60 * 24))
    bookingInfo.value.days = days
    bookingInfo.value.totalPrice = days * (room.value.price || 0)
    console.log('计算价格 - 天数:', days, '总价格:', bookingInfo.value.totalPrice)
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`
}

const handleSubmit = async () => {
  if (!guestForm.value.name || !guestForm.value.phone) {
    alert('请填写入住人信息')
    return
  }
  try {
    const data = {
      hotelId: bookingInfo.value.hotelId,
      roomId: bookingInfo.value.roomId,
      checkInDate: bookingInfo.value.checkInDate,
      checkOutDate: bookingInfo.value.checkOutDate,
      totalPrice: bookingInfo.value.totalPrice,
      deposit: deposit.value,
      guestName: guestForm.value.name,
      guestPhone: guestForm.value.phone,
      guestIdCard: guestForm.value.idCard
    }
    console.log('=== 创建订单请求数据 ===')
    console.log('请求URL:', 'http://localhost:8081/api/orders')
    console.log('请求体:', JSON.stringify(data, null, 2))
    
    const response = await createOrder(data)
    
    console.log('=== 创建订单响应数据 ===')
    console.log('响应:', JSON.stringify(response, null, 2))
    
    if (response.code === 200) {
      localStorage.removeItem('bookingInfo')
      router.push(`/payment/${response.data.id}`)
    } else {
      alert('创建订单失败: ' + (response.message || '未知错误'))
    }
  } catch (error) {
    console.error('=== 创建订单异常 ===')
    console.error('错误对象:', error)
    console.error('错误响应:', error.response ? JSON.stringify(error.response.data, null, 2) : '无响应数据')
    console.error('错误状态:', error.response?.status)
    alert('创建订单失败: ' + (error.response?.data?.message || error.message || '服务器内部错误'))
  }
}
</script>

<style scoped>
.order-create-page {
  min-height: 100vh;
}

.order-content {
  max-width: 600px;
  margin: 0 auto;
  padding: 30px;
}

.order-header h1 {
  text-align: center;
  margin-bottom: 30px;
}

.form-section {
  background: white;
  padding: 20px;
  border-radius: 15px;
  margin-bottom: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.form-section h3 {
  margin-bottom: 20px;
  color: #333;
}

.hotel-info {
  display: flex;
  gap: 20px;
}

.hotel-img {
  width: 120px;
  height: 90px;
  object-fit: cover;
  border-radius: 10px;
}

.hotel-detail h4 {
  margin-bottom: 5px;
}

.hotel-detail p {
  color: #666;
  margin-bottom: 5px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-row:last-child {
  border-bottom: none;
}

.fee-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.fee-row:last-child {
  border-bottom: none;
}

.fee-row.total {
  font-weight: bold;
  font-size: 18px;
}

.fee-row.total span:last-child {
  color: #e74c3c;
}

.submit-section {
  text-align: center;
}

.submit-btn {
  width: 100%;
  height: 50px;
  font-size: 18px;
}
</style>
