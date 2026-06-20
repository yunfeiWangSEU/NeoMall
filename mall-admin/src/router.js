import { createRouter, createWebHistory } from "vue-router";
import { hasToken } from "./api";
import LoginView from "./views/LoginView.vue";
import DashboardView from "./views/DashboardView.vue";
import ProductManageView from "./views/ProductManageView.vue";
import CategoryManageView from "./views/CategoryManageView.vue";
import OrderManageView from "./views/OrderManageView.vue";
import UserManageView from "./views/UserManageView.vue";
export const router = createRouter({
    history: createWebHistory(),
    routes: [
        { path: "/login", component: LoginView },
        { path: "/", component: DashboardView },
        { path: "/products", component: ProductManageView },
        { path: "/categories", component: CategoryManageView },
        { path: "/orders", component: OrderManageView },
        { path: "/users", component: UserManageView }
    ]
});
router.beforeEach((to) => {
    if (to.path !== "/login" && !hasToken()) {
        return "/login";
    }
});
