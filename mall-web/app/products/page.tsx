"use client";

import useSWR from "swr";
import { useSearchParams, useRouter } from "next/navigation";
import { Suspense } from "react";
import { PageShell } from "@/components/PageShell";
import { ProductCard } from "@/components/ProductCard";
import { api } from "@/lib/api";

export default function ProductsPage() {
  return (
    <Suspense fallback={<PageShell><p>Loading products...</p></PageShell>}>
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
      <div className="mb-5 rounded-lg border border-neutral-200 bg-white p-4">
        <div className="grid gap-3 md:grid-cols-3">
          <select value={searchParams.get("categoryId") ?? ""} onChange={(event) => setParam("categoryId", event.target.value)} className="rounded-md border px-3 py-2">
            <option value="">All categories</option>
            {categories.map((category) => <option key={category.id} value={category.id}>{category.name}</option>)}
          </select>
          <select value={searchParams.get("sort") ?? "newest"} onChange={(event) => setParam("sort", event.target.value)} className="rounded-md border px-3 py-2">
            <option value="newest">Newest</option>
            <option value="sales">Best sales</option>
            <option value="price-asc">Price low to high</option>
            <option value="price-desc">Price high to low</option>
          </select>
          <button onClick={() => router.push("/products")} className="rounded-md border px-3 py-2 font-semibold">Reset filters</button>
        </div>
      </div>
      {error ? <p className="rounded-lg bg-red-50 p-4 text-red-700">{error.message}</p> : null}
      <div className="grid grid-cols-2 gap-4 md:grid-cols-3 lg:grid-cols-4">
        {products.map((product) => <ProductCard key={product.id} product={product} />)}
      </div>
    </PageShell>
  );
}
