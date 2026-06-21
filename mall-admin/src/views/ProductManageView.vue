<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessageBox } from "element-plus";
import { api, money } from "../api";
import { displayCategoryName, displayProductName, displayProductStatus, displayProductSubtitle } from "../i18n";
import type { Category, Product, ProductRequest } from "../types";

type ProductStatusFilter = Product["status"] | "";

const products = ref<Product[]>([]);
const categories = ref<Category[]>([]);
const dialogVisible = ref(false);
const editingId = ref<number | null>(null);
const currentPage = ref(1);
const pageSize = ref(10);
const pageSizeOptions = [10, 20, 50];
const filterForm = reactive<{ keyword: string; categoryId: number | ""; status: ProductStatusFilter }>({
  keyword: "",
  categoryId: "",
  status: ""
});
const appliedFilters = reactive<{ keyword: string; categoryId: number | ""; status: ProductStatusFilter }>({
  keyword: "",
  categoryId: "",
  status: ""
});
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

const filteredProducts = computed(() => {
  const keyword = appliedFilters.keyword.trim().toLowerCase();
  const isIdSearch = /^\d+$/.test(keyword);
  return products.value.filter((product) => {
    const matchesKeyword = !keyword || (isIdSearch
      ? product.id === Number(keyword)
      : [
          product.name,
          product.subtitle,
          displayProductName(product),
          displayProductSubtitle(product)
        ].some((text) => text.toLowerCase().includes(keyword)));
    const matchesCategory = !appliedFilters.categoryId || product.category.id === appliedFilters.categoryId;
    const matchesStatus = !appliedFilters.status || product.status === appliedFilters.status;
    return matchesKeyword && matchesCategory && matchesStatus;
  });
});

function stockText(product: Product) {
  if (typeof product.totalStock !== "number" || typeof product.availableStock !== "number") {
    return "接口未返回";
  }
  return "";
}

const pagedProducts = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  return filteredProducts.value.slice(start, start + pageSize.value);
});

async function load() {
  [products.value, categories.value] = await Promise.all([api.products(), api.categories()]);
  if (categories.value[0] && !form.categoryId) form.categoryId = categories.value[0].id;
  normalizePage();
}

function applyFilters() {
  appliedFilters.keyword = filterForm.keyword;
  appliedFilters.categoryId = filterForm.categoryId;
  appliedFilters.status = filterForm.status;
  currentPage.value = 1;
}

function resetFilters() {
  Object.assign(filterForm, { keyword: "", categoryId: "", status: "" });
  Object.assign(appliedFilters, { keyword: "", categoryId: "", status: "" });
  currentPage.value = 1;
}

function normalizePage() {
  const maxPage = Math.max(1, Math.ceil(filteredProducts.value.length / pageSize.value));
  if (currentPage.value > maxPage) currentPage.value = maxPage;
}

function onPageSizeChange(size: number) {
  pageSize.value = size;
  currentPage.value = 1;
}

