<script setup lang="ts">
import { onMounted, ref } from "vue";
import { api, money } from "../api";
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
    <h1>Orders</h1>
    <el-table :data="orders" border>
      <el-table-column prop="orderNo" label="Order No" width="190" />
      <el-table-column label="Customer" width="180">
        <template #default="{ row }">
          <strong>{{ row.shippingName }}</strong>
          <div>{{ row.shippingPhone }}</div>
        </template>
      </el-table-column>
      <el-table-column label="Items">
        <template #default="{ row }">
          <div v-for="item in row.items" :key="item.id">{{ item.productName }} - {{ item.skuName }} x {{ item.quantity }}</div>
        </template>
      </el-table-column>
      <el-table-column label="Total" width="120">
        <template #default="{ row }">{{ money(row.totalCents) }}</template>
      </el-table-column>
      <el-table-column label="Status" width="190">
        <template #default="{ row }">
          <el-select :model-value="row.status" @change="(status: string) => onStatusChange(row, status)">
            <el-option v-for="status in statuses" :key="status" :label="status" :value="status" />
          </el-select>
        </template>
      </el-table-column>
    </el-table>
  </section>
</template>

<style scoped>
h1 {
  margin-top: 0;
}
</style>
