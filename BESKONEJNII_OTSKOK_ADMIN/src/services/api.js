import axios from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://0.0.0.0:0';

const api = axios.create({
  baseURL: `${API_BASE_URL}/api`,
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    console.error('API Error:', error);
    return Promise.reject(error);
  }
);

export const cellsAPI = {
  getAll: () => api.get('/cells'),
  openCell: (cellNumber) => api.post(`/hardware/cells/${cellNumber}/open`),
  openCellDirect: (cellNumber) => {
    const androidApi = axios.create({
      baseURL: 'http://192.168.1.100:8080',
    });
    return androidApi.post('/api/openCell', { cellNumber });
  },
};

export const productsAPI = {
  getAll: () => api.get('/products'),
  create: (productData) => api.post('/products', productData),
  delete: (id) => api.delete(`/products/${id}`),
};

export const ordersAPI = {
  getAll: (skip = 0, limit = 100) => api.get(`/orders?skip=${skip}&limit=${limit}`),
  getById: (id) => api.get(`/orders/${id}`),
  create: (orderData) => api.post('/orders', orderData),
  delete: (id) => api.delete(`/orders/${id}`),
};

export default api;