<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import {
  AlertTriangle,
  ArrowRight,
  CheckCircle,
  ClipboardList,
  Clock,
  Info,
  ListChecks,
  Package,
  PlusCircle,
  ShieldCheck,
  Tag,
  UserCog,
  Users,
  Wallet,
  WalletCards
} from "lucide-vue-next";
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
const paidOrders = computed(() => orders.value.filter((order) => order.status === "PAID").length);
const adminUsers = computed(() => users.value.filter((user) => user.roles.includes("ADMIN")).length);
const totalOrders = computed(() => orders.value.length);

const recentOrders = computed(() => [...orders.value]
  .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
  .slice(0, 5));

const lowStockProducts = computed(() => [...products.value]
  .filter((product) => typeof product.availableStock === "number" || typeof product.totalStock === "number")
  .sort((a, b) => availableStock(a) - availableStock(b))
  .slice(0, 5));

const statusDistribution = computed(() => orderStatuses.map((status) => {
  const count = orders.value.filter((order) => order.status === status).length;
  const percent = totalOrders.value ? Math.round((count / totalOrders.value) * 1000) / 10 : 0;
  return { status, count, percent };
}));

const statCards = computed(() => [
  { label: "商品总数", value: products.value.length, meta: "实时统计", icon: Package, tone: "blue" },
  { label: "上架商品数", value: activeProducts.value, meta: "实时统计", icon: Tag, tone: "green" },
  { label: "订单总数", value: orders.value.length, meta: "实时统计", icon: ClipboardList, tone: "purple" },
  { label: "成交金额", value: money(revenue.value), meta: "实时统计", icon: Wallet, tone: "orange" },
  { label: "用户总数", value: users.value.length, meta: "实时统计", icon: Users, tone: "blue" },
  { label: "待支付订单数", value: pendingOrders.value, meta: "实时统计", icon: WalletCards, tone: "orange" },
  { label: "已支付订单数", value: paidOrders.value, meta: "实时统计", icon: CheckCircle, tone: "green" },
  { label: "管理员数量", value: adminUsers.value, meta: "实时统计", icon: ShieldCheck, tone: "purple" }
]);

const quickActions = [
  { title: "新建商品", subtitle: "发布新品到商城", to: "/products", icon: PlusCircle, tone: "blue" },
  { title: "查看订单", subtitle: "管理和处理订单", to: "/orders", icon: ListChecks, tone: "green" },
  { title: "管理用户", subtitle: "查看和管理用户", to: "/users", icon: UserCog, tone: "purple" },
  { title: "检查低库存", subtitle: "查看低库存商品", to: "/products", icon: AlertTriangle, tone: "orange" }
];

function availableStock(product: Product) {
  return typeof product.availableStock === "number" ? product.availableStock : product.totalStock;
}

function stockTotal(product: Product) {
  return typeof product.totalStock === "number" ? product.totalStock : availableStock(product);
}

function formatDate(value: string | null | undefined) {
  if (!value) return "-";
  const date = new Date(value);
  return Number.isNaN(date.getTime()) || date.getTime() === 0 ? "-" : date.toLocaleString("zh-CN");
}

function statusClass(status: Order["status"]) {
  return `order-status order-status-${status.toLowerCase().replace("_", "-")}`;
}

function statusBarClass(status: Order["status"]) {
  return `status-bar status-bar-${status.toLowerCase().replace("_", "-")}`;
}

function statusBarWidth(percent: number) {
  return percent === 0 ? "0%" : `${Math.max(4, percent)}%`;
}

onMounted(async () => {
  const [productData, orderData, userData] = await Promise.all([api.products(), api.orders(), api.users()]);
  products.value = productData;
  orders.value = orderData;
  users.value = userData;
});
</script>

