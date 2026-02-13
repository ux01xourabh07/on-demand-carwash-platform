import { createContext, useContext, useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import { useToast } from "../components/Toast";

const UserContext = createContext();

export const UserProvider = ({ children }) => {
  const [role, setRole] = useState(null);
  const toast = useToast();

  useEffect(() => {
    const token = localStorage.getItem("token");
    if (token) {
      try {
        const decoded = JSON.parse(atob(token.split(".")[1]));
        const now = Math.floor(Date.now() / 1000);
        if (decoded.exp < now) {
          localStorage.removeItem("token");
        } else {
          setRole(decoded.Role || decoded.roles?.[0]?.authority);
        }
      } catch (e) {
        localStorage.removeItem("token");
      }
    }
  }, []);

  const login = async (usernameOrEmail, password) => {
    // Basic validation
    if (!usernameOrEmail?.trim()) {
      toast.error("Username or email is required");
      throw new Error("Username or email is required");
    }
    if (!password?.trim()) {
      toast.error("Password is required");
      throw new Error("Password is required");
    }

    try {
      const response = await axios.post(
        "http://localhost:8081/auth/api/v1/auth/signin",
        {
          usernameOrEmail,
          password,
        }
      );

      const { token } = response.data;
      if (!token) {
        toast.error("Invalid response from server");
        throw new Error("Invalid response from server");
      }

      localStorage.setItem("token", token);
      localStorage.setItem("username", usernameOrEmail);

      const decoded = JSON.parse(atob(token.split(".")[1]));
      const userRole = decoded.Role || decoded.roles?.[0]?.authority;
      setRole(userRole);

      toast.success("Login successful! Redirecting...");
      setTimeout(() => {
        window.location.href = `/${userRole.toLowerCase()}/dashboard`;
      }, 1000);
    } catch (error) {
      let errorMessage = "Login failed";

      if (error.response?.status === 401) {
        errorMessage = error.response.data || "Invalid credentials";
      } else if (error.response?.status === 409) {
        errorMessage = error.response.data || "User does not exist";
      } else if (error.response?.status >= 500) {
        errorMessage =
          error.response.data || "Server error. Please try again later";
      } else if (error.response?.data) {
        errorMessage = error.response.data;
      } else if (!navigator.onLine) {
        errorMessage = "No internet connection";
      }

      toast.error(errorMessage);
      throw new Error(errorMessage);
    }
  };

  const register = async (userData) => {
    // Basic validation - let backend handle detailed validation
    if (!userData.username?.trim()) {
      toast.error("Username is required");
      throw new Error("Username is required");
    }
    if (!userData.fullName?.trim()) {
      toast.error("Full name is required");
      throw new Error("Full name is required");
    }
    if (!userData.email?.trim()) {
      toast.error("Email is required");
      throw new Error("Email is required");
    }
    if (!userData.password?.trim()) {
      toast.error("Password is required");
      throw new Error("Password is required");
    }

    try {
      // Map frontend fields to backend DTO
      const backendData = {
        userName: userData.username,
        fullName: userData.fullName,
        password: userData.password,
        email: userData.email,
        phoneNumber: userData.phone,
        profileImageUrl: "",
      };

      const response = await axios.post(
        "http://localhost:8081/auth/api/v1/auth/signup",
        backendData
      );

      const { token } = response.data;
      if (!token) {
        toast.error("Invalid response from server");
        throw new Error("Invalid response from server");
      }

      localStorage.setItem("token", token);
      localStorage.setItem("username", userData.username);

      const decoded = JSON.parse(atob(token.split(".")[1]));
      const userRole = decoded.Role || decoded.roles?.[0]?.authority;
      setRole(userRole);

      toast.success("Registration successful! Redirecting...");
      setTimeout(() => {
        window.location.href = `/${userRole.toLowerCase()}/dashboard`;
      }, 1000);
    } catch (error) {
      let errorMessage = "Registration failed";

      if (error.response?.status === 409) {
        errorMessage = error.response.data || "User already exists";
      } else if (error.response?.status === 400) {
        // Handle validation errors from backend
        if (error.response.data?.includes("userName")) {
          errorMessage = "Username is required and cannot be blank";
        } else if (error.response.data?.includes("fullName")) {
          errorMessage = "Full name is required and cannot be blank";
        } else if (error.response.data?.includes("email")) {
          errorMessage = "Please enter a valid email address";
        } else if (error.response.data?.includes("password")) {
          errorMessage = "Password must be at least 8 characters";
        } else if (error.response.data?.includes("phoneNumber")) {
          errorMessage = "Please enter a valid phone number";
        } else {
          errorMessage = error.response.data || "Invalid registration data";
        }
      } else if (error.response?.status >= 500) {
        errorMessage =
          error.response.data || "Server error. Please try again later";
      } else if (error.response?.data) {
        errorMessage = error.response.data;
      } else if (!navigator.onLine) {
        errorMessage = "No internet connection";
      }

      toast.error(errorMessage);
      throw new Error(errorMessage);
    }
  };

  const logout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("username");
    setRole(null);
    toast.success("Logged out successfully");
    setTimeout(() => {
      window.location.href = "/login";
    }, 500);
  };

  return (
    <UserContext.Provider value={{ role, login, register, logout }}>
      {children}
    </UserContext.Provider>
  );
};

export const useUser = () => useContext(UserContext);
