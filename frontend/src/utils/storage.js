export const getToken = () => {
  return localStorage.getItem('token')
}

export const setToken = (token) => {
  localStorage.setItem('token', token)
}

export const removeToken = () => {
  localStorage.removeItem('token')
}

export const getUserInfo = () => {
  return {
    userId: localStorage.getItem('userId'),
    role: localStorage.getItem('role'),
    nickname: localStorage.getItem('nickname')
  }
}

export const setUserInfo = (userInfo) => {
  localStorage.setItem('userId', userInfo.userId)
  localStorage.setItem('role', userInfo.role)
  localStorage.setItem('nickname', userInfo.nickname)
}

export const clearUserInfo = () => {
  localStorage.removeItem('userId')
  localStorage.removeItem('role')
  localStorage.removeItem('nickname')
  localStorage.removeItem('token')
}
