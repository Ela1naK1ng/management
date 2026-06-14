<template>
  <div class="owner-room-management">
    <div class="layout">
      <Sidebar :activeMenu="'hotels'" @menu-change="handleMenuChange" />
      <div class="main-content">
        <div class="header">
          <h1>房间管理</h1>
          <el-button type="primary" @click="showAddModal = true">新增房间</el-button>
        </div>

        <div class="hotel-info-card">
          <span>所属民宿：</span>
          <span>{{ hotelName }}</span>
        </div>

        <div class="room-table">
          <el-table :data="rooms" border>
            <el-table-column prop="name" label="房间名称" />
            <el-table-column prop="roomType" label="户型" />
            <el-table-column prop="maxGuests" label="可住人数" />
            <el-table-column prop="area" label="面积(平方米)" />
            <el-table-column prop="price" label="价格">
              <template #default="scope">¥{{ scope.row.price }}/人</template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <span :class="['status-tag', scope.row.status === 1 ? 'normal' : 'repair']">
                  {{ scope.row.status === 1 ? '正常' : '维修' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="操作">
              <template #default="scope">
                <el-button size="small" @click="editRoom(scope.row)">编辑</el-button>
                <el-button size="small" @click="toggleRoomStatus(scope.row)">
                  {{ scope.row.status === 1 ? '维修' : '正常' }}
                </el-button>
                <el-button size="small" type="danger" @click="handleDeleteRoom(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>

    <el-dialog title="新增/编辑房间" v-model="showAddModal">
      <el-form :model="roomForm">
        <el-form-item label="房间号">
          <el-input v-model="roomForm.roomNo" />
        </el-form-item>
        <el-form-item label="户型">
          <el-select v-model="roomForm.type">
            <el-option label="单间" value="single" />
            <el-option label="一室一厅" value="one" />
            <el-option label="两室一厅" value="two" />
            <el-option label="三室及以上" value="three" />
          </el-select>
        </el-form-item>
        <el-form-item label="可住人数">
          <el-input type="number" v-model="roomForm.capacity" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input type="number" v-model="roomForm.price" />
        </el-form-item>
        <el-form-item label="图片URL">
          <el-input v-model="roomForm.images" placeholder="多个图片用逗号分隔" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="roomForm.description" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddModal = false">取消</el-button>
        <el-button type="primary" @click="saveRoom">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import Sidebar from '../../components/Sidebar.vue'
import { getRoomsByHotel, createRoom, updateRoom, deleteRoom as deleteRoomApi } from '../../api/room'
import { getHotelById } from '../../api/hotel'

const route = useRoute()
const hotelId = route.params.id
const showAddModal = ref(false)
const rooms = ref([])
const hotelName = ref('')
const roomForm = ref({
  id: null,
  hotelId: hotelId,
  roomNo: '',
  type: 'single',
  capacity: 2,
  price: 100,
  images: '',
  description: '',
  status: 1
})

onMounted(async () => {
  await loadRooms()
  await loadHotelInfo()
})

const loadRooms = async () => {
  try {
    const response = await getRoomsByHotel(hotelId)
    if (response.code === 200) {
      rooms.value = response.data
    }
  } catch (error) {
    console.error(error)
  }
}

const loadHotelInfo = async () => {
  try {
    const response = await getHotelById(hotelId)
    if (response.code === 200) {
      hotelName.value = response.data.name
    }
  } catch (error) {
    console.error(error)
  }
}

const handleMenuChange = (menu) => {}

const editRoom = (room) => {
  roomForm.value = { ...room }
  showAddModal.value = true
}

const toggleRoomStatus = async (room) => {
  try {
    const newStatus = room.status === 1 ? 0 : 1
    roomForm.value = { ...room, status: newStatus }
    await updateRoom(room.id, roomForm.value)
    room.status = newStatus
  } catch (error) {
    alert('操作失败')
  }
}

const handleDeleteRoom = async (id) => {
  if (!confirm('确定要删除吗？')) return
  try {
    await deleteRoomApi(id)
    rooms.value = rooms.value.filter(r => r.id !== id)
  } catch (error) {
    alert('删除失败')
  }
}

const saveRoom = async () => {
  roomForm.value.hotelId = hotelId
  
  const roomData = { ...roomForm.value }
  if (roomData.images) {
    roomData.images = roomData.images.split(',').map(url => url.trim()).filter(url => url)
  } else {
    roomData.images = []
  }
  
  console.log('提交的数据:', JSON.stringify(roomData))
  
  try {
    if (roomForm.value.id) {
      await updateRoom(roomForm.value.id, roomData)
    } else {
      await createRoom(roomData)
    }
    showAddModal.value = false
    loadRooms()
    alert('保存成功')
  } catch (error) {
    console.log('保存房间失败:', error)
    if (error.response) {
      console.log('响应数据:', error.response.data)
      console.log('状态码:', error.response.status)
    }
    alert('保存失败')
  }
}
</script>

<style scoped>
.owner-room-management {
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

.hotel-info-card {
  background: white;
  padding: 15px 20px;
  border-radius: 10px;
  margin-bottom: 20px;
}

.room-table {
  background: white;
  border-radius: 15px;
  padding: 20px;
}

.status-tag {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
}

.status-tag.normal {
  background: #d4edda;
  color: #155724;
}

.status-tag.repair {
  background: #fff3cd;
  color: #856404;
}
</style>
