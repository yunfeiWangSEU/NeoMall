<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { api } from "../api";
import { displayCategoryName } from "../i18n";
import type { Category } from "../types";

const categories = ref<Category[]>([]);
const dialogVisible = ref(false);
const editingId = ref<number | null>(null);
const form = reactive({ name: "", slug: "", sortOrder: 0 });

async function load() {
  categories.value = await api.categories();
}

function openCreate() {
  editingId.value = null;
  Object.assign(form, { name: "", slug: "", sortOrder: categories.value.length + 1 });
  dialogVisible.value = true;
}

function openEdit(category: Category) {
  editingId.value = category.id;
  Object.assign(form, { name: category.name, slug: category.slug, sortOrder: category.sortOrder });
  dialogVisible.value = true;
}

async function save() {
  editingId.value ? await api.updateCategory(editingId.value, form) : await api.createCategory(form);
  dialogVisible.value = false;
  await load();
}

async function remove(id: number) {
  await api.deleteCategory(id);
  await load();
}

onMounted(load);
</script>

<template>
  <section>
    <div class="page-head">
      <div>
        <h1>分类管理</h1>
        <p>维护前台“按分类选购”的入口顺序和展示名称。</p>
      </div>
      <el-button type="primary" @click="openCreate">新建分类</el-button>
    </div>
    <el-table :data="categories" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="分类名称">
        <template #default="{ row }">{{ displayCategoryName(row) }}</template>
      </el-table-column>
      <el-table-column prop="slug" label="分类标识" />
      <el-table-column prop="sortOrder" label="排序" width="100" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑分类' : '新建分类'" width="480px">
      <el-form label-position="top">
        <el-form-item label="分类名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="分类标识"><el-input v-model="form.slug" /></el-form-item>
        <el-form-item label="排序值"><el-input-number v-model="form.sortOrder" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<style scoped>
.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 16px;
  gap: 16px;
}
h1 {
  margin: 0;
}
.page-head p {
  margin: 8px 0 0;
  color: #6b7280;
}
</style>

