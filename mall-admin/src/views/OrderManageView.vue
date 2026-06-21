<script setup lang="ts">
import { onMounted, ref } from "vue";
import { api, money } from "../api";
import { displayOrderStatus, displayProductName, displaySkuName } from "../i18n";
import type { Order } from "../types";

const orders = ref<Order[]>([]);
const statuses: Order["status"][] = ["PENDING_PAYMENT", "PAID", "CANCELLED", "SHIPPED", "COMPLETED"];

async function load() {
  orders.value = await api.orders();
}

async function updateStatus(order: Order, status: Order["status"]) {
  await api.updateOrderStatus(order.id, status);
  await load();
}

function onStatusChange(order: Order, status: string) {
  updateStatus(order, status as Order["status"]);
}

onMounted(load);
</script>

<template>
  <section>
    <div class="page-head">
      <h1>订单管理</h1>
      <p>跟踪订单状态，模拟支付、发货和完成等运营动作。</p>
    </div>
    <el-table :data="orders" border>
      <el-table-column prop="orderNo" label="订单号" width="190" />
      <el-table-column label="客户信息" width="180">
        <template #default="{ row }">
          <strong>{{ row.shippingName }}</strong>
          <div>{{ row.shippingPhone }}</div>
        </template>
      </el-table-column>
      <el-table-column label="商品明细">
        <template #default="{ row }">
          <div v-for="item in row.items" :key="item.id">{{ displayProductName(item) }} - {{ displaySkuName(item.skuName) }} x {{ item.quantity }}</div>
        </template>
      </el-table-column>
      <el-table-column label="订单金额" width="120">
        <template #default="{ row }">{{ money(row.totalCents) }}</template>
      </el-table-column>
      <el-table-column label="订单状态" width="190">
        <template #default="{ row }">
          <el-select :model-value="row.status" @change="(status: string) => onStatusChange(row, status)">
            <el-option v-for="status in statuses" :key="status" :label="displayOrderStatus(status)" :value="status" />
          </el-select>
        </template>
      </el-table-column>
    </el-table>
  </section>
</template>

<style scoped>
h1 {
  margin: 0;
}
.page-head {
  margin-bottom: 16px;
}
.page-head p {
  margin: 8px 0 0;
  color: #6b7280;
}
</style>
