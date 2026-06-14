<template>
  <div class="owner-hotel-management">
    <div class="layout">
      <Sidebar :activeMenu="'hotels'" @menu-change="handleMenuChange" />
      <div class="main-content">
        <div class="header">
          <h1>民宿管理</h1>
          <el-button type="primary" @click="showAddModal = true">新增民宿</el-button>
        </div>

        <div class="filter-bar">
          <el-select v-model="statusFilter" placeholder="状态筛选" @change="handleStatusChange">
            <el-option label="全部" value="" />
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
            <el-option label="待审核" :value="2" />
          </el-select>
        </div>

        <div class="hotel-table">
          <el-table :data="hotels" border>
            <el-table-column prop="name" label="民宿名称" />
            <el-table-column prop="address" label="地址" />
            <el-table-column prop="minPrice" label="最低价">
              <template #default="scope">¥{{ scope.row.minPrice }}/晚</template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <span :class="['status-tag', getStatusClass(scope.row.status)]">
                  {{ getStatusText(scope.row.status) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="操作">
              <template #default="scope">
                <el-button size="small" @click="editHotel(scope.row)">编辑</el-button>
                <el-button size="small" @click="toggleStatus(scope.row)">
                  {{ scope.row.status === 1 ? '下架' : '上架' }}
                </el-button>
                <el-button size="small" @click="goToRooms(scope.row.id)">房间管理</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>

    <el-dialog title="新增/编辑民宿" v-model="showAddModal">
      <el-form :model="hotelForm">
        <el-form-item label="民宿名称">
          <el-input v-model="hotelForm.name" />
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="hotelForm.city" />
        </el-form-item>
        <el-form-item label="区域">
          <el-input v-model="hotelForm.district" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="hotelForm.address" />
        </el-form-item>
        <el-form-item label="简介">
          <textarea v-model="hotelForm.description" rows="4" class="textarea-input" />
        </el-form-item>
        <el-form-item label="封面图片">
          <el-input v-model="hotelForm.coverImage" placeholder="请输入图片URL" />
        </el-form-item>
        <el-form-item label="最低价格">
          <el-input v-model.number="hotelForm.minPrice" type="number" />
        </el-form-item>
        <el-form-item label="房间数量">
          <el-input v-model.number="hotelForm.roomCount" type="number" min="1" />
        </el-form-item>
        <el-form-item label="最大容纳人数">
          <el-input v-model.number="hotelForm.maxGuests" type="number" min="1" />
        </el-form-item>
        <el-form-item label="配套设施">
          <el-select v-model="hotelForm.facilityIds" multiple>
            <el-option v-for="facility in facilities" :key="facility.id" :label="facility.name" :value="facility.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddModal = false">取消</el-button>
        <el-button type="primary" @click="saveHotel">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Sidebar from '../../components/Sidebar.vue'
import { getOwnerHotels, createHotel, updateHotel, updateHotelStatus } from '../../api/hotel'
import { getAllFacilities } from '../../api/hotel'

const router = useRouter()
const showAddModal = ref(false)
const statusFilter = ref('')
const hotels = ref([])
const facilities = ref([])
const hotelForm = ref({
  id: null,
  name: '',
  address: '',
  city: '',
  district: '',
  description: '',
  images: [],
  minPrice: 0,
  roomCount: 1,
  maxGuests: 1,
  facilityIds: []
})

onMounted(async () => {
  await loadHotels()
  await loadFacilities()
})

const loadHotels = async () => {
  try {
    const params = {}
    if (statusFilter.value !== '') {
      params.status = Number(statusFilter.value)
    }
    const response = await getOwnerHotels(params)
    if (response.code === 200) {
      hotels.value = response.data.records
    }
  } catch (error) {
    console.error(error)
  }
}

const loadFacilities = async () => {
  try {
    const response = await getAllFacilities()
    if (response.code === 200) {
      facilities.value = response.data
    }
  } catch (error) {
    console.error(error)
  }
}

const getStatusText = (status) => {
  const map = { 0: '下架', 1: '上架', 2: '待审核' }
  return map[status] || status
}

const getStatusClass = (status) => {
  const map = { 0: 'offline', 1: 'online', 2: 'pending' }
  return map[status] || ''
}

const handleMenuChange = (menu) => {}

const handleStatusChange = async () => {
  await loadHotels()
}

const editHotel = (hotel) => {
  hotelForm.value = { ...hotel }
  showAddModal.value = true
}

const toggleStatus = async (hotel) => {
  try {
    const newStatus = hotel.status === 1 ? 0 : 1
    await updateHotelStatus(hotel.id, newStatus)
    hotel.status = newStatus
  } catch (error) {
    alert('操作失败')
  }
}

const goToRooms = (hotelId) => {
  router.push(`/owner/hotels/${hotelId}/rooms`)
}

const saveHotel = async () => {
  try {
    const formData = { ...hotelForm.value }
    if (formData.coverImage) {
      formData.images = [formData.coverImage]
    } else {
      formData.images = []
    }
    delete formData.coverImage
    
    console.log('提交的数据:', JSON.stringify(formData, null, 2))
    
    if (hotelForm.value.id) {
      await updateHotel(hotelForm.value.id, formData)
    } else {
      await createHotel(formData)
    }
    showAddModal.value = false
    loadHotels()
    alert('保存成功')
  } catch (error) {
    console.error('保存民宿失败:', error)
    if (error.response) {
      console.error('响应数据:', error.response.data)
      console.error('状态码:', error.response.status)
    }
    alert('保存失败')
  }
}
</script>

<style scoped>
.owner-hotel-management {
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

.filter-bar {
  margin-bottom: 20px;
}

.hotel-table {
  background: white;
  border-radius: 15px;
  padding: 20px;
}

.status-tag {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
}

.status-tag.online {
  background: #d4edda;
  color: #155724;
}

.status-tag.offline {
  background: #f8d7da;
  color: #721c24;
}

.status-tag.pending {
  background: #fff3cd;
  color: #856404;
}

.textarea-input {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  resize: none;
  box-sizing: border-box;
}

.textarea-input:focus {
  outline: none;
  border-color: #409eff;
}
</style>
