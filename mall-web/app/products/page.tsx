"use client";

import useSWR from "swr";
import { useSearchParams, useRouter } from "next/navigation";
import { Suspense } from "react";
import { PageShell } from "@/components/PageShell";
import { ProductCard } from "@/components/ProductCard";
import { api } from "@/lib/api";
import { displayCategoryName } from "@/lib/i18n";

export default function ProductsPage() {
  return (
    <Suspense fallback={<PageShell><p>正在加载商品...</p></PageShell>}>
      <ProductsContent />
    </Suspense>
  );
}

function ProductsContent() {
  const searchParams = useSearchParams();
  const router = useRouter();
  const params = `?${searchParams.toString()}`;
  const { data: categories = [] } = useSWR("categories", api.categories);
  const { data: products = [], error } = useSWR(["products", params], () => api.products(params));

  function setParam(key: string, value: string) {
    const next = new URLSearchParams(searchParams.toString());
    value ? next.set(key, value) : next.delete(key);
    router.push(`/products?${next.toString()}`);
  }

  return (
    <PageShell>
      <div className="mb-5 rounded-lg border border-neutral-200 bg-white p-4 shadow-sm">
        <div className="mb-4">
          <h1 className="text-2xl font-black text-neutral-950">商品中心</h1>
          <p className="mt-1 text-sm text-neutral-500">按分类、销量和价格筛选，模拟真实商城的浏览体验。</p>
        </div>
        <div className="grid gap-3 md:grid-cols-3">
          <select value={searchParams.get("categoryId") ?? ""} onChange={(event) => setParam("categoryId", event.target.value)} className="rounded-md border px-3 py-2">
            <option value="">全部分类</option>
            {categories.map((category) => <option key={category.id} value={category.id}>{displayCategoryName(category)}</option>)}
          </select>
          <select value={searchParams.get("sort") ?? "newest"} onChange={(event) => setParam("sort", event.target.value)} className="rounded-md border px-3 py-2">
            <option value="newest">最新上架</option>
            <option value="sales">销量优先</option>
            <option value="price-asc">价格从低到高</option>
            <option value="price-desc">价格从高到低</option>
          </select>
          <button onClick={() => router.push("/products")} className="rounded-md border px-3 py-2 font-semibold transition hover:border-orange-500 hover:text-orange-600">重置筛选</button>
        </div>
      </div>
      {error ? <p className="rounded-lg bg-red-50 p-4 text-red-700">{error.message}</p> : null}
      <div className="grid grid-cols-2 gap-4 md:grid-cols-3 lg:grid-cols-4">
        {products.map((product) => <ProductCard key={product.id} product={product} />)}
      </div>
    </PageShell>
  );
}
