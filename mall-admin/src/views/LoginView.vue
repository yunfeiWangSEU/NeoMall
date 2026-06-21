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
      error.value = "需要管理员权限";
      return;
    }
    saveToken(auth);
    router.push("/");
  } catch (exception) {
    error.value = exception instanceof Error ? exception.message : "登录失败";
  }
}
</script>

<template>
  <main class="login-page">
    <el-card class="login-card">
      <h1>NeoMall 运营后台</h1>
      <p class="subtitle">管理商品、分类、订单和用户，验证完整电商后台流程。</p>
      <el-form label-position="top" @submit.prevent="login">
        <el-form-item label="邮箱">
          <el-input v-model="email" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="password" type="password" show-password />
        </el-form-item>
        <el-alert v-if="error" :title="error" type="error" :closable="false" />
        <el-button type="primary" class="submit" @click="login">登录后台</el-button>
      </el-form>
    </el-card>
  </main>
</template>

<style scoped>
.login-page {
  display: grid;
  min-height: 100vh;
  place-items: center;
  background: linear-gradient(135deg, #fff7ed 0%, #f5f7fb 45%, #e0f2fe 100%);
}
.login-card {
  width: min(420px, calc(100vw - 32px));
  border-radius: 8px;
}
h1 {
  margin: 0;
}
.subtitle {
  margin: 10px 0 24px;
  color: #6b7280;
  line-height: 1.7;
}
.submit {
  width: 100%;
  margin-top: 16px;
}
</style>

