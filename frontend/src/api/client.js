import axios from "axios";

// One axios instance per microservice. The JWT is attached automatically.
function createClient(baseURL, redirectOnExpiry) {
  const client = axios.create({ baseURL });

  client.interceptors.request.use((config) => {
    const token = localStorage.getItem("token");
    if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
  });

  if (redirectOnExpiry) {
    client.interceptors.response.use(
      (response) => response,
      (error) => {
        // Expired or invalid token: clear the session and go to the login page
        if (error.response?.status === 401) {
          localStorage.removeItem("token");
          localStorage.removeItem("user");
          window.location.href = "/login";
        }
        return Promise.reject(error);
      }
    );
  }
  return client;
}

export const authApi = createClient(import.meta.env.VITE_AUTH_URL || "http://localhost:8081", false);
export const workshopApi = createClient(import.meta.env.VITE_WORKSHOP_URL || "http://localhost:8082", true);
export const registrationApi = createClient(import.meta.env.VITE_REGISTRATION_URL || "http://localhost:8083", true);

// Turns any axios error into a message that can be shown to the user
export function errorMessage(error) {
  if (error.response?.data?.message) return error.response.data.message;
  if (error.request) return "Cannot reach the server. Check that all backend services are running.";
  return "Something went wrong. Please try again.";
}
