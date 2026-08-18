import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080',
  headers: {
    'Content-Type': 'application/json',
  },
});

export const fetchTasks = (status = null, pageNumber = 0, pageSize = 5) => {
  let url = `/tasks?pageNumber=${pageNumber}&pageSize=${pageSize}`;
  if (status) {
    url += `&status=${status}`;
  }
  return api.get(url);
};
export const fetchTaskById = (id) => api.get(`/tasks/${id}`);
export const createTask = (task) => api.post('/tasks', task);
export const updateTask = (id, task) => api.put(`/tasks/${id}`, task);
export const deleteTask = (id) => api.delete(`/tasks/${id}`);
export const startTask = (id) => api.post(`/tasks/${id}/start`);
export const completeTask = (id) => api.post(`/tasks/${id}/complete`);

export default api;
