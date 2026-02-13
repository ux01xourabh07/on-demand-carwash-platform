import axios from 'axios';

const AdminAPI = axios.create({
  baseURL: 'http://localhost:8081/admin-service/api/v1/',
});

AdminAPI.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export default AdminAPI;
