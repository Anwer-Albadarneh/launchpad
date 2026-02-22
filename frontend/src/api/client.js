import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
});

// Add basic auth header if credentials are configured
const username = import.meta.env.VITE_API_USERNAME;
const password = import.meta.env.VITE_API_PASSWORD;
if (username && password) {
  api.defaults.headers.common['Authorization'] =
    'Basic ' + btoa(`${username}:${password}`);
}

// Apps
export function fetchApps(params = {}) {
  return api.get('/apps', { params }).then((res) => res.data);
}

export function fetchAppById(id) {
  return api.get(`/apps/${id}`).then((res) => res.data);
}

export function fetchTodayApps() {
  return api.get('/apps/today').then((res) => res.data);
}

// Ratings
export function rateApp(appId, score, notes = '') {
  return api.post(`/apps/${appId}/rate`, { score, notes }).then((res) => res.data);
}

// Trends
export function fetchDailyTrends(days = 30) {
  return api.get('/trends/daily', { params: { days } }).then((res) => res.data);
}

export function fetchCategoryTrends() {
  return api.get('/trends/categories').then((res) => res.data);
}

export function fetchSourceTrends() {
  return api.get('/trends/sources').then((res) => res.data);
}

// Scraper
export function triggerScrape() {
  return api.post('/scraper/run').then((res) => res.data);
}

export function fetchScraperStatus() {
  return api.get('/scraper/status').then((res) => res.data);
}

export default api;
