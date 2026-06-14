import axios from './axios'

export const getTenants = (params) => {
  return axios.get('/admin/tenants', { params })
}

export const getOwners = (params) => {
  return axios.get('/admin/owners', { params })
}

export const getUserById = (id) => {
  return axios.get(`/admin/users/${id}`)
}

export const disableUser = (id) => {
  return axios.put(`/admin/users/${id}/disable`)
}

export const enableUser = (id) => {
  return axios.put(`/admin/users/${id}/enable`)
}

export const resetPassword = (id, newPassword) => {
  return axios.put(`/admin/users/${id}/reset-password`, { newPassword })
}

export const updateOwnerInfo = (id, data) => {
  return axios.put(`/admin/owners/${id}`, data)
}

export const searchUsers = (keyword, roleId) => {
  return axios.get('/admin/users/search', { params: { keyword, roleId } })
}
