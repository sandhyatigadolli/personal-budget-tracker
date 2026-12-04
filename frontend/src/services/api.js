import axios from "axios";

// Set REACT_APP_API_URL when deploying; localhost is used otherwise
export const API_URL =
  process.env.REACT_APP_API_URL || "http://localhost:8080/api";
const TOKEN_KEY = "token";

export const getToken = () => localStorage.getItem(TOKEN_KEY);
export const setToken = (token) => localStorage.setItem(TOKEN_KEY, token);
export const clearToken = () => localStorage.removeItem(TOKEN_KEY);

const attachAuth = (client) => {
  // Add the token only to requests going to our own API
  client.interceptors.request.use((config) => {
    const url = `${config.baseURL || ""}${config.url || ""}`;
    if (getToken() && url.startsWith(API_URL)) {
      config.headers.Authorization = `Bearer ${getToken()}`;
    }
    return config;
  });

  // An expired or invalid token logs the user out
  client.interceptors.response.use(
    (response) => response,
    (error) => {
      if (error.response?.status === 401 && getToken()) {
        clearToken();
        window.dispatchEvent(new Event("auth:logout"));
      }
      return Promise.reject(error);
    }
  );
};

const api = axios.create({ baseURL: API_URL });
attachAuth(api);
attachAuth(axios); // the pages that import axios directly

export default api;
