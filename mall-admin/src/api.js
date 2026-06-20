import axios from "axios";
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
export function saveToken(auth) {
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
export function money(cents) {
    return `¥${(cents / 100).toFixed(2)}`;
}
export const api = {
    login: (email, password) => http.post("/auth/login", { email, password }).then((r) => r.data),
    products: () => http.get("/admin/products").then((r) => r.data),
    createProduct: (payload) => http.post("/admin/products", payload).then((r) => r.data),
    updateProduct: (id, payload) => http.put(`/admin/products/${id}`, payload).then((r) => r.data),
    deleteProduct: (id) => http.delete(`/admin/products/${id}`),
    categories: () => http.get("/admin/categories").then((r) => r.data),
    createCategory: (payload) => http.post("/admin/categories", payload).then((r) => r.data),
    updateCategory: (id, payload) => http.put(`/admin/categories/${id}`, payload).then((r) => r.data),
    deleteCategory: (id) => http.delete(`/admin/categories/${id}`),
    orders: () => http.get("/admin/orders").then((r) => r.data),
    updateOrderStatus: (id, status) => http.put(`/admin/orders/${id}/status`, { status }).then((r) => r.data),
    users: () => http.get("/admin/users").then((r) => r.data)
};
