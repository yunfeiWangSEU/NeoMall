import axios from "axios";
import type { AuthResponse, Category, CreateUserRequest, Order, Product, ProductRequest, UpdateUserStatusRequest, User } from "./types";

const TOKEN_KEY = "mini_mall_admin_token";

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8088/api"
});

http.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export function saveToken(auth: AuthResponse) {
  localStorage.setItem(TOKEN_KEY, auth.token);
  localStorage.setItem("mini_mall_admin_user", JSON.stringify(auth));
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem("mini_mall_admin_user");
}

export function hasToken() {
  return Boolean(localStorage.getItem(TOKEN_KEY));
}

export function money(cents: number) {
  return `¥${(cents / 100).toFixed(2)}`;
}

export const api = {
  login: (email: string, password: string) => http.post<AuthResponse>("/auth/login", { email, password }).then((r) => r.data),
  products: () => http.get<Product[]>("/admin/products").then((r) => r.data),
  createProduct: (payload: ProductRequest) => http.post("/admin/products", payload).then((r) => r.data),
  updateProduct: (id: number, payload: ProductRequest) => http.put(`/admin/products/${id}`, payload).then((r) => r.data),
  deleteProduct: (id: number) => http.delete(`/admin/products/${id}`),
  categories: () => http.get<Category[]>("/admin/categories").then((r) => r.data),
  createCategory: (payload: Omit<Category, "id">) => http.post<Category>("/admin/categories", payload).then((r) => r.data),
  updateCategory: (id: number, payload: Omit<Category, "id">) => http.put<Category>(`/admin/categories/${id}`, payload).then((r) => r.data),
  deleteCategory: (id: number) => http.delete(`/admin/categories/${id}`),
  orders: () => http.get<Order[]>("/admin/orders").then((r) => r.data),
  updateOrderStatus: (id: number, status: Order["status"]) => http.put<Order>(`/admin/orders/${id}/status`, { status }).then((r) => r.data),
  users: () => http.get<User[]>("/admin/users").then((r) => r.data),
  createUser: (payload: CreateUserRequest) => http.post<User>("/admin/users", payload).then((r) => r.data),
  updateUserStatus: (id: number, payload: UpdateUserStatusRequest) => http.put<User>(`/admin/users/${id}/status`, payload).then((r) => r.data)
};
