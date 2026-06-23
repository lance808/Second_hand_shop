// 校园二手交易平台 - API 封装层
const BASE = '';

async function request(url, options = {}) {
  const token = localStorage.getItem('token');
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  if (token) headers['Authorization'] = token;
  const res = await fetch(BASE + url, { ...options, headers });
  const data = await res.json();
  if (data.code !== 200 && data.code !== undefined) {
    throw new Error(data.message || '请求失败');
  }
  return data;
}

const api = {
  // 用户
  login: (body) => request('/api/user/login', { method: 'POST', body: JSON.stringify(body) }),
  register: (body) => request('/api/user/register', { method: 'POST', body: JSON.stringify(body) }),
  getUserInfo: () => request('/api/user/info'),
  updateUserInfo: (body) => request('/api/user/info', { method: 'PUT', body: JSON.stringify(body) }),

  // 分类
  getCategories: () => request('/api/category/list'),

  // 商品
  publish: (body) => request('/api/product', { method: 'POST', body: JSON.stringify(body) }),
  getProducts: (params) => {
    const qs = new URLSearchParams(params).toString();
    return request('/api/product/list?' + qs);
  },
  getProductDetail: (id) => request('/api/product/' + id),
  updateProduct: (id, body) => request('/api/product/' + id, { method: 'PUT', body: JSON.stringify(body) }),
  deleteProduct: (id) => request('/api/product/' + id, { method: 'DELETE' }),
  getMyProducts: (params) => {
    const qs = new URLSearchParams(params).toString();
    return request('/api/product/my?' + qs);
  },

  // 收藏
  addFavorite: (productId) => request('/api/favorite/' + productId, { method: 'POST' }),
  removeFavorite: (productId) => request('/api/favorite/' + productId, { method: 'DELETE' }),
  getFavorites: () => request('/api/favorite/list'),

  // 购物车
  addCart: (productId) => request('/api/cart/' + productId, { method: 'POST' }),
  removeCart: (productId) => request('/api/cart/' + productId, { method: 'DELETE' }),
  getCart: () => request('/api/cart/list'),

  // 订单
  createOrder: (productId) => request('/api/order', { method: 'POST', body: JSON.stringify({ productId }) }),
  getBuyOrders: (params) => {
    const qs = new URLSearchParams(params).toString();
    return request('/api/order/list?' + qs);
  },
  getSellOrders: (params) => {
    const qs = new URLSearchParams(params).toString();
    return request('/api/order/sold?' + qs);
  },
  updateOrderStatus: (id, status) => request('/api/order/' + id + '/status', { method: 'PUT', body: JSON.stringify({ status }) }),

  // 评论
  addComment: (body) => request('/api/comment', { method: 'POST', body: JSON.stringify(body) }),
  getComments: (productId) => request('/api/comment/product/' + productId),
};
