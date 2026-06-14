import axios from './axios'

export const createPayment = (orderId) => {
  return axios.post('/payments', null, { params: { orderId } })
}

export const getPaymentStatus = (id) => {
  return axios.get(`/payments/${id}`)
}

export const refund = (id) => {
  return axios.post(`/payments/${id}/refund`)
}
