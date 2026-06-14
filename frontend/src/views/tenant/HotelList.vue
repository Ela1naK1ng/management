<template>
  <div class="hotel-list-page">
    <Navbar />
    <div class="list-content">
      <div class="filter-panel">
        <h3>筛选条件</h3>
        <el-form :model="filterForm">
          <el-form-item label="关键词">
            <el-input v-model="filterForm.keyword" placeholder="搜索民宿名称或地址" />
          </el-form-item>
          <el-form-item label="城市">
            <el-select v-model="filterForm.city" placeholder="请选择城市">
              <el-option label="全部" value="" />
              <el-option label="北京" value="北京" />
              <el-option label="上海" value="上海" />
              <el-option label="杭州" value="杭州" />
              <el-option label="成都" value="成都" />
              <el-option label="三亚" value="三亚" />
            </el-select>
          </el-form-item>
          <el-form-item label="价格区间">
            <el-select v-model="filterForm.priceRange">
              <el-option label="全部" value="" />
              <el-option label="¥100以下" value="0-100" />
              <el-option label="¥100-300" value="100-300" />
              <el-option label="¥300-500" value="300-500" />
              <el-option label="¥500以上" value="500+" />
            </el-select>
          </el-form-item>
          <el-form-item label="入住人数">
            <el-select v-model="filterForm.guests">
              <el-option label="不限" value="" />
              <el-option label="1人" value="1" />
              <el-option label="2人" value="2" />
              <el-option label="3-4人" value="3-4" />
              <el-option label="5人以上" value="5+" />
            </el-select>
          </el-form-item>
          <el-form-item label="户型">
            <el-select v-model="filterForm.roomType">
              <el-option label="不限" value="" />
              <el-option label="单间" value="single" />
              <el-option label="一室一厅" value="one-bedroom" />
              <el-option label="两室一厅" value="two-bedroom" />
              <el-option label="三室及以上" value="three-plus" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="result-panel">
        <div class="result-header">
          <span>共 {{ total }} 条结果</span>
          <el-select v-model="sortBy" @change="handleSort">
            <el-option label="默认排序" value="default" />
            <el-option label="价格从低到高" value="price-asc" />
            <el-option label="价格从高到低" value="price-desc" />
            <el-option label="评分最高" value="rating" />
            <el-option label="人气最高" value="popular" />
          </el-select>
        </div>

        <div class="hotel-list">
          <div v-for="hotel in hotels" :key="hotel.id" class="hotel-card" @click="goToDetail(hotel.id)">
            <img :src="hotel.coverImage" class="hotel-cover" />
            <div class="hotel-info">
              <h3>{{ hotel.name }}</h3>
              <p class="hotel-address">📍 {{ hotel.address }}</p>
              <div class="hotel-facilities">
                <span v-for="facility in hotel.facilities.slice(0, 3)" :key="facility" class="facility">{{ facility }}</span>
              </div>
              <div class="hotel-bottom">
                <div class="hotel-rating">
                  <span class="star">⭐</span>
                  <span>{{ hotel.rating }}</span>
                  <span class="review-count">({{ hotel.reviewCount }})</span>
                </div>
                <div class="hotel-price">
                  <span class="price">¥{{ hotel.minPrice }}</span>
                  <span class="unit">/晚起</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          @current-change="handlePageChange"
          layout="prev, pager, next, jumper"
        />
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
const filterForm = ref({
  keyword: '',
  city: '',
  priceRange: '',
  guests: '',
  roomType: ''
})
const sortBy = ref('default')
const hotels = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

onMounted(async () => {
  await loadHotels()
})

const loadHotels = async () => {
  try {
    const response = await searchHotels({
      ...filterForm.value,
      sortBy: sortBy.value,
      page: currentPage.value,
      size: pageSize.value
    })
    if (response.code === 200) {
      hotels.value = response.data.records
      total.value = response.data.total
    }
  } catch (error) {
    console.error(error)
  }
}

const handleSearch = async () => {
  currentPage.value = 1
  await loadHotels()
}

const handleReset = () => {
  filterForm.value = {
    keyword: '',
    city: '',
    priceRange: '',
    guests: '',
    roomType: ''
  }
  sortBy.value = 'default'
  currentPage.value = 1
  loadHotels()
}

const handleSort = () => {
  currentPage.value = 1
  loadHotels()
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadHotels()
}

const goToDetail = (hotelId) => {
  router.push(`/hotels/${hotelId}`)
}
</script>

<style scoped>
.hotel-list-page {
  min-height: 100vh;
}

.list-content {
  display: flex;
  gap: 20px;
  padding: 20px;
}

.filter-panel {
  width: 250px;
  background: white;
  padding: 20px;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.filter-panel h3 {
  margin-bottom: 20px;
}

.result-panel {
  flex: 1;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.hotel-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 30px;
}

.hotel-card {
  display: flex;
  background: white;
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: transform 0.3s;
}

.hotel-card:hover {
  transform: translateY(-3px);
}

.hotel-cover {
  width: 200px;
  height: 150px;
  object-fit: cover;
}

.hotel-info {
  flex: 1;
  padding: 20px;
}

.hotel-info h3 {
  margin-bottom: 10px;
}

.hotel-address {
  color: #666;
  margin-bottom: 10px;
}

.hotel-facilities {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.facility {
  background: #f0f0f0;
  padding: 3px 10px;
  border-radius: 10px;
  font-size: 12px;
}

.hotel-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.hotel-rating {
  display: flex;
  align-items: center;
  gap: 5px;
}

.star {
  font-size: 16px;
}

.review-count {
  color: #999;
  font-size: 14px;
}

.hotel-price {
  display: flex;
  align-items: baseline;
}

.price {
  font-size: 24px;
  font-weight: bold;
  color: #e74c3c;
}

.unit {
  color: #999;
  margin-left: 5px;
}
</style>
