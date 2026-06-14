import axios from './axios'

export const searchHotels = (params) => {
  return axios.get('/hotels', { params })
}

export const getPopularHotels = (limit = 10) => {
  return axios.get('/hotels/popular', { params: { limit } })
}

export const getHotelById = (id) => {
  return axios.get(`/hotels/${id}`)
}

export const getAllFacilities = () => {
  return axios.get('/hotels/facilities')
}

export const createHotel = (data) => {
  return axios.post('/owner/hotels', data)
}

export const updateHotel = (id, data) => {
  return axios.put(`/owner/hotels/${id}`, data)
}

export const updateHotelStatus = (id, status) => {
  return axios.put(`/owner/hotels/${id}/status`, null, { params: { status } })
}

export const getOwnerHotels = (params) => {
  return axios.get('/owner/hotels', { params })
}

export const getPendingAuditHotels = () => {
  return axios.get('/admin/hotels/pending')
}

export const auditHotel = (id, auditStatus) => {
  return axios.put(`/admin/hotels/${id}/audit`, null, { params: { auditStatus } })
}

export const getAllHotels = () => {
  return axios.get('/admin/hotels')
}
