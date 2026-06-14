<template>
  <div class="owner-review-management">
    <div class="layout">
      <Sidebar :activeMenu="'reviews'" @menu-change="handleMenuChange" />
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
            </div>
            <p class="review-content">{{ review.content }}</p>
            <div class="review-images" v-if="review.images?.length">
              <img v-for="(img, idx) in review.images" :key="idx" :src="img" class="review-img" />
            </div>
            <div v-if="review.replyContent" class="review-reply">
              <span class="reply-label">我的回复：</span>
              <span>{{ review.replyContent }}</span>
            </div>
            <div class="review-footer">
              <span class="review-date">{{ formatDate(review.createTime) }}</span>
              <el-button v-if="!review.replyContent" size="small" @click="showReplyModal(review)">回复</el-button>
            </div>
          </div>
        </div>

        <div v-if="reviews.length === 0" class="empty-state">
          <el-icon class="empty-icon"><Comment /></el-icon>
          <p>暂无评价</p>
        </div>
      </div>
    </div>

    <el-dialog title="回复评价" :visible.sync="showModal">
      <el-form>
        <el-form-item label="回复内容">
          <el-textarea v-model="replyContent" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showModal = false">取消</el-button>
        <el-button type="primary" @click="submitReply">发送回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Comment } from '@element-plus/icons-vue'
import Sidebar from '../../components/Sidebar.vue'
import { getReviewsByHotel, replyReview } from '../../api/review'
import { getOwnerHotels } from '../../api/hotel'

const reviews = ref([])
const showModal = ref(false)
const replyContent = ref('')
const currentReview = ref(null)

onMounted(async () => {
  await loadReviews()
})

const loadReviews = async () => {
  try {
    const response = await getOwnerHotels()
    if (response.code === 200) {
      const hotels = response.data.records
      const allReviews = []
      for (const hotel of hotels) {
        const reviewRes = await getReviewsByHotel(hotel.id)
        if (reviewRes.code === 200) {
          allReviews.push(...reviewRes.data)
        }
      }
      reviews.value = allReviews.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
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

const showReplyModal = (review) => {
  currentReview.value = review
  replyContent.value = ''
  showModal.value = true
}

const submitReply = async () => {
  if (!replyContent.value.trim()) {
    alert('请输入回复内容')
    return
  }
  try {
    await replyReview(currentReview.value.id, replyContent.value)
    currentReview.value.replyContent = replyContent.value
    showModal.value = false
    alert('回复成功')
  } catch (error) {
    alert('回复失败')
  }
}
</script>

<style scoped>
.owner-review-management {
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
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.reviewer-info {
  display: flex;
  align-items: center;
  gap: 10px;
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

.review-reply {
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 15px;
}

.reply-label {
  color: #667eea;
  font-weight: 500;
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
