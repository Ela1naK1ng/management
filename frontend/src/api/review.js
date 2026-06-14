import axios from './axios'

export const createReview = (data) => {
  return axios.post('/reviews', data)
}

export const getReviewsByHotel = (hotelId) => {
  return axios.get(`/hotels/${hotelId}/reviews`)
}

export const getReviewStatistics = (hotelId) => {
  return axios.get(`/hotels/${hotelId}/reviews/statistics`)
}

export const replyReview = (id, replyContent) => {
  return axios.put(`/reviews/${id}/reply`, null, { params: { replyContent } })
}

export const deleteReview = (id) => {
  return axios.delete(`/admin/reviews/${id}`)
}

export const getAllReviews = () => {
  return axios.get('/admin/reviews')
}
