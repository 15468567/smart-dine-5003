import request from './request'

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  adminLogin: (data) => request.post('/admin/auth/login', data)
}

export const menuApi = {
  categories: () => request.get('/categories'),
  dishes: (params = {}) => request.get('/dishes', { params }),
  dish: (id) => request.get(`/dishes/${id}`)
}

export const cartApi = {
  list: () => request.get('/cart'),
  add: (data) => request.post('/cart/items', data),
  update: (id, data) => request.put(`/cart/items/${id}`, data),
  remove: (id) => request.delete(`/cart/items/${id}`),
  clear: () => request.delete('/cart')
}

export const orderApi = {
  create: (data = {}) => request.post('/orders', data),
  list: (params = {}) => request.get('/orders', { params }),
  detail: (id) => request.get(`/orders/${id}`),
  cancel: (id) => request.post(`/orders/${id}/cancel`),
  pay: (id) => request.post(`/orders/${id}/pay`)
}

export const memberApi = {
  profile: () => request.get('/members/me'),
  update: (data) => request.put('/members/me', data),
  points: (params = {}) => request.get('/members/me/points/logs', { params })
}

export const adminApi = {
  dishes: (data) => request.post('/admin/dishes', data),
  dishStatus: (id, status) => request.put(`/admin/dishes/${id}/status`, null, { params: { status } }),
  dishStock: (id, stock) => request.put(`/admin/dishes/${id}/stock`, null, { params: { stock } }),
  category: (data) => request.post('/admin/categories', data),
  orders: (params = {}) => request.get('/admin/orders', { params }),
  orderStatus: (id, status) => request.put(`/admin/orders/${id}/status`, { status }),
  summary: () => request.get('/admin/stats/summary'),
  sales: (from, to) => request.get('/admin/stats/sales', { params: { from, to } }),
  topDishes: (from, to, limit = 10) => request.get('/admin/stats/top-dishes', { params: { from, to, limit } })
}
