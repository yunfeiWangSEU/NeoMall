"use client";

import useSWR from "swr";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { ArrowRight, Armchair, Cookie, MonitorSmartphone, Shirt } from "lucide-react";
import { PageShell } from "@/components/PageShell";
import { ProductCard } from "@/components/ProductCard";
import { api, getToken, getUser } from "@/lib/api";
import { displayCategoryName } from "@/lib/i18n";
import type { Category } from "@/lib/types";

const categoryMeta = {
  digital: {
    icon: MonitorSmartphone,
    tone: "bg-sky-50 text-sky-700 ring-sky-100",
    label: "新品上架"
  },
  home: {
    icon: Armchair,
    tone: "bg-emerald-50 text-emerald-700 ring-emerald-100",
    label: "舒适日常"
  },
  fashion: {
    icon: Shirt,
    tone: "bg-rose-50 text-rose-700 ring-rose-100",
    label: "轻松搭配"
  },
  food: {
    icon: Cookie,
    tone: "bg-amber-50 text-amber-700 ring-amber-100",
    label: "精选好物"
  }
} satisfies Record<string, { icon: typeof MonitorSmartphone; tone: string; label: string }>;

function getCategoryMeta(category: Category) {
  return categoryMeta[category.slug as keyof typeof categoryMeta] ?? {
    icon: ArrowRight,
    tone: "bg-neutral-50 text-neutral-700 ring-neutral-100",
    label: "立即浏览"
  };
}

export default function HomePage() {
  const router = useRouter();
  const [isAuthorized, setIsAuthorized] = useState(false);
  const [authChecked, setAuthChecked] = useState(false);
  const { data: categories, isLoading: categoriesLoading } = useSWR(isAuthorized ? "categories" : null, api.categories);
  const { data: products = [] } = useSWR(isAuthorized ? "home-products" : null, () => api.products("?sort=sales"));
  const visibleCategories = categories ?? [];

  useEffect(() => {
    const hasSession = Boolean(getToken() && getUser());
    if (!hasSession) {
      router.replace("/login");
      return;
    }

    setIsAuthorized(true);
    setAuthChecked(true);
  }, [router]);

  if (!authChecked) {
    return (
      <main className="grid min-h-screen place-items-center bg-neutral-100 px-5 text-neutral-600">
        正在检查登录状态...
      </main>
    );
  }

  return (
    <PageShell>
      <section className="grid gap-5 lg:grid-cols-[240px_1fr]">
        <aside className="overflow-hidden rounded-lg border border-neutral-200 bg-white shadow-sm">
          <div className="border-b border-orange-100 bg-orange-50/80 px-4 py-4">
            <p className="text-xs font-bold uppercase tracking-wide text-orange-600">商品分类</p>
            <h2 className="mt-1 text-xl font-black text-neutral-950">按分类选购</h2>
          </div>
          <div className="grid gap-1 p-3">
            {categoriesLoading && visibleCategories.length === 0 ? (
              Array.from({ length: 4 }).map((_, index) => (
                <div key={index} className="flex min-h-16 items-center gap-3 rounded-md px-3 py-2">
                  <span className="h-10 w-10 rounded-md bg-neutral-100" />
                  <span className="flex-1">
                    <span className="block h-4 w-24 rounded bg-neutral-100" />
                    <span className="mt-2 block h-3 w-20 rounded bg-neutral-100" />
                  </span>
                </div>
              ))
            ) : null}
            {visibleCategories.map((category) => {
              const meta = getCategoryMeta(category);
              const Icon = meta.icon;

              return (
                <Link
                  key={category.id}
                  href={`/products?categoryId=${category.id}`}
                  className="group flex min-h-16 items-center gap-3 rounded-md px-3 py-2 transition hover:bg-neutral-50"
                >
                  <span className={`grid h-10 w-10 shrink-0 place-items-center rounded-md ring-1 ${meta.tone}`}>
                    <Icon className="h-5 w-5" aria-hidden="true" />
                  </span>
                  <span className="min-w-0 flex-1">
                    <span className="block font-bold text-neutral-950">{displayCategoryName(category)}</span>
                    <span className="mt-0.5 block text-xs text-neutral-500">{meta.label}</span>
                  </span>
                  <ArrowRight className="h-4 w-4 shrink-0 text-neutral-300 transition group-hover:translate-x-0.5 group-hover:text-orange-600" aria-hidden="true" />
                </Link>
              );
            })}
          </div>
          <div className="border-t border-neutral-100 px-4 py-3">
            <Link href="/products" className="inline-flex w-full items-center justify-center gap-2 rounded-md border border-orange-200 bg-orange-50 px-3 py-2 text-sm font-bold text-orange-700 transition hover:border-orange-600 hover:bg-orange-600 hover:text-white">
              查看全部商品
              <ArrowRight className="h-4 w-4" aria-hidden="true" />
            </Link>
          </div>
        </aside>
        <div className="overflow-hidden rounded-lg bg-[linear-gradient(135deg,#ff6a00,#ff9d2f_45%,#111827)] px-6 py-10 text-white sm:px-8">
          <div className="max-w-2xl">
            <p className="text-sm font-semibold uppercase tracking-wide">NeoMall 全链路电商项目</p>
            <h1 className="mt-3 break-words text-2xl font-black leading-tight sm:text-5xl">
              从商品浏览到后台运营，
              <br />
              打通完整电商闭环。
            </h1>
            <p className="mt-4 text-lg text-orange-50">覆盖登录认证、购物车、结算下单、模拟支付、库存结算与运营后台，不是静态商城页面，而是一套可运行的完整项目。</p>
            <div className="mt-6 flex flex-wrap gap-2 text-sm font-semibold">
              {["前台商城", "购物车与订单", "模拟支付", "运营后台"].map((item) => (
                <span key={item} className="rounded-full bg-white/15 px-3 py-1 text-white ring-1 ring-white/25">{item}</span>
              ))}
            </div>
            <Link href="/products" className="mt-8 inline-flex rounded-full bg-white px-6 py-3 font-bold text-orange-600">浏览商品</Link>
          </div>
        </div>
      </section>

      <section className="mt-8">
        <div className="mb-4 flex items-end justify-between">
          <div>
            <h2 className="text-2xl font-black">精选商品</h2>
            <p className="text-sm text-neutral-500">商品数据来自后端 API，支持浏览、下单与后台运营联动。</p>
          </div>
          <Link href="/products" className="text-sm font-semibold text-orange-600">查看全部</Link>
        </div>
        <div className="grid grid-cols-2 gap-4 md:grid-cols-3 lg:grid-cols-4">
          {products.map((product) => <ProductCard key={product.id} product={product} />)}
        </div>
      </section>
    </PageShell>
  );
}

