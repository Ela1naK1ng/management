<template>
  <div class="admin-review-management">
    <div class="layout">
      <AdminSidebar :activeMenu="'reviews'" @menu-change="handleMenuChange" />
      <div class="main-content">
        <div class="header">
          <h1>评价管理</h1>
        </div>

        <div class="review-list">
          <div v-for="review in reviews" :key="review.id" class="review-card">
            <div class="review-header">
              <div class="reviewer-info">
                <el-avatar>{{ review.userNickname?.charAt(0) }}</el-avatar>
                <span>{{ review.userNickname }}</span>
              </div>
              <div class="review-rating">
                <el-rate :value="review.rating" disabled show-score text-color="#ff9900" />
              </div>
              <span class="hotel-name">{{ review.hotelName }}</span>
            </div>
            <p class="review-content">{{ review.content }}</p>
            <div class="review-images" v-if="review.images?.length">
              <img v-for="(img, idx) in review.images" :key="idx" :src="img" class="review-img" />
            </div>
            <div class="review-footer">
              <span class="review-date">{{ formatDate(review.createTime) }}</span>
              <el-button size="small" type="danger" @click="handleDeleteReview(review.id)">删除评价</el-button>
            </div>
          </div>
        </div>

        <div v-if="reviews.length === 0" class="empty-state">
          <el-icon class="empty-icon"><Comment /></el-icon>
          <p>暂无评价</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Comment } from '@element-plus/icons-vue'
import AdminSidebar from '../../components/AdminSidebar.vue'
import { getAllReviews, deleteReview as deleteReviewApi } from '../../api/review'

const reviews = ref([])

onMounted(async () => {
  await loadReviews()
})

const loadReviews = async () => {
  try {
    const response = await getAllReviews()
    if (response.code === 200) {
      reviews.value = response.data.records
    }
  } catch (error) {
    console.error(error)
  }
}

const handleMenuChange = (menu) => {}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const handleDeleteReview = async (id) => {
  if (!confirm('确定要删除该评价吗？')) return
  try {
    await deleteReviewApi(id)
    reviews.value = reviews.value.filter(r => r.id !== id)
    alert('删除成功')
  } catch (error) {
    alert('删除失败')
  }
}
</script>

<style scoped>
.admin-review-management {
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

.review-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.review-card {
  background: white;
  padding: 20px;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.review-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.reviewer-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.hotel-name {
  margin-left: auto;
  color: #666;
  font-size: 14px;
}

.review-content {
  color: #666;
  line-height: 1.6;
  margin-bottom: 15px;
}

.review-images {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.review-img {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 8px;
}

.review-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #999;
}

.empty-state {
  text-align: center;
  padding: 60px;
}

.empty-icon {
  font-size: 64px;
  color: #ddd;
  margin-bottom: 20px;
}

.empty-state p {
  color: #999;
}
</style>
