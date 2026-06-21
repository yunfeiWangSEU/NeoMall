<script setup lang="ts">
import { Box, LayoutDashboard, ListTree, LogOut, Package, ReceiptText, Users } from "lucide-vue-next";
import { useRoute, useRouter } from "vue-router";
import { clearToken, hasToken } from "./api";

const route = useRoute();
const router = useRouter();

function logout() {
  clearToken();
  router.push("/login");
}
</script>

<template>
  <router-view v-if="route.path === '/login'" />
  <el-container v-else class="admin-shell">
    <el-aside width="232px" class="sidebar">
      <div class="brand"><Box :size="22" /> NeoMall 运营后台</div>
      <router-link class="nav-item" to="/"><LayoutDashboard :size="18" /> 工作台</router-link>
      <router-link class="nav-item" to="/products"><Package :size="18" /> 商品管理</router-link>
      <router-link class="nav-item" to="/categories"><ListTree :size="18" /> 分类管理</router-link>
      <router-link class="nav-item" to="/orders"><ReceiptText :size="18" /> 订单管理</router-link>
      <router-link class="nav-item" to="/users"><Users :size="18" /> 用户管理</router-link>
      <button v-if="hasToken()" class="logout" @click="logout"><LogOut :size="18" /> 退出登录</button>
    </el-aside>
    <el-container>
      <el-header class="topbar">NeoMall 全链路电商运营控制台</el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.admin-shell {
  min-height: 100vh;
}
.sidebar {
  background: linear-gradient(180deg, #111827 0%, #172033 100%);
  color: white;
  padding: 18px;
}
.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 24px;
  font-size: 18px;
  font-weight: 800;
}
.nav-item,
.logout {
  display: flex;
  width: 100%;
  align-items: center;
  gap: 10px;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: #d1d5db;
  cursor: pointer;
  margin-bottom: 6px;
  padding: 11px 12px;
  text-align: left;
}
.router-link-active,
.nav-item:hover,
.logout:hover {
  background: #ff6a00;
  color: white;
}
.topbar {
  display: flex;
  align-items: center;
  border-bottom: 1px solid #e5e7eb;
  background: rgba(255, 255, 255, 0.92);
  font-weight: 700;
  backdrop-filter: blur(10px);
}
</style>

