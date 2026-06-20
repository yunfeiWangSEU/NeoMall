<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { api, money } from "../api";
import type { Order, Product, User } from "../types";

const products = ref<Product[]>([]);
const orders = ref<Order[]>([]);
const users = ref<User[]>([]);
const revenue = computed(() => orders.value.filter((o) => o.status !== "CANCELLED").reduce((sum, order) => sum + order.totalCents, 0));

onMounted(async () => {
  const [productData, orderData, userData] = await Promise.all([api.products(), api.orders(), api.users()]);
  products.value = productData;
  orders.value = orderData;
  users.value = userData;
});
</script>

<template>
  <div>
    <h1>Dashboard</h1>
    <div class="stats">
      <div class="stat-card"><span>Products</span><strong>{{ products.length }}</strong></div>
      <div class="stat-card"><span>Orders</span><strong>{{ orders.length }}</strong></div>
      <div class="stat-card"><span>Users</span><strong>{{ users.length }}</strong></div>
      <div class="stat-card"><span>Revenue</span><strong>{{ money(revenue) }}</strong></div>
    </div>
  </div>
</template>

<style scoped>
h1 {
  margin-top: 0;
}
.stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}
.stat-card span {
  color: #6b7280;
}
.stat-card strong {
  display: block;
  margin-top: 12px;
  font-size: 28px;
}
</style>
