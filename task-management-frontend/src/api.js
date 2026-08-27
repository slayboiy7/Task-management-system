import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080',
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
}, (error) => {
  return Promise.reject(error);
});

export const login = (credentials) => api.post('/api/auth/login', credentials);
export const register = (credentials) => api.post('/api/auth/register', credentials);
export const fetchUsers = () => api.get('/api/users');

export const fetchTasks = (status = null, pageNumber = 0, pageSize = 5, extraFilters = {}) => {
  const params = new URLSearchParams();
  params.append('pageNumber', pageNumber);
  params.append('pageSize', pageSize);
  if (status) {
    params.append('status', status);
  }
  if (extraFilters.title) {
    params.append('title', extraFilters.title);
  }
  if (extraFilters.priority) {
    params.append('priority', extraFilters.priority);
  }
  if (extraFilters.assignedUserId) {
    params.append('assignedUserId', extraFilters.assignedUserId);
  }
  return api.get(`/api/tasks?${params.toString()}`);
};
export const fetchTaskById = (id) => api.get(`/api/tasks/${id}`);
export const createTask = (task) => api.post('/api/tasks', task);
export const updateTask = (id, task) => api.put(`/api/tasks/${id}`, task);
export const deleteTask = (id) => api.delete(`/api/tasks/${id}`);
export const startTask = (id) => api.post(`/api/tasks/${id}/start`);
export const completeTask = (id) => api.post(`/api/tasks/${id}/complete`);

export default api;
