<template>
  <div class="admin-hotel-audit">
    <div class="layout">
      <AdminSidebar :activeMenu="'hotels'" @menu-change="handleMenuChange" />
      <div class="main-content">
        <div class="header">
          <h1>民宿审核</h1>
        </div>

        <div class="filter-bar">
          <el-select v-model="statusFilter" placeholder="状态筛选">
            <el-option label="全部" value="" />
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="3" />
          </el-select>
        </div>

        <div class="hotel-list">
          <div v-for="hotel in filteredHotels" :key="hotel.id" class="hotel-card">
            <div class="hotel-header">
              <img :src="hotel.coverImage" class="hotel-cover" />
              <div class="hotel-info">
                <h3>{{ hotel.name }}</h3>
                <p>{{ hotel.address }}</p>
                <p class="hotel-desc">{{ hotel.description }}</p>
              </div>
            </div>
            <div class="hotel-footer">
              <span :class="['status-tag', getStatusClass(hotel.auditStatus)]">
                {{ getStatusText(hotel.auditStatus) }}
              </span>
              <div class="actions">
                <template v-if="hotel.auditStatus === 0">
                  <el-button size="small" type="primary" @click="handleApproveHotel(hotel.id)">通过</el-button>
                  <el-button size="small" type="danger" @click="handleRejectHotel(hotel.id)">驳回</el-button>
                </template>
                <template v-else>
                  <el-button size="small" type="warning" @click="handleRecallHotel(hotel.id)">撤回</el-button>
                </template>
              </div>
            </div>
          </div>
        </div>

        <div v-if="filteredHotels.length === 0" class="empty-state">
          <el-icon class="empty-icon"><House /></el-icon>
          <p>暂无民宿</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { House } from '@element-plus/icons-vue'
import AdminSidebar from '../../components/AdminSidebar.vue'
import { getPendingAuditHotels, auditHotel, getAllHotels } from '../../api/hotel'

const statusFilter = ref('')
const hotels = ref([])

const filteredHotels = computed(() => {
  if (statusFilter.value === '' || statusFilter.value === undefined || statusFilter.value === null) {
    return hotels.value
  }
  
  const filterValue = Number(statusFilter.value)
  return hotels.value.filter(h => Number(h.auditStatus) === filterValue)
})

onMounted(async () => {
  await loadHotels()
})

const loadHotels = async () => {
  try {
    console.log('=== 开始加载民宿列表 ===')
    console.log('当前token:', localStorage.getItem('token'))
    console.log('请求URL:', '/admin/hotels')
    
    const response = await getAllHotels()
    
    console.log('响应数据:', response)
    
    if (response.code === 200) {
      hotels.value = response.data
      console.log('民宿列表加载成功:', hotels.value)
    } else {
      console.error('响应码不为200:', response.code, response.message)
    }
  } catch (error) {
    console.error('=== 加载民宿失败 ===')
    console.error('错误对象:', error)
    if (error.response) {
      console.error('响应状态:', error.response.status)
      console.error('响应数据:', error.response.data)
      console.error('响应头:', error.response.headers)
    } else if (error.request) {
      console.error('请求对象:', error.request)
    } else {
      console.error('错误信息:', error.message)
    }
    console.error('错误配置:', error.config)
  }
}

const handleMenuChange = (menu) => {}

const getStatusText = (auditStatus) => {
  const map = { 0: '待审核', 1: '已通过', 3: '已驳回' }
  return map[auditStatus] || auditStatus
}

const getStatusClass = (auditStatus) => {
  const map = { 0: 'pending', 1: 'approved', 3: 'rejected' }
  return map[auditStatus] || ''
}

const handleApproveHotel = async (id) => {
  if (!confirm('确定要通过该民宿审核吗？')) return
  try {
    await auditHotel(id, 1)
    loadHotels()
    alert('审核通过')
  } catch (error) {
    alert('操作失败')
  }
}

const handleRejectHotel = async (id) => {
  if (!confirm('确定要驳回该民宿吗？')) return
  try {
    await auditHotel(id, 3)
    loadHotels()
    alert('已驳回')
  } catch (error) {
    alert('操作失败')
  }
}

const handleRecallHotel = async (id) => {
  if (!confirm('确定要撤回该民宿的审核状态吗？撤回后将变为待审核状态。')) return
  try {
    await auditHotel(id, 0)
    loadHotels()
    alert('已撤回')
  } catch (error) {
    alert('操作失败')
  }
}
</script>

<style scoped>
.admin-hotel-audit {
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
  margin-bottom: 20px;
}

.hotel-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.hotel-card {
  background: white;
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.hotel-header {
  display: flex;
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

.hotel-info p {
  color: #666;
  margin-bottom: 5px;
}

.hotel-desc {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.hotel-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-top: 1px solid #f0f0f0;
}

.status-tag {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
}

.status-tag.pending {
  background: #fff3cd;
  color: #856404;
}

.status-tag.approved {
  background: #d4edda;
  color: #155724;
}

.status-tag.rejected {
  background: #f8d7da;
  color: #721c24;
}

.status-tag.offline {
  background: #e2e3e5;
  color: #6c757d;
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