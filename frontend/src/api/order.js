import axios from './axios'

export const createOrder = (data) => {
  return axios.post('/orders', data)
}

export const getOrderById = (id) => {
  return axios.get(`/orders/${id}`)
}

export const getOrdersByUser = (params) => {
  return axios.get('/orders', { params })
}

export const cancelOrder = (id) => {
  return axios.put(`/orders/${id}/cancel`)
}

export const getOrdersByHotel = (hotelId) => {
  return axios.get('/owner/orders', { params: { hotelId } })
}

export const confirmOrder = (id) => {
  return axios.put(`/owner/orders/${id}/confirm`)
}

export const checkIn = (id) => {
  return axios.put(`/owner/orders/${id}/check-in`)
}

export const checkOut = (id) => {
  return axios.put(`/owner/orders/${id}/check-out`)
}

export const getAllOrders = (params) => {
  return axios.get('/admin/orders', { params })
}
