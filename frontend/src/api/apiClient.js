import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

/**
 * Centralized Axios client for communicating with the SkillPath Spring Boot REST API.
 * Automatically attaches the JWT Bearer token and handles 401 session expiration.
 */
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('skillpath_token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !error.config?.url?.includes('/auth/')) {
      localStorage.removeItem('skillpath_token');
      localStorage.removeItem('skillpath_user');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export function extractErrorMessage(err, fallback = 'Something went wrong. Please try again.') {
  const data = err?.response?.data;
  if (data?.validationErrors) {
    const firstKey = Object.keys(data.validationErrors)[0];
    if (firstKey) return `${firstKey}: ${data.validationErrors[firstKey]}`;
  }
  return data?.message || err?.message || fallback;
}

export default apiClient;
