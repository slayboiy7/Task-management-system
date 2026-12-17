import axios from 'axios';

const baseURL = new URL(import.meta.env.VITE_API_URL || 'http://localhost:8080', window.location.origin).href;

const api = axios.create({
  baseURL,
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

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const isAuthRequest = error.config?.url?.startsWith('/api/auth/');

    if (error.response?.status === 401 && !isAuthRequest) {
      localStorage.removeItem('token');
      localStorage.removeItem('userEmail');
      window.location.replace('/login');
    }

    return Promise.reject(error);
  },
);

export const login = (credentials) => api.post('/api/auth/login', credentials);
export const register = (credentials) => api.post('/api/auth/register', credentials);
export const logout = () => api.post('/api/auth/logout');
export const fetchUsers = () => api.get('/api/users');
export const fetchCurrentUser = () => api.get('/api/users/me');
export const updateProfile = (profile) => api.put('/api/users/me', profile);
export const uploadAvatar = (avatar) => {
  const formData = new FormData();
  formData.append('avatar', avatar);
  return api.post('/api/users/me/avatar', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
};
export const deleteAvatar = () => api.delete('/api/users/me/avatar');
export const resolveApiUrl = (path) => path ? new URL(path, api.defaults.baseURL).toString() : null;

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
  if (extraFilters.from) {
    params.append('from', extraFilters.from);
  }
  if (extraFilters.to) {
    params.append('to', extraFilters.to);
  }
  return api.get(`/api/tasks?${params.toString()}`);
};
export const fetchTaskById = (id) => api.get(`/api/tasks/${id}`);
export const fetchDeadlines = (from, to) => api.get('/api/tasks/deadlines', { params: { from, to } });
export const fetchAdminDashboard = (month) => api.get('/api/admin/dashboard', { params: { month } });
export const createTask = (task) => api.post('/api/tasks', task);
export const updateTask = (id, task) => api.put(`/api/tasks/${id}`, task);
export const deleteTask = (id) => api.delete(`/api/tasks/${id}`);
export const startTask = (id) => api.post(`/api/tasks/${id}/start`);
export const completeTask = (id) => api.post(`/api/tasks/${id}/complete`);
export const reopenTask = (id) => api.post(`/api/tasks/${id}/reopen`);

export default api;
