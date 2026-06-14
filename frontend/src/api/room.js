import axios from './axios'

export const getRoomsByHotel = (hotelId) => {
  return axios.get(`/hotels/${hotelId}/rooms`)
}

export const getRoomById = (id) => {
  return axios.get(`/rooms/${id}`)
}

export const createRoom = (data) => {
  return axios.post('/owner/rooms', data)
}

export const updateRoom = (id, data) => {
  return axios.put(`/owner/rooms/${id}`, data)
}

export const deleteRoom = (id) => {
  return axios.delete(`/owner/rooms/${id}`)
}
