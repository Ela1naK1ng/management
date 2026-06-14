<template>
  <div class="hotel-detail-page">
    <Navbar />
    <div class="detail-content" v-if="hotel">
      <div class="image-gallery">
        <img :src="hotel.coverImage" class="main-image" />
        <div class="thumbnails">
          <img v-for="(img, index) in hotel.images" :key="index" :src="img" class="thumbnail" @click="setMainImage(img)" />
        </div>
      </div>

      <div class="hotel-info">
        <h1>{{ hotel.name }}</h1>
        <p class="address">📍 {{ hotel.address }}</p>
        <div class="rating">
          <span class="star">⭐</span>
          <span>{{ hotel.rating }}</span>
          <span class="review-count">({{ hotel.reviewCount }}条评价)</span>
        </div>
        <p class="description">{{ hotel.description }}</p>
        
        <div class="facilities">
          <span v-for="facility in hotel.facilities" :key="facility" class="facility-tag">{{ facility }}</span>
        </div>
      </div>

      <div class="booking-section">
        <div class="price-info">
          <span class="price">¥{{ selectedRoom?.price || hotel.minPrice }}</span>
          <span class="unit">/晚</span>
        </div>
        
        <div class="date-picker">
          <el-date-picker v-model="checkInDate" type="date" placeholder="入住日期" />
          <span class="date-separator">→</span>
          <el-date-picker v-model="checkOutDate" type="date" placeholder="退房日期" />
        </div>

        <div class="room-select">
          <span class="label">选择房间</span>
          <el-select v-model="selectedRoomId" @change="onRoomChange">
            <el-option v-for="room in hotel.rooms" :key="room.id" :label="room.name" :value="room.id" />
          </el-select>
        </div>

        <div class="total-info">
          <span>共 {{ nights }} 晚</span>
          <span class="total-price">总价: ¥{{ totalPrice }}</span>
        </div>

        <el-button type="primary" @click="handleBooking" class="booking-btn">立即预订</el-button>
      </div>

      <div class="rooms-section">
        <h2>房间列表</h2>
        <div class="rooms-grid">
          <div v-for="room in hotel.rooms" :key="room.id" class="room-card" :class="{ active: selectedRoomId === room.id }" @click="selectRoom(room)">
            <img :src="room.image" class="room-image" />
            <div class="room-info">
              <h3>{{ room.name }}</h3>
              <p class="room-desc">{{ room.description }}</p>
              <div class="room-specs">
                <span>🏠 {{ room.type }}</span>
                <span>👥 {{ room.maxGuests }}人</span>
                <span>🛏️ {{ room.bedType }}</span>
              </div>
              <div class="room-price">
                <span class="price">¥{{ room.price }}</span>
                <span class="unit">/晚</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="reviews-section">
        <h2>用户评价</h2>
        <div class="review-stats">
          <div class="stat-item">
            <span class="stat-value">{{ reviewStats.averageRating }}</span>
            <span class="stat-label">综合评分</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ reviewStats.cleanliness }}</span>
            <span class="stat-label">清洁度</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ reviewStats.service }}</span>
            <span class="stat-label">服务态度</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ reviewStats.location }}</span>
            <span class="stat-label">位置交通</span>
          </div>
        </div>
        
        <div class="review-list">
          <div v-for="review in reviews" :key="review.id" class="review-item">
            <div class="review-header">
              <span class="reviewer-name">{{ review.userName }}</span>
              <span class="review-date">{{ review.createdAt }}</span>
            </div>
            <div class="review-rating">
              <span v-for="i in 5" :key="i" class="star">{{ i <= review.rating ? '⭐' : '☆' }}</span>
            </div>
            <p class="review-content">{{ review.content }}</p>
            <div v-if="review.images && review.images.length > 0" class="review-images">
              <img v-for="(img, index) in review.images" :key="index" :src="img" class="review-image" />
            </div>
            <div v-if="review.reply" class="review-reply">
              <span class="reply-label">房东回复:</span>
              <span>{{ review.reply }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Navbar from '../../components/Navbar.vue'
import { getHotelById } from '../../api/hotel'
import { getReviewsByHotel, getReviewStatistics } from '../../api/review'

const route = useRoute()
const router = useRouter()
const hotel = ref(null)
const reviews = ref([])
const reviewStats = ref({
  averageRating: 0,
  cleanliness: 0,
  service: 0,
  location: 0
})

const checkInDate = ref('')
const checkOutDate = ref('')
const selectedRoomId = ref('')
const selectedRoom = ref(null)

const nights = computed(() => {
  if (!checkInDate.value || !checkOutDate.value) return 1
  const start = new Date(checkInDate.value)
  const end = new Date(checkOutDate.value)
  return Math.ceil((end - start) / (1000 * 60 * 60 * 24))
})

const totalPrice = computed(() => {
  const price = selectedRoom.value?.price || hotel.value?.minPrice || 0
  return price * nights.value
})

onMounted(async () => {
  await loadHotel()
  await loadReviews()
})

const loadHotel = async () => {
  try {
    console.log('=== 加载民宿详情 ===')
    console.log('hotelId:', route.params.id)
    
    const response = await getHotelById(route.params.id)
    
    console.log('响应数据:', response)
    
    if (response.code === 200) {
      hotel.value = response.data
      
      console.log('原始 hotel.images:', hotel.value.images)
      
      // 解析 images JSON 字符串
      if (hotel.value.images && typeof hotel.value.images === 'string') {
        try {
          hotel.value.images = JSON.parse(hotel.value.images)
          console.log('解析后的 images:', hotel.value.images)
        } catch (e) {
          console.error('解析 images 失败:', e)
          hotel.value.images = []
        }
      } else if (!hotel.value.images) {
        hotel.value.images = []
      }
      
      // 设置封面图片
      hotel.value.coverImage = hotel.value.images.length > 0 ? hotel.value.images[0] : ''
      console.log('coverImage:', hotel.value.coverImage)
      
      // 处理房间图片
      if (hotel.value.rooms) {
        hotel.value.rooms.forEach(room => {
          if (room.images && typeof room.images === 'string') {
            try {
              const roomImages = JSON.parse(room.images)
              room.image = roomImages.length > 0 ? roomImages[0] : ''
            } catch (e) {
              room.image = ''
            }
          } else {
            room.image = ''
          }
          // 设置房间名称
          if (!room.name) {
            room.name = room.type || '房间'
          }
        })
        
        selectedRoomId.value = hotel.value.rooms[0]?.id || ''
        selectedRoom.value = hotel.value.rooms[0] || null
      }
    }
  } catch (error) {
    console.error('=== 加载民宿详情异常 ===')
    console.error('error:', error)
    console.error('error.response:', error.response ? error.response.data : '无响应数据')
  }
}

const loadReviews = async () => {
  try {
    const [reviewsRes, statsRes] = await Promise.all([
      getReviewsByHotel(route.params.id),
      getReviewStatistics(route.params.id)
    ])
    if (reviewsRes.code === 200) {
      reviews.value = reviewsRes.data
    }
    if (statsRes.code === 200) {
      reviewStats.value = statsRes.data
    }
  } catch (error) {
    console.error(error)
  }
}

const setMainImage = (img) => {
  if (hotel.value) {
    hotel.value.coverImage = img
  }
}

const selectRoom = (room) => {
  selectedRoomId.value = room.id
  selectedRoom.value = room
}

const onRoomChange = () => {
  selectedRoom.value = hotel.value?.rooms?.find(r => r.id === selectedRoomId.value)
}

const handleBooking = () => {
  if (!checkInDate.value || !checkOutDate.value) {
    alert('请选择入住和退房日期')
    return
  }
  router.push({
    path: '/order/create',
    query: {
      hotelId: route.params.id,
      roomId: selectedRoomId.value,
      checkIn: checkInDate.value,
      checkOut: checkOutDate.value
    }
  })
}
</script>

<style scoped>
.hotel-detail-page {
  min-height: 100vh;
}

.detail-content {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.image-gallery {
  display: flex;
  gap: 10px;
  margin-bottom: 30px;
}

.main-image {
  width: 70%;
  height: 400px;
  object-fit: cover;
  border-radius: 15px;
}

.thumbnails {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 30%;
}

.thumbnail {
  width: 100%;
  height: 120px;
  object-fit: cover;
  border-radius: 10px;
  cursor: pointer;
}

.hotel-info {
  margin-bottom: 30px;
}

.hotel-info h1 {
  font-size: 28px;
  margin-bottom: 10px;
}

.address {
  color: #666;
  margin-bottom: 10px;
}

.rating {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 15px;
}

.star {
  font-size: 20px;
}

.review-count {
  color: #999;
  font-size: 14px;
}

.description {
  line-height: 1.6;
  margin-bottom: 20px;
}

.facilities {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.facility-tag {
  background: #f0f0f0;
  padding: 5px 15px;
  border-radius: 20px;
  font-size: 14px;
}

.booking-section {
  background: white;
  padding: 25px;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.price-info {
  display: flex;
  align-items: baseline;
  margin-bottom: 20px;
}

.price-info .price {
  font-size: 32px;
  font-weight: bold;
  color: #e74c3c;
}

.date-picker {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
}

.date-separator {
  font-size: 20px;
  color: #999;
}

.room-select {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
}

.label {
  color: #666;
}

.total-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.total-price {
  font-size: 18px;
  font-weight: bold;
  color: #e74c3c;
}

.booking-btn {
  width: 100%;
  height: 50px;
  font-size: 18px;
}

.rooms-section {
  margin-bottom: 30px;
}

.rooms-section h2 {
  margin-bottom: 20px;
}

.rooms-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.room-card {
  background: white;
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s;
}

.room-card:hover,
.room-card.active {
  border: 2px solid #667eea;
}

.room-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.room-info {
  padding: 20px;
}

.room-info h3 {
  margin-bottom: 10px;
}

.room-desc {
  color: #999;
  font-size: 14px;
  margin-bottom: 15px;
}

.room-specs {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
}

.room-price {
  display: flex;
  align-items: baseline;
}

.room-price .price {
  font-size: 24px;
  font-weight: bold;
  color: #e74c3c;
}

.reviews-section {
  margin-bottom: 30px;
}

.reviews-section h2 {
  margin-bottom: 20px;
}

.review-stats {
  display: flex;
  justify-content: space-around;
  background: white;
  padding: 30px;
  border-radius: 15px;
  margin-bottom: 20px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 28px;
  font-weight: bold;
  color: #667eea;
}

.stat-label {
  color: #999;
  font-size: 14px;
}

.review-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.review-item {
  background: white;
  padding: 20px;
  border-radius: 15px;
}

.review-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.reviewer-name {
  font-weight: bold;
}

.review-date {
  color: #999;
  font-size: 14px;
}

.review-rating {
  margin-bottom: 10px;
}

.review-content {
  line-height: 1.6;
  margin-bottom: 15px;
}

.review-images {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.review-image {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 10px;
}

.review-reply {
  background: #f8f9fa;
  padding: 10px;
  border-radius: 10px;
}

.reply-label {
  font-weight: bold;
  margin-right: 5px;
}
</style>
