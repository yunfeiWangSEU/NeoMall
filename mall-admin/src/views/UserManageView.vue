<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { api } from "../api";
import { displayRole, displayUserStatus } from "../i18n";
import type { CreateUserRequest, User } from "../types";
import type { FormInstance, FormRules } from "element-plus";

const users = ref<User[]>([]);
const dialogVisible = ref(false);
const formRef = ref<FormInstance>();
const form = reactive<CreateUserRequest>({
  email: "",
  nickname: "",
  password: "",
  roles: ["CUSTOMER"],
  status: "ACTIVE"
});

const rules: FormRules<CreateUserRequest> = {
  email: [
    { required: true, message: "请输入邮箱", trigger: "blur" },
    { type: "email", message: "邮箱格式不正确", trigger: "blur" }
  ],
  nickname: [{ required: true, message: "请输入昵称", trigger: "blur" }],
  password: [
    { required: true, message: "请输入初始密码", trigger: "blur" },
    { min: 6, message: "密码不少于 6 位", trigger: "blur" }
  ],
  roles: [{ type: "array", required: true, min: 1, message: "请至少选择一个角色", trigger: "change" }],
  status: [{ required: true, message: "请选择状态", trigger: "change" }]
};

async function load() {
  users.value = await api.users();
}

function openCreate() {
  Object.assign(form, {
    email: "",
    nickname: "",
    password: "",
    roles: ["CUSTOMER"],
    status: "ACTIVE"
  });
  dialogVisible.value = true;
  nextTick(() => formRef.value?.clearValidate());
}

function formatDate(value: string | null | undefined) {
  if (!value) return "-";
  const date = new Date(value);
  return Number.isNaN(date.getTime()) || date.getTime() === 0 ? "-" : date.toLocaleString("zh-CN");
}

function errorMessage(error: unknown) {
  if (typeof error === "object" && error && "response" in error) {
    const response = (error as { response?: { data?: { message?: string } } }).response;
    return response?.data?.message ?? "新增人员失败";
  }
  return error instanceof Error ? error.message : "新增人员失败";
}

async function submit() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) return;
  try {
    await api.createUser({
      email: form.email.trim(),
      nickname: form.nickname.trim(),
      password: form.password,
      roles: form.roles,
      status: form.status
    });
    dialogVisible.value = false;
    await load();
    ElMessage.success("人员创建成功");
  } catch (error) {
    ElMessage.error(errorMessage(error));
  }
}

onMounted(load);
</script>

<template>
  <section>
    <div class="page-head">
      <div>
        <h1>用户管理</h1>
        <p>查看前台客户与后台管理员账号，验证认证与权限模型。</p>
      </div>
      <el-button type="primary" @click="openCreate">新增人员</el-button>
    </div>

    <el-table :data="users" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="email" label="邮箱" min-width="220" />
      <el-table-column prop="nickname" label="昵称" min-width="140" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">{{ displayUserStatus(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="角色" width="180">
        <template #default="{ row }">
          <el-tag v-for="role in row.roles" :key="role" style="margin-right: 6px">{{ displayRole(role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="220">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="新增人员" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="例如 user@example.com" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="初始密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="不少于 6 位" />
        </el-form-item>
        <el-form-item label="角色" prop="roles">
          <el-checkbox-group v-model="form.roles">
            <el-checkbox label="CUSTOMER">客户</el-checkbox>
            <el-checkbox label="ADMIN">管理员</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio-button label="ACTIVE">正常</el-radio-button>
            <el-radio-button label="DISABLED">禁用</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">创建</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<style scoped>
h1 {
  margin: 0;
}
.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}
.page-head p {
  margin: 8px 0 0;
  color: #6b7280;
}
@media (max-width: 720px) {
  .page-head {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
