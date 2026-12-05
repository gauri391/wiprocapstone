import { createContext, useContext, useState } from "react";
import { authApi } from "../api/client.js";

const AuthContext = createContext(null);

function readStoredUser() {
  try {
    return JSON.parse(localStorage.getItem("user"));
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  // user = { token, id, name, email, role }  (kept in localStorage so a refresh keeps you logged in)
  const [user, setUser] = useState(readStoredUser);

  const saveSession = (data) => {
    localStorage.setItem("token", data.token);
    localStorage.setItem("user", JSON.stringify(data));
    setUser(data);
  };

  const login = async (email, password) => {
    const { data } = await authApi.post("/api/auth/login", { email, password });
    saveSession(data);
    return data;
  };

  const register = async (name, email, password) => {
    const { data } = await authApi.post("/api/auth/register", { name, email, password });
    saveSession(data);
    return data;
  };

  const logout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    setUser(null);
  };

  const value = { user, login, register, logout, isAdmin: user?.role === "ADMIN" };
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
