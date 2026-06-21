"use client";

import { Search, ShoppingCart, UserRound } from "lucide-react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { FormEvent, useEffect, useState } from "react";
import { clearAuth, getUser } from "@/lib/api";

export function Header() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const [q, setQ] = useState(searchParams.get("q") ?? "");
  const [isMounted, setIsMounted] = useState(false);
  const [user, setUser] = useState<ReturnType<typeof getUser>>(null);

  useEffect(() => {
    setIsMounted(true);
    setUser(getUser());
  }, []);

  function submit(event: FormEvent) {
    event.preventDefault();
    router.push(`/products?q=${encodeURIComponent(q)}`);
  }

  function logout() {
    clearAuth();
    setUser(null);
    router.push("/login");
  }

  return (
    <header className="sticky top-0 z-20 border-b border-neutral-200 bg-white/95 backdrop-blur">
      <div className="mx-auto flex max-w-7xl flex-wrap items-center gap-3 px-5 py-4 md:flex-nowrap md:gap-5">
        <Link href="/" className="shrink-0 text-2xl font-black text-orange-600">NeoMall</Link>
        <form onSubmit={submit} className="order-last flex w-[calc(100%-1rem)] min-w-0 overflow-hidden rounded-full border-2 border-orange-500 bg-white md:order-none md:w-auto md:flex-1">
          <input value={q} onChange={(event) => setQ(event.target.value)} className="min-w-0 flex-1 px-5 outline-none" placeholder="搜索商品、分类或关键词" />
          <button className="hidden shrink-0 items-center gap-2 bg-orange-500 px-5 py-2 font-semibold text-white sm:flex">
            <Search size={18} /> 搜索
          </button>
        </form>
        <Link href="/cart" className="flex shrink-0 items-center gap-2 text-sm font-semibold"><ShoppingCart size={18} /> <span className="hidden sm:inline">购物车</span></Link>
        <Link href="/orders" className="flex shrink-0 items-center gap-2 text-sm font-semibold"><UserRound size={18} /> <span className="hidden sm:inline">我的订单</span></Link>
        {isMounted && user ? (
          <button onClick={logout} className="shrink-0 rounded-full border px-4 py-2 text-sm">退出</button>
        ) : (
          <Link href="/login" className="shrink-0 rounded-full bg-neutral-900 px-4 py-2 text-sm font-semibold text-white">登录</Link>
        )}
      </div>
    </header>
  );
}
