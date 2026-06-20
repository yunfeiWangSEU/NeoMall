<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { api } from "../api";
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
      <h1>Categories</h1>
      <el-button type="primary" @click="openCreate">New category</el-button>
    </div>
    <el-table :data="categories" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="Name" />
      <el-table-column prop="slug" label="Slug" />
      <el-table-column prop="sortOrder" label="Sort" width="100" />
      <el-table-column label="Actions" width="180">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">Edit</el-button>
          <el-button size="small" type="danger" @click="remove(row.id)">Delete</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="editingId ? 'Edit category' : 'New category'" width="480px">
      <el-form label-position="top">
        <el-form-item label="Name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="Slug"><el-input v-model="form.slug" /></el-form-item>
        <el-form-item label="Sort order"><el-input-number v-model="form.sortOrder" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="save">Save</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<style scoped>
.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
h1 {
  margin: 0;
}
</style>

