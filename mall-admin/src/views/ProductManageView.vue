<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { api, money } from "../api";
import type { Category, Product, ProductRequest } from "../types";

const products = ref<Product[]>([]);
const categories = ref<Category[]>([]);
const dialogVisible = ref(false);
const editingId = ref<number | null>(null);
const form = reactive<ProductRequest>({
  categoryId: 1,
  name: "",
  slug: "",
  subtitle: "",
  description: "",
  coverUrl: "",
  status: "ACTIVE",
  skuName: "Default",
  priceCents: 9900,
  stock: 100
});

async function load() {
  [products.value, categories.value] = await Promise.all([api.products(), api.categories()]);
  if (categories.value[0] && !form.categoryId) form.categoryId = categories.value[0].id;
}

function openCreate() {
  editingId.value = null;
  Object.assign(form, {
    categoryId: categories.value[0]?.id ?? 1,
    name: "",
    slug: "",
    subtitle: "",
    description: "",
    coverUrl: "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80",
    status: "ACTIVE",
    skuName: "Default",
    priceCents: 9900,
    stock: 100
  });
  dialogVisible.value = true;
}

function openEdit(product: Product) {
  editingId.value = product.id;
  Object.assign(form, {
    categoryId: product.category.id,
    name: product.name,
    slug: product.slug,
    subtitle: product.subtitle,
    description: product.subtitle,
    coverUrl: product.coverUrl,
    status: product.status,
    skuName: "Default",
    priceCents: product.minPriceCents,
    stock: 100
  });
  dialogVisible.value = true;
}

async function save() {
  if (editingId.value) {
    await api.updateProduct(editingId.value, form);
  } else {
    await api.createProduct(form);
  }
  dialogVisible.value = false;
  await load();
}

async function remove(id: number) {
  await api.deleteProduct(id);
  await load();
}

onMounted(load);
</script>

<template>
  <section>
    <div class="page-head">
      <h1>Products</h1>
      <el-button type="primary" @click="openCreate">New product</el-button>
    </div>
    <el-table :data="products" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="Product">
        <template #default="{ row }">
          <div class="product-cell">
            <img :src="row.coverUrl" :alt="row.name" />
            <div>
              <strong>{{ row.name }}</strong>
              <p>{{ row.subtitle }}</p>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="Category" width="140">
        <template #default="{ row }">{{ row.category.name }}</template>
      </el-table-column>
      <el-table-column label="Price" width="120">
        <template #default="{ row }">{{ money(row.minPriceCents) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="Status" width="120" />
      <el-table-column label="Actions" width="190">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">Edit</el-button>
          <el-button size="small" type="danger" @click="remove(row.id)">Delete</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingId ? 'Edit product' : 'New product'" width="720px">
      <el-form label-position="top">
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="Name"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="Slug"><el-input v-model="form.slug" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="Category">
              <el-select v-model="form.categoryId" style="width: 100%">
                <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Status">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="ACTIVE" value="ACTIVE" />
                <el-option label="INACTIVE" value="INACTIVE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24"><el-form-item label="Subtitle"><el-input v-model="form.subtitle" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="Description"><el-input v-model="form.description" type="textarea" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="Cover URL"><el-input v-model="form.coverUrl" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="SKU"><el-input v-model="form.skuName" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="Price cents"><el-input-number v-model="form.priceCents" :min="1" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="Stock"><el-input-number v-model="form.stock" :min="0" /></el-form-item></el-col>
        </el-row>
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
.product-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}
.product-cell img {
  width: 54px;
  height: 54px;
  border-radius: 6px;
  object-fit: cover;
}
.product-cell p {
  margin: 4px 0 0;
  color: #6b7280;
}
</style>

