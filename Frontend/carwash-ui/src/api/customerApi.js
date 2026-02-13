import axios from 'axios';

const CustomerAPI = axios.create({
  baseURL: 'http://localhost:8081/customer/api/v1',
});

CustomerAPI.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export default CustomerAPI;
