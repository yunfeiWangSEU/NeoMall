<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { api, money } from "../api";
import { displayCategoryName, displayOrderStatus, displayProductName } from "../i18n";
import type { Order, Product, User } from "../types";

const products = ref<Product[]>([]);
const orders = ref<Order[]>([]);
const users = ref<User[]>([]);

const orderStatuses: Order["status"][] = ["PENDING_PAYMENT", "PAID", "CANCELLED", "SHIPPED", "COMPLETED"];
const paidLikeStatuses: Order["status"][] = ["PAID", "SHIPPED", "COMPLETED"];

const revenue = computed(() => orders.value
  .filter((order) => paidLikeStatuses.includes(order.status))
  .reduce((sum, order) => sum + order.totalCents, 0));

const activeProducts = computed(() => products.value.filter((product) => product.status === "ACTIVE").length);
const pendingOrders = computed(() => orders.value.filter((order) => order.status === "PENDING_PAYMENT").length);
const paidOrders = computed(() => orders.value.filter((order) => paidLikeStatuses.includes(order.status)).length);
const adminUsers = computed(() => users.value.filter((user) => user.roles.includes("ADMIN")).length);
const maxStatusCount = computed(() => Math.max(1, ...statusDistribution.value.map((item) => item.count)));

const recentOrders = computed(() => [...orders.value]
  .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
  .slice(0, 5));

const lowStockProducts = computed(() => [...products.value]
  .filter((product) => typeof product.availableStock === "number" || typeof product.totalStock === "number")
  .sort((a, b) => stockValue(a) - stockValue(b))
  .slice(0, 5));

const statusDistribution = computed(() => orderStatuses.map((status) => ({
  status,
  count: orders.value.filter((order) => order.status === status).length
})));

const statCards = computed(() => [
  { label: "商品总数", value: products.value.length },
  { label: "上架商品数", value: activeProducts.value },
  { label: "订单总数", value: orders.value.length },
  { label: "成交金额", value: money(revenue.value) },
  { label: "用户总数", value: users.value.length },
  { label: "待支付订单数", value: pendingOrders.value },
  { label: "已支付订单数", value: paidOrders.value },
  { label: "管理员数量", value: adminUsers.value }
]);

function stockValue(product: Product) {
  return typeof product.availableStock === "number" ? product.availableStock : product.totalStock;
}

function formatDate(value: string | null | undefined) {
  if (!value) return "-";
  const date = new Date(value);
  return Number.isNaN(date.getTime()) || date.getTime() === 0 ? "-" : date.toLocaleString("zh-CN");
}

function statusBarWidth(count: number) {
  return `${Math.max(6, Math.round((count / maxStatusCount.value) * 100))}%`;
}

onMounted(async () => {
  const [productData, orderData, userData] = await Promise.all([api.products(), api.orders(), api.users()]);
  products.value = productData;
  orders.value = orderData;
  users.value = userData;
});
</script>

<template>
  <div>
    <div class="page-title">
      <h1>运营工作台</h1>
      <p>实时汇总商品、订单、用户和成交额，展示 NeoMall 的后台运营能力。</p>
    </div>

    <div class="stats">
      <div v-for="card in statCards" :key="card.label" class="stat-card dashboard-stat">
        <span>{{ card.label }}</span>
        <strong>{{ card.value }}</strong>
      </div>
    </div>

    <div class="dashboard-grid">
      <section class="panel recent-orders">
        <div class="panel-head">
          <h2>最近订单</h2>
          <span>最新 5 条</span>
        </div>
        <el-table :data="recentOrders" border>
          <el-table-column prop="orderNo" label="订单号" min-width="170" />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag>{{ displayOrderStatus(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="120">
            <template #default="{ row }">{{ money(row.totalCents) }}</template>
          </el-table-column>
          <el-table-column label="创建时间" width="190">
            <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
          </el-table-column>
          <template #empty>
            <div class="empty-state">暂无订单</div>
          </template>
        </el-table>
      </section>

      <section class="panel">
        <div class="panel-head">
          <h2>低库存商品</h2>
          <span>库存较低的 5 个</span>
        </div>
        <div v-if="lowStockProducts.length" class="stock-list">
          <div v-for="product in lowStockProducts" :key="product.id" class="stock-item">
            <div>
              <strong>{{ displayProductName(product) }}</strong>
              <p>{{ displayCategoryName(product.category) }}</p>
            </div>
            <span class="stock-pill">{{ stockValue(product) }}</span>
          </div>
        </div>
        <div v-else class="empty-state">暂无低库存商品</div>
      </section>

      <section class="panel status-panel">
        <div class="panel-head">
          <h2>订单状态分布</h2>
          <span>按当前订单统计</span>
        </div>
        <div class="status-list">
          <div v-for="item in statusDistribution" :key="item.status" class="status-row">
            <div class="status-line">
              <span>{{ displayOrderStatus(item.status) }}</span>
              <strong>{{ item.count }}</strong>
            </div>
            <div class="status-track">
              <div class="status-bar" :style="{ width: statusBarWidth(item.count) }"></div>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
h1,
h2 {
  margin: 0;
}
.page-title {
  margin-bottom: 18px;
}
.page-title p {
  margin: 8px 0 0;
  color: #6b7280;
}
.stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}
.dashboard-stat span {
  color: #6b7280;
}
.dashboard-stat strong {
  display: block;
  margin-top: 12px;
  color: #111827;
  font-size: 28px;
}
.dashboard-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(320px, 0.65fr);
  gap: 16px;
}
.panel {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  padding: 18px;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.05);
}
.recent-orders {
  grid-row: span 2;
}
.panel-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}
.panel-head h2 {
  color: #111827;
  font-size: 18px;
}
.panel-head span {
  color: #9ca3af;
  font-size: 13px;
}
.stock-list,
.status-list {
  display: grid;
  gap: 12px;
}
.stock-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  border: 1px solid #edf0f5;
  border-radius: 8px;
  background: #fafbfc;
}
.stock-item strong {
  color: #111827;
}
.stock-item p {
  margin: 6px 0 0;
  color: #6b7280;
  font-size: 13px;
}
.stock-pill {
  min-width: 58px;
  border-radius: 999px;
  background: #fff7ed;
  color: #c2410c;
  font-weight: 800;
  padding: 6px 10px;
  text-align: center;
}
.status-row {
  display: grid;
  gap: 8px;
}
.status-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #4b5563;
  font-size: 14px;
}
.status-line strong {
  color: #111827;
}
.status-track {
  height: 8px;
  overflow: hidden;
  border-radius: 999px;
  background: #f3f4f6;
}
.status-bar {
  height: 100%;
  border-radius: inherit;
  background: #ff6a00;
}
.empty-state {
  padding: 24px 0;
  color: #9ca3af;
  text-align: center;
}
@media (max-width: 1080px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }
  .recent-orders {
    grid-row: auto;
  }
}
</style>
