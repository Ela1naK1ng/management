<template>
  <div class="home-page">
    <Navbar />
    <div class="home-content">
      <div class="hero-section">
        <div class="hero-content">
          <h1>发现您的理想民宿</h1>
          <p>探索各地特色民宿，开启美好旅程</p>
        </div>
      </div>

      <div class="hotel-section">
        <div class="section-header">
          <h2>全部民宿</h2>
          <span class="hotel-count">共 {{ (hotels || []).length }} 家</span>
        </div>
        
        <div v-if="loading" class="loading-more">
          <span>加载中...</span>
        </div>
        
        <div v-else>
          <div class="hotel-grid">
            <div v-for="hotel in (hotels || [])" :key="hotel.id" class="hotel-card" @click="goToDetail(hotel.id)">
              <img :src="(hotel.images ? JSON.parse(hotel.images)[0] : hotel.coverImage) || 'https://via.placeholder.com/300x200'" class="hotel-cover" />
              <div class="hotel-info">
                <h3>{{ hotel.name }}</h3>
                <p class="hotel-address">{{ hotel.address }}</p>
                <div class="hotel-price">
                  <span class="price">¥{{ hotel.minPrice || hotel.price || 0 }}</span>
                  <span class="unit">/晚起</span>
                </div>
              </div>
            </div>
          </div>
          
          <div v-if="hasMore && (hotels || []).length > 0" class="load-more">
            <el-button type="primary" plain @click="loadHotels(true)">加载更多</el-button>
          </div>
          
          <div v-else-if="!hasMore && (hotels || []).length > 0" class="no-more">
            已加载全部民宿
          </div>
          
          <div v-else-if="(hotels || []).length === 0" class="no-data">
            暂无民宿
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Navbar from '../../components/Navbar.vue'
import { searchHotels } from '../../api/hotel'

const router = useRouter()
const hotels = ref([])

const page = ref(1)
const pageSize = ref(12)
const loading = ref(false)
const hasMore = ref(true)

onMounted(async () => {
  await loadHotels()
})

const loadHotels = async (isLoadMore = false) => {
  if (loading.value) return
  
  loading.value = true
  
  try {
    const params = {
      pageNum: isLoadMore ? page.value + 1 : 1,
      pageSize: pageSize.value
    }
    
    console.log('=== 加载民宿请求参数 ===')
    console.log('params:', params)
    
    const response = await searchHotels(params)
    
    console.log('=== 加载民宿响应数据 ===')
    console.log('response:', response)
    
    if (response.code === 200) {
      const data = response.data
      console.log('data:', data)
      
      const hotelList = (data.records || data.list || data || []).filter(item => item)
      
      console.log('=== 民宿列表数据 ===')
      console.log('hotelList:', hotelList)
      
      if (hotelList.length > 0) {
        console.log('=== 第一个民宿数据详情 ===')
        console.log('hotel.id:', hotelList[0].id)
        console.log('hotel.name:', hotelList[0].name)
        console.log('hotel.images:', hotelList[0].images)
        console.log('hotel.coverImage:', hotelList[0].coverImage)
        
        // 尝试解析图片URL
        if (hotelList[0].images) {
          try {
            const imagesArray = JSON.parse(hotelList[0].images)
            console.log('解析后的图片数组:', imagesArray)
            console.log('第一张图片URL:', imagesArray[0])
          } catch (e) {
            console.error('解析images失败:', e)
          }
        }
      }
      
      if (isLoadMore) {
        hotels.value = [...hotels.value, ...hotelList]
        if (hotelList.length < pageSize.value) {
          hasMore.value = false
        }
        page.value++
      } else {
        hotels.value = hotelList
        hasMore.value = hotelList.length >= pageSize.value
        page.value = 1
      }
    } else {
      console.error('请求失败:', response.message)
    }
  } catch (error) {
    console.error('=== 加载民宿异常 ===')
    console.error('error:', error)
    console.error('error.response:', error.response ? error.response.data : '无响应数据')
    console.error('error.message:', error.message)
  } finally {
    loading.value = false
  }
}

const goToDetail = (hotelId) => {
  router.push(`/hotels/${hotelId}`)
}
</script>

<style scoped>
.home-page {
  min-height: 100vh;
}

.home-content {
  padding: 20px;
}

.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  padding: 60px;
  margin-bottom: 30px;
}

.hero-content {
  text-align: center;
  color: white;
}

.hero-content h1 {
  font-size: 36px;
  margin-bottom: 10px;
}

.hero-content p {
  margin-bottom: 30px;
  opacity: 0.9;
}

.hotel-section {
  margin-top: 30px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  margin: 0;
}

.hotel-count {
  color: #999;
  font-size: 14px;
}

.loading-more,
.load-more,
.no-more,
.no-data {
  text-align: center;
  padding: 20px;
}

.load-more .el-button {
  width: 200px;
}

.hotel-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.hotel-card {
  background: white;
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: transform 0.3s;
}

.hotel-card:hover {
  transform: translateY(-5px);
}

.hotel-cover {
  width: 100%;
  height: 180px;
  object-fit: cover;
}

.hotel-info {
  padding: 15px;
}

.hotel-info h3 {
  margin-bottom: 8px;
}

.hotel-address {
  color: #999;
  font-size: 14px;
  margin-bottom: 10px;
}

.hotel-price {
  display: flex;
  align-items: baseline;
}

.price {
  font-size: 20px;
  font-weight: bold;
  color: #e74c3c;
}

.unit {
  color: #999;
  margin-left: 5px;
}
</style>