function openCreate() {
  editingId.value = null;
  Object.assign(form, {
    categoryId: categories.value[0]?.id ?? 1,
    name: "",
    slug: "",
    subtitle: "",
    description: "",
    coverUrl: "/product-images/everyday-canvas-tote.jpg",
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

async function remove(product: Product) {
  try {
    await ElMessageBox.confirm(
      `确定要删除「${displayProductName(product)}」吗？删除后前台将不再展示该商品。`,
      "删除商品确认",
      {
        confirmButtonText: "删除",
        cancelButtonText: "取消",
        type: "warning",
        confirmButtonClass: "el-button--danger"
      }
    );
  } catch {
    return;
  }
  await api.deleteProduct(product.id);
  await load();
  normalizePage();
}

onMounted(load);
</script>

<template>
  <section>
    <div class="page-head">
      <div>
        <h1>商品管理</h1>
        <p>维护前台商品卡片、分类归属、价格和上下架状态。</p>
      </div>
      <el-button type="primary" @click="openCreate">新建商品</el-button>
    </div>

    <div class="filter-panel">
      <el-input
        v-model="filterForm.keyword"
        clearable
        placeholder="搜索商品名称 / 商品ID"
        class="filter-keyword"
        @keyup.enter="applyFilters"
      />
      <el-select v-model="filterForm.categoryId" placeholder="全部分类" clearable class="filter-select">
        <el-option label="全部分类" value="" />
        <el-option v-for="category in categories" :key="category.id" :label="displayCategoryName(category)" :value="category.id" />
      </el-select>
      <el-select v-model="filterForm.status" placeholder="全部状态" clearable class="filter-select">
        <el-option label="全部状态" value="" />
        <el-option label="上架中" value="ACTIVE" />
        <el-option label="已下架" value="INACTIVE" />
      </el-select>
      <el-button type="primary" @click="applyFilters">搜索</el-button>
      <el-button @click="resetFilters">重置</el-button>
    </div>

    <el-table :data="pagedProducts" border row-key="id" class="product-table">
      <el-table-column label="序号" width="76" align="center">
        <template #default="{ $index }">{{ (currentPage - 1) * pageSize + $index + 1 }}</template>
      </el-table-column>
      <el-table-column prop="id" label="商品ID" width="92" align="center" />
      <el-table-column label="商品" min-width="380">
        <template #default="{ row }">
          <div class="product-cell">
            <img :src="row.coverUrl" :alt="displayProductName(row)" />
            <div class="product-copy">
              <strong>{{ displayProductName(row) }}</strong>
              <p>{{ displayProductSubtitle(row) }}</p>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="分类" width="140">
        <template #default="{ row }">{{ displayCategoryName(row.category) }}</template>
      </el-table-column>
      <el-table-column label="价格" width="120">
        <template #default="{ row }">
          <strong class="price-text">{{ money(row.minPriceCents) }}</strong>
        </template>
      </el-table-column>
      <el-table-column label="库存" width="128">
        <template #default="{ row }">
          <span v-if="stockText(row)" class="stock-cell missing">{{ stockText(row) }}</span>
          <span v-else class="stock-cell" title="可售库存 / 总库存">
            <strong>{{ row.availableStock }}</strong>
            <span class="stock-separator">/</span>
            <span class="stock-total">{{ row.totalStock }}</span>
          </span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">{{ displayProductStatus(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty>
        <div class="empty-state">没有符合条件的商品</div>
      </template>
    </el-table>

    <div class="pagination-row">
      <span>共 {{ filteredProducts.length }} 个商品</span>
      <div class="pagination-controls">
        <el-select
          v-model="pageSize"
          class="page-size-select"
          placement="top-start"
          :teleported="false"
          popper-class="admin-page-size-popper"
          @change="onPageSizeChange"
        >
          <el-option v-for="size in pageSizeOptions" :key="size" :label="`${size}/page`" :value="size" />
        </el-select>
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="filteredProducts.length"
          layout="prev, pager, next"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑商品' : '新建商品'" width="720px">
      <el-form label-position="top">
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="商品名称"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="商品标识"><el-input v-model="form.slug" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="所属分类">
              <el-select v-model="form.categoryId" style="width: 100%">
                <el-option v-for="category in categories" :key="category.id" :label="displayCategoryName(category)" :value="category.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="上架中" value="ACTIVE" />
                <el-option label="已下架" value="INACTIVE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24"><el-form-item label="副标题"><el-input v-model="form.subtitle" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="详情描述"><el-input v-model="form.description" type="textarea" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="封面图片 URL"><el-input v-model="form.coverUrl" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="规格名称"><el-input v-model="form.skuName" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="价格（分）"><el-input-number v-model="form.priceCents" :min="1" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item></el-col>
        </el-row>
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
.filter-panel {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
  margin-bottom: 16px;
  padding: 16px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
}
.filter-keyword {
  width: min(320px, 100%);
}
.filter-select {
  width: 180px;
}
.product-table {
  width: 100%;
}
.product-cell {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
}
.product-cell img {
  width: 64px;
  height: 64px;
  flex: 0 0 64px;
  border-radius: 6px;
  object-fit: cover;
  background: #f3f4f6;
}
.product-copy {
  min-width: 0;
}
.product-copy strong {
  display: block;
  color: #111827;
}
.product-copy p {
  display: -webkit-box;
  margin: 6px 0 0;
  overflow: hidden;
  color: #6b7280;
  line-height: 1.5;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}
.price-text {
  display: block;
  color: #111827;
}
.stock-cell {
  display: inline-flex;
  align-items: baseline;
  gap: 6px;
  color: #4b5563;
  font-size: 13px;
  line-height: 1.4;
}
.stock-cell strong {
  color: #111827;
  font-size: 14px;
  font-weight: 800;
}
.stock-separator {
  color: #cbd5e1;
}
.stock-total {
  color: #9ca3af;
}
.stock-cell.missing {
  color: #dc2626;
}
.pagination-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 16px;
  margin-bottom: 72px;
  color: #6b7280;
  overflow: visible;
  position: relative;
  z-index: 2;
}
.pagination-controls {
  display: flex;
  align-items: center;
  gap: 12px;
  overflow: visible;
}
.page-size-select {
  width: 116px;
}
.pagination-controls :deep(.el-pagination),
.pagination-controls :deep(.el-select) {
  overflow: visible;
}
.pagination-controls :deep(.admin-page-size-popper) {
  z-index: 3000 !important;
}
.empty-state {
  padding: 24px 0;
  color: #9ca3af;
}
@media (max-width: 720px) {
  .page-head,
  .pagination-row {
    align-items: stretch;
    flex-direction: column;
  }
  .pagination-controls {
    align-items: stretch;
    flex-direction: column;
  }
  .page-size-select {
    width: 100%;
  }
  .filter-keyword,
  .filter-select {
    width: 100%;
  }
}
</style>
