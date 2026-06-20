<script setup lang="ts">
import { onMounted, ref } from "vue";
import { api } from "../api";
import type { User } from "../types";

const users = ref<User[]>([]);

onMounted(async () => {
  users.value = await api.users();
});
</script>

<template>
  <section>
    <h1>Users</h1>
    <el-table :data="users" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="email" label="Email" />
      <el-table-column prop="nickname" label="Nickname" />
      <el-table-column prop="status" label="Status" width="120" />
      <el-table-column label="Roles" width="180">
        <template #default="{ row }">
          <el-tag v-for="role in row.roles" :key="role" style="margin-right: 6px">{{ role }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Created At" width="220">
        <template #default="{ row }">{{ new Date(row.createdAt).toLocaleString() }}</template>
      </el-table-column>
    </el-table>
  </section>
</template>

<style scoped>
h1 {
  margin-top: 0;
}
</style>

