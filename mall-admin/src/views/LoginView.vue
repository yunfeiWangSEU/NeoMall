<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import { api, saveToken } from "../api";

const router = useRouter();
const email = ref("admin@minimall.dev");
const password = ref("admin123");
const error = ref("");

async function login() {
  error.value = "";
  try {
    const auth = await api.login(email.value, password.value);
    if (!auth.roles.includes("ADMIN")) {
      error.value = "Admin role required";
      return;
    }
    saveToken(auth);
    router.push("/");
  } catch (exception) {
    error.value = exception instanceof Error ? exception.message : "Login failed";
  }
}
</script>

<template>
  <main class="login-page">
    <el-card class="login-card">
      <h1>Mini Mall Admin</h1>
      <el-form label-position="top" @submit.prevent="login">
        <el-form-item label="Email">
          <el-input v-model="email" />
        </el-form-item>
        <el-form-item label="Password">
          <el-input v-model="password" type="password" show-password />
        </el-form-item>
        <el-alert v-if="error" :title="error" type="error" :closable="false" />
        <el-button type="primary" class="submit" @click="login">Login</el-button>
      </el-form>
    </el-card>
  </main>
</template>

<style scoped>
.login-page {
  display: grid;
  min-height: 100vh;
  place-items: center;
  background: #f5f7fb;
}
.login-card {
  width: min(420px, calc(100vw - 32px));
}
h1 {
  margin: 0 0 24px;
}
.submit {
  width: 100%;
  margin-top: 16px;
}
</style>