<template>
  <div class="dashboard-page">
    <header class="dashboard-title">
      <h1>运营工作台</h1>
      <p>实时汇总商品、订单、用户和成交额，助力高效运营决策。</p>
    </header>

    <section class="kpi-grid" aria-label="运营核心指标">
      <article v-for="card in statCards" :key="card.label" class="kpi-card">
        <div>
          <span class="kpi-label">{{ card.label }}</span>
          <strong class="kpi-value">{{ card.value }}</strong>
          <span class="kpi-meta">{{ card.meta }}</span>
        </div>
        <div :class="['kpi-icon', `tone-${card.tone}`]">
          <component :is="card.icon" :size="24" />
        </div>
      </article>
    </section>

    <section class="dashboard-section middle-layout">
      <article class="dashboard-card recent-card">
        <div class="card-head">
          <div>
            <h2>最近订单</h2>
            <p>最新 5 条</p>
          </div>
          <router-link class="card-link" to="/orders">查看全部订单 <ArrowRight :size="14" /></router-link>
        </div>

        <el-table :data="recentOrders" class="dashboard-table">
          <el-table-column prop="orderNo" label="订单号" min-width="170" />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <span :class="statusClass(row.status)">{{ displayOrderStatus(row.status) }}</span>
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
      </article>

      <article class="dashboard-card status-card">
        <div class="card-head">
          <div>
            <h2>订单状态分布</h2>
            <p>按当前订单统计</p>
          </div>
        </div>

        <div class="status-list">
          <div v-for="item in statusDistribution" :key="item.status" class="status-row">
            <div class="status-row-head">
              <span>{{ displayOrderStatus(item.status) }}</span>
              <strong>{{ item.count }} <em>({{ item.percent }}%)</em></strong>
            </div>
            <div class="status-track">
              <div :class="statusBarClass(item.status)" :style="{ width: statusBarWidth(item.percent) }"></div>
            </div>
          </div>
        </div>
      </article>
    </section>

    <section class="dashboard-section bottom-layout">
      <article class="dashboard-card low-stock-card">
        <div class="card-head">
          <div>
            <h2>低库存商品</h2>
            <p>库存较低的 5 个商品</p>
          </div>
          <router-link class="card-link" to="/products">查看全部商品 <ArrowRight :size="14" /></router-link>
        </div>

        <div v-if="lowStockProducts.length" class="stock-table">
          <div class="stock-header">
            <span>商品名称</span>
            <span>分类</span>
            <span>库存</span>
          </div>
          <div v-for="product in lowStockProducts" :key="product.id" class="stock-row">
            <strong>{{ displayProductName(product) }}</strong>
            <span>{{ displayCategoryName(product.category) }}</span>
            <span class="stock-value">
              <b :class="{ warning: availableStock(product) <= 50 }">{{ availableStock(product) }}</b>
              <em>/ {{ stockTotal(product) }}</em>
            </span>
          </div>
        </div>
        <div v-else class="empty-state">暂无低库存商品</div>
      </article>

      <article class="dashboard-card quick-card">
        <div class="card-head">
          <div>
            <h2>快捷操作</h2>
            <p>常用后台入口</p>
          </div>
        </div>

        <div class="quick-grid">
          <router-link
            v-for="action in quickActions"
            :key="action.title"
            :to="action.to"
            class="quick-action"
          >
            <span :class="['quick-icon', `tone-${action.tone}`]">
              <component :is="action.icon" :size="22" />
            </span>
            <span class="quick-copy">
              <strong>{{ action.title }}</strong>
              <em>{{ action.subtitle }}</em>
            </span>
            <ArrowRight class="quick-arrow" :size="18" />
          </router-link>
        </div>

        <div class="ops-tip">
          <Info :size="16" />
          <span>建议定期检查低库存商品，及时补货，避免影响销售。</span>
        </div>
      </article>
    </section>
  </div>
</template>

