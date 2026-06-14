import axios from './axios'

export const login = (data) => {
  return axios.post('/auth/login', data)
}

export const register = (data) => {
  return axios.post('/auth/register', data)
}

export const sendSms = (phone) => {
  return axios.post('/auth/send-sms', null, { params: { phone } })
}

export const resetPassword = (phone, newPassword) => {
  return axios.post('/auth/reset-password', null, { params: { phone, newPassword } })
}
