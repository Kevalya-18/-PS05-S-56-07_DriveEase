import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8080",
  headers: {
    "Content-Type": "application/json",
  },
});

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("driveease_token");

    if (token) {
      config.headers = config.headers || {};
      config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
  },
  (error) => Promise.reject(error)
);

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      const publicPaths = ["/login", "/register", "/"];
      if (!publicPaths.includes(window.location.pathname)) {
        localStorage.removeItem("driveease_token");
        localStorage.removeItem("driveease_user_id");
        localStorage.removeItem("driveease_name");
        localStorage.removeItem("driveease_email");
        localStorage.removeItem("driveease_role");
        window.location.href = "/login";
      }
    }
    return Promise.reject(error);
  }
);

export default api;