import axios from "axios";
import AuthService from "./services/auth.service";

const http = axios.create({
  baseURL: "http://localhost:8080",
  headers: {
    "Content-type": "application/json"
  }
});

http.interceptors.request.use(
    (config) => {
      const user = AuthService.getUser();
      if (user && user.access_token && !config.url.includes('/signup') && !config.url.includes('/login')) {
        config.headers.Authorization = `Bearer ${user.access_token}`;
      }
      return config;
    },
    (error) => {
      return Promise.reject(error);
    }
);

http.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && (error.response.status === 401 || error.response.status === 403)) {
      window.location.href = '/register';
      AuthService.logout();
    }
    return Promise.reject(error);
  }
);

export default http;
