<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { api } from "../api";
import { displayRole, displayUserStatus } from "../i18n";
import type { AuthResponse, CreateUserRequest, User } from "../types";
import type { FormInstance, FormRules } from "element-plus";

const protectedAdminEmails = new Set(["admin@neomall.dev", "admin@minimall.dev"]);

const users = ref<User[]>([]);
const dialogVisible = ref(false);
const formRef = ref<FormInstance>();
const filters = reactive({
  keyword: "",
  role: "",
  status: ""
});
const form = reactive<CreateUserRequest>({
  email: "",
  nickname: "",
  password: "",
  roles: ["CUSTOMER"],
  status: "ACTIVE"
});

const currentAdmin = ref<AuthResponse | null>(readCurrentAdmin());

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

const activeAdminCount = computed(() =>
  users.value.filter((user) => isAdmin(user) && user.status === "ACTIVE").length
);

const filteredUsers = computed(() => {
  const keyword = filters.keyword.trim().toLowerCase();
  return users.value.filter((user) => {
    const matchesKeyword = !keyword
      || user.email.toLowerCase().includes(keyword)
      || user.nickname.toLowerCase().includes(keyword);
    const matchesRole = !filters.role || user.roles.includes(filters.role);
    const matchesStatus = !filters.status || user.status === filters.status;
    return matchesKeyword && matchesRole && matchesStatus;
  });
});

async function load() {
  users.value = await api.users();
  currentAdmin.value = readCurrentAdmin();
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

function resetFilters() {
  Object.assign(filters, {
    keyword: "",
    role: "",
    status: ""
  });
}

function formatDate(value: string | null | undefined) {
  if (!value) return "-";
  const date = new Date(value);
  return Number.isNaN(date.getTime()) || date.getTime() === 0 ? "-" : date.toLocaleString("zh-CN");
}

function errorMessage(error: unknown, fallback: string) {
  if (typeof error === "object" && error && "response" in error) {
    const response = (error as { response?: { data?: { message?: string } } }).response;
    return response?.data?.message ?? fallback;
  }
  return error instanceof Error ? error.message : fallback;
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
    ElMessage.error(errorMessage(error, "新增人员失败"));
  }
}

async function toggleStatus(user: User) {
  const nextStatus: User["status"] = user.status === "ACTIVE" ? "DISABLED" : "ACTIVE";
  const actionText = nextStatus === "ACTIVE" ? "启用" : "禁用";
  try {
    await ElMessageBox.confirm(
      `确认${actionText}账号「${user.email}」吗？`,
      `${actionText}账号`,
      {
        confirmButtonText: actionText,
        cancelButtonText: "取消",
        type: nextStatus === "ACTIVE" ? "info" : "warning"
      }
    );
    await api.updateUserStatus(user.id, { status: nextStatus });
    await load();
    ElMessage.success(`账号已${actionText}`);
  } catch (error) {
    if (error === "cancel" || error === "close") return;
    ElMessage.error(errorMessage(error, `${actionText}账号失败`));
  }
}

function operationDisabledReason(user: User) {
  if (user.status !== "ACTIVE") return "";
  if (isProtectedAdmin(user)) return "受保护默认管理员不能禁用";
  if (isAdmin(user) && isCurrentAdmin(user)) return "不能禁用当前登录管理员";
  if (isAdmin(user) && activeAdminCount.value <= 1) return "系统必须至少保留一个可用管理员";
  return "";
}

function isAdmin(user: User) {
  return user.roles.includes("ADMIN");
}

function isProtectedAdmin(user: User) {
  return isAdmin(user) && protectedAdminEmails.has(user.email.toLowerCase());
}

function isCurrentAdmin(user: User) {
  return currentAdmin.value?.userId === user.id || currentAdmin.value?.email?.toLowerCase() === user.email.toLowerCase();
}

function readCurrentAdmin() {
  try {
    const raw = localStorage.getItem("mini_mall_admin_user");
    return raw ? (JSON.parse(raw) as AuthResponse) : null;
  } catch {
    return null;
  }
}

onMounted(load);
</script>

<template>
  <section>
    <div class="page-head">
      <div>
        <h1>用户管理</h1>
        <p>管理前台客户与后台管理员账号，控制角色权限和账号状态。</p>
      </div>
      <el-button type="primary" @click="openCreate">新增人员</el-button>
    </div>

    <div class="filter-card">
      <el-input
        v-model="filters.keyword"
        clearable
        placeholder="搜索邮箱 / 昵称"
        class="filter-keyword"
      />
      <el-select v-model="filters.role" clearable placeholder="全部角色" class="filter-select">
        <el-option label="全部角色" value="" />
        <el-option label="客户" value="CUSTOMER" />
        <el-option label="管理员" value="ADMIN" />
      </el-select>
      <el-select v-model="filters.status" clearable placeholder="全部状态" class="filter-select">
        <el-option label="全部状态" value="" />
        <el-option label="正常" value="ACTIVE" />
        <el-option label="禁用" value="DISABLED" />
      </el-select>
      <el-button @click="resetFilters">重置</el-button>
    </div>

    <el-table :data="filteredUsers" border>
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
          <el-tag v-for="role in row.roles" :key="role" class="role-tag">{{ displayRole(role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="220">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-tooltip :disabled="!operationDisabledReason(row)" :content="operationDisabledReason(row)" placement="top">
            <span>
              <el-button
                size="small"
                :type="row.status === 'ACTIVE' ? 'warning' : 'success'"
                :disabled="Boolean(operationDisabledReason(row))"
                @click="toggleStatus(row)"
              >
                {{ row.status === "ACTIVE" ? "禁用" : "启用" }}
              </el-button>
            </span>
          </el-tooltip>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty description="暂无匹配用户" />
      </template>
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

.filter-card {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
  padding: 16px;
  margin-bottom: 16px;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  box-shadow: 0 8px 20px rgba(15, 23, 42, 0.04);
}

.filter-keyword {
  width: 280px;
}

.filter-select {
  width: 160px;
}

.role-tag {
  margin-right: 6px;
}

@media (max-width: 720px) {
  .page-head {
    align-items: stretch;
    flex-direction: column;
  }

  .filter-card,
  .filter-keyword,
  .filter-select {
    width: 100%;
  }
}
</style>