<style scoped>
.dashboard-page {
  display: grid;
  gap: 20px;
}
.dashboard-title h1,
.card-head h2 {
  margin: 0;
  color: #111827;
}
.dashboard-title h1 {
  font-size: 30px;
  line-height: 1.2;
}
.dashboard-title p,
.card-head p {
  margin: 8px 0 0;
  color: #6b7280;
}
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 14px;
}
.kpi-card,
.dashboard-card {
  border: 1px solid #e7eaf0;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}
.kpi-card {
  display: flex;
  min-height: 116px;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 18px;
}
.kpi-label,
.kpi-meta {
  display: block;
  color: #6b7280;
  font-size: 13px;
}
.kpi-value {
  display: block;
  margin: 10px 0 8px;
  color: #111827;
  font-size: 26px;
  line-height: 1.1;
}
.kpi-icon,
.quick-icon {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  border-radius: 999px;
}
.kpi-icon {
  width: 54px;
  height: 54px;
}
.tone-blue {
  background: #eaf2ff;
  color: #2563eb;
}
.tone-green {
  background: #eaf8ee;
  color: #16a34a;
}
.tone-orange {
  background: #fff2e2;
  color: #ea580c;
}
.tone-purple {
  background: #f1ebff;
  color: #7c3aed;
}
.dashboard-section {
  display: grid;
  gap: 16px;
}
.middle-layout {
  grid-template-columns: minmax(0, 1.12fr) minmax(360px, 0.88fr);
}
.bottom-layout {
  grid-template-columns: minmax(0, 1.12fr) minmax(360px, 0.88fr);
}
.dashboard-card {
  padding: 18px;
}
.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 16px;
}
.card-head h2 {
  font-size: 18px;
}
.card-head p {
  font-size: 13px;
}
.card-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #2563eb;
  font-size: 13px;
  font-weight: 700;
  white-space: nowrap;
}
.dashboard-table {
  width: 100%;
}
.dashboard-table :deep(.el-table__header-wrapper th) {
  background: #f8fafc;
  color: #64748b;
  font-weight: 700;
}
.order-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 4px 10px;
  font-size: 12px;
  font-weight: 700;
}
.order-status-pending-payment {
  background: #fff7ed;
  color: #ea580c;
}
.order-status-paid,
.order-status-completed {
  background: #ecfdf3;
  color: #16a34a;
}
.order-status-shipped {
  background: #eff6ff;
  color: #2563eb;
}
.order-status-cancelled {
  background: #fef2f2;
  color: #dc2626;
}
.status-list {
  display: grid;
  gap: 18px;
}
.status-row {
  display: grid;
  gap: 9px;
}
.status-row-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #4b5563;
  font-size: 14px;
}
.status-row-head strong {
  color: #111827;
  font-size: 14px;
}
.status-row-head em {
  color: #64748b;
  font-style: normal;
  font-weight: 500;
}
.status-track {
  height: 8px;
  overflow: hidden;
  border-radius: 999px;
  background: #eef1f5;
}
.status-bar {
  height: 100%;
  border-radius: inherit;
  transition: width 0.2s ease;
}
.status-bar-pending-payment {
  background: #f59e0b;
}
.status-bar-paid,
.status-bar-completed {
  background: #22c55e;
}
.status-bar-cancelled {
  background: #ef4444;
}
.status-bar-shipped {
  background: #3b82f6;
}
.stock-table {
  display: grid;
  overflow: hidden;
  border: 1px solid #edf0f5;
  border-radius: 8px;
}
.stock-header,
.stock-row {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(120px, 0.7fr) 96px;
  align-items: center;
  gap: 12px;
}
.stock-header {
  background: #f8fafc;
  color: #64748b;
  font-size: 13px;
  font-weight: 700;
  padding: 11px 14px;
}
.stock-row {
  min-height: 50px;
  border-top: 1px solid #edf0f5;
  color: #4b5563;
  padding: 10px 14px;
}
.stock-row strong {
  overflow: hidden;
  color: #111827;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.stock-value {
  text-align: right;
}
.stock-value b {
  color: #111827;
}
.stock-value b.warning {
  color: #ef4444;
}
.stock-value em {
  color: #94a3b8;
  font-style: normal;
}
.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}
.quick-action {
  display: grid;
  grid-template-columns: 48px minmax(0, 1fr) 18px;
  align-items: center;
  gap: 12px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 14px;
  transition: border-color 0.18s ease, box-shadow 0.18s ease, transform 0.18s ease;
}
.quick-action:hover {
  border-color: #ffb066;
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.08);
  transform: translateY(-1px);
}
.quick-icon {
  width: 46px;
  height: 46px;
  border-radius: 8px;
}
.quick-copy {
  min-width: 0;
}
.quick-copy strong,
.quick-copy em {
  display: block;
}
.quick-copy strong {
  color: #111827;
  font-size: 14px;
}
.quick-copy em {
  margin-top: 4px;
  overflow: hidden;
  color: #6b7280;
  font-size: 12px;
  font-style: normal;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.quick-arrow {
  color: #94a3b8;
}
.ops-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 14px;
  border-radius: 8px;
  background: #f8fafc;
  color: #64748b;
  font-size: 13px;
  padding: 12px;
}
.ops-tip svg {
  color: #2563eb;
  flex: 0 0 auto;
}
.empty-state {
  display: grid;
  min-height: 120px;
  place-items: center;
  color: #9ca3af;
}
@media (max-width: 1180px) {
  .middle-layout,
  .bottom-layout {
    grid-template-columns: 1fr;
  }
}
@media (max-width: 720px) {
  .dashboard-title h1 {
    font-size: 24px;
  }
  .card-head {
    align-items: flex-start;
    flex-direction: column;
  }
  .quick-grid {
    grid-template-columns: 1fr;
  }
  .stock-header,
  .stock-row {
    grid-template-columns: minmax(0, 1fr) 84px;
  }
  .stock-header span:nth-child(2),
  .stock-row > span:nth-child(2) {
    display: none;
  }
}
</style>
