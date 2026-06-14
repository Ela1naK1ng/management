<template>
  <div class="review-page">
    <Navbar />
    <div class="review-content" v-if="order">
      <h2>发表评价</h2>
      <div class="order-info">
        <div class="hotel-card">
          <img :src="order.roomImage" class="hotel-image" />
          <div class="hotel-info">
            <h3>{{ order.hotelName }}</h3>
            <p>{{ order.roomName }}</p>
            <span>{{ order.checkInDate }} - {{ order.checkOutDate }}</span>
          </div>
        </div>
      </div>

      <div class="review-form">
        <div class="rating-section">
          <span class="label">评分</span>
          <div class="stars">
            <span v-for="i in 5" :key="i" class="star" :class="{ active: i <= rating }" @click="setRating(i)">
              {{ i <= rating ? '⭐' : '☆' }}
            </span>
          </div>
        </div>

        <div class="input-section">
          <span class="label">评价内容</span>
          <el-textarea v-model="reviewContent" placeholder="请输入您的评价..." :rows="5" />
        </div>

        <div class="image-section">
          <span class="label">上传图片（可选）</span>
          <div class="upload-area">
            <div v-for="(img, index) in images" :key="index" class="image-item">
              <img :src="img" class="preview" />
              <span class="remove" @click="removeImage(index)">×</span>
            </div>
            <div v-if="images.length < 5" class="upload-btn" @click="triggerUpload">
              <span>+</span>
            </div>
            <input type="file" multiple accept="image/*" ref="fileInput" @change="handleFileUpload" />
          </div>
        </div>

        <div class="submit-section">
          <el-button type="primary" @click="submitReview">提交评价</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Navbar from '../../components/Navbar.vue'
import { getOrderById } from '../../api/order'
import { createReview } from '../../api/review'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const rating = ref(5)
const reviewContent = ref('')
const images = ref([])
const fileInput = ref(null)

onMounted(async () => {
  await loadOrder()
})

const loadOrder = async () => {
  try {
    const response = await getOrderById(route.params.orderId)
    if (response.code === 200) {
      order.value = response.data
    }
  } catch (error) {
    console.error(error)
  }
}

const setRating = (value) => {
  rating.value = value
}

const triggerUpload = () => {
  fileInput.value.click()
}

const handleFileUpload = (event) => {
  const files = Array.from(event.target.files)
  files.forEach(file => {
    if (images.value.length < 5) {
      const reader = new FileReader()
      reader.onload = (e) => {
        images.value.push(e.target.result)
      }
      reader.readAsDataURL(file)
    }
  })
  event.target.value = ''
}

const removeImage = (index) => {
  images.value.splice(index, 1)
}

const submitReview = async () => {
  if (!reviewContent.value.trim()) {
    alert('请输入评价内容')
    return
  }
  try {
    const response = await createReview({
      orderId: route.params.orderId,
      rating: rating.value,
      content: reviewContent.value,
      images: images.value
    })
    if (response.code === 200) {
      alert('评价提交成功')
      router.push('/orders')
    } else {
      alert(response.message)
    }
  } catch (error) {
    alert('提交失败')
  }
}
</script>

<style scoped>
.review-page {
  min-height: 100vh;
}

.review-content {
  padding: 20px;
  max-width: 600px;
  margin: 0 auto;
}

.review-content h2 {
  margin-bottom: 30px;
}

.order-info {
  margin-bottom: 30px;
}

.hotel-card {
  display: flex;
  background: white;
  padding: 20px;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.hotel-image {
  width: 120px;
  height: 100px;
  object-fit: cover;
  border-radius: 10px;
}

.hotel-info {
  flex: 1;
  padding-left: 20px;
}

.hotel-info h3 {
  margin-bottom: 10px;
}

.hotel-info p {
  color: #666;
  margin-bottom: 10px;
}

.review-form {
  background: white;
  padding: 30px;
  border-radius: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.rating-section,
.input-section,
.image-section {
  margin-bottom: 30px;
}

.label {
  display: block;
  margin-bottom: 15px;
  font-weight: bold;
}

.stars {
  display: flex;
  gap: 20px;
}

.star {
  font-size: 40px;
  cursor: pointer;
  transition: transform 0.2s;
}

.star:hover {
  transform: scale(1.2);
}

.star.active {
  color: #ffc107;
}

.upload-area {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.image-item {
  position: relative;
  width: 100px;
  height: 100px;
}

.preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 10px;
}

.remove {
  position: absolute;
  top: -10px;
  right: -10px;
  width: 25px;
  height: 25px;
  background: #dc3545;
  color: white;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  font-size: 18px;
}

.upload-btn {
  width: 100px;
  height: 100px;
  border: 2px dashed #ddd;
  border-radius: 10px;
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
}

.upload-btn span {
  font-size: 30px;
  color: #999;
}

.upload-btn:hover {
  border-color: #667eea;
}

.file-input {
  display: none;
}

.submit-section {
  text-align: center;
}

.submit-section .el-button {
  width: 200px;
  height: 50px;
  font-size: 18px;
}
</style>
