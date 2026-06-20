"use client";

import useSWR from "swr";
import Link from "next/link";
import { PageShell } from "@/components/PageShell";
import { ProductCard } from "@/components/ProductCard";
import { api } from "@/lib/api";

export default function HomePage() {
  const { data: categories = [] } = useSWR("categories", api.categories);
  const { data: products = [] } = useSWR("home-products", () => api.products("?sort=sales"));

  return (
    <PageShell>
      <section className="grid gap-5 lg:grid-cols-[240px_1fr]">
        <aside className="rounded-lg border border-neutral-200 bg-white p-4">
          <h2 className="mb-3 text-sm font-bold uppercase tracking-wide text-neutral-500">Categories</h2>
          <div className="grid gap-2">
            {categories.map((category) => (
              <Link key={category.id} href={`/products?categoryId=${category.id}`} className="rounded-md px-3 py-2 hover:bg-orange-50 hover:text-orange-600">
                {category.name}
              </Link>
            ))}
          </div>
        </aside>
        <div className="overflow-hidden rounded-lg bg-[linear-gradient(135deg,#ff6a00,#ff9d2f_45%,#111827)] px-8 py-10 text-white">
          <div className="max-w-2xl">
            <p className="text-sm font-semibold uppercase tracking-wide">Mini Mall launch week</p>
            <h1 className="mt-3 text-5xl font-black leading-tight">A compact marketplace with real commerce architecture.</h1>
            <p className="mt-4 text-lg text-orange-50">Browse curated products, add to cart, place orders, and manage everything through the admin console.</p>
            <Link href="/products" className="mt-8 inline-flex rounded-full bg-white px-6 py-3 font-bold text-orange-600">Shop now</Link>
          </div>
        </div>
      </section>

      <section className="mt-8">
        <div className="mb-4 flex items-end justify-between">
          <div>
            <h2 className="text-2xl font-black">Hot picks</h2>
            <p className="text-sm text-neutral-500">High-density product feed inspired by marketplace browsing.</p>
          </div>
          <Link href="/products" className="text-sm font-semibold text-orange-600">View all</Link>
        </div>
        <div className="grid grid-cols-2 gap-4 md:grid-cols-3 lg:grid-cols-4">
          {products.map((product) => <ProductCard key={product.id} product={product} />)}
        </div>
      </section>
    </PageShell>
  );
}

