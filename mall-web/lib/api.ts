import type { AuthResponse, CartResponse, Category, Order, ProductDetail, ProductSummary } from "./types";

const API_BASE = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8088/api";
const TOKEN_KEY = "mini_mall_token";
const USER_KEY = "mini_mall_user";

export function money(cents: number) {
  return `¥${(cents / 100).toFixed(2)}`;
}

export function getToken() {
  if (typeof window === "undefined") return null;
  return localStorage.getItem(TOKEN_KEY);
}

export function getUser(): AuthResponse | null {
  if (typeof window === "undefined") return null;
  const raw = localStorage.getItem(USER_KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch {
    clearAuth();
    return null;
  }
}

export function saveAuth(auth: AuthResponse) {
  localStorage.setItem(TOKEN_KEY, auth.token);
  localStorage.setItem(USER_KEY, JSON.stringify(auth));
}

export function clearAuth() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

export class ApiError extends Error {
  status: number;

  constructor(message: string, status: number) {
    super(message);
    this.name = "ApiError";
    this.status = status;
  }
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  headers.set("Content-Type", "application/json");
  const token = getToken();
  if (token) headers.set("Authorization", `Bearer ${token}`);
  const response = await fetch(`${API_BASE}${path}`, { ...init, headers, cache: "no-store" });
  if (!response.ok) {
    const error = await response.json().catch(() => ({ message: "Request failed" }));
    throw new ApiError(error.message ?? "Request failed", response.status);
  }
  return response.status === 204 ? (undefined as T) : response.json();
}

export const api = {
  categories: () => request<Category[]>("/categories"),
  products: (params = "") => request<ProductSummary[]>(`/products${params}`),
  product: (id: string | number) => request<ProductDetail>(`/products/${id}`),
  login: (email: string, password: string) => request<AuthResponse>("/auth/login", { method: "POST", body: JSON.stringify({ email, password }) }),
  register: (email: string, password: string, nickname: string) => request<AuthResponse>("/auth/register", { method: "POST", body: JSON.stringify({ email, password, nickname }) }),
  cart: () => request<CartResponse>("/cart"),
  addCart: (skuId: number, quantity = 1) => request<CartResponse>("/cart/items", { method: "POST", body: JSON.stringify({ skuId, quantity }) }),
  updateCart: (id: number, payload: { quantity?: number; selected?: boolean }) => request<CartResponse>(`/cart/items/${id}`, { method: "PUT", body: JSON.stringify(payload) }),
  deleteCart: (id: number) => request<CartResponse>(`/cart/items/${id}`, { method: "DELETE" }),
  createOrder: (payload: { shippingName: string; shippingPhone: string; shippingAddress: string }) => request<Order>("/orders", { method: "POST", body: JSON.stringify(payload) }),
  orders: () => request<Order[]>("/orders"),
  pay: (id: number) => request<Order>(`/orders/${id}/pay`, { method: "POST" }),
  cancelOrder: (id: number) => request<Order>(`/orders/${id}/cancel`, { method: "POST" })
};
