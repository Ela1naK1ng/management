import axios from './axios'

export const getOwnerStats = () => {
  return axios.get('/owner/stats')
}

export const getAdminStats = () => {
  return axios.get('/admin/stats')
}