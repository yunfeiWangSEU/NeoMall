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
      <div className="mx-auto flex max-w-7xl items-center gap-5 px-5 py-4">
        <Link href="/" className="text-2xl font-black text-orange-600">Mini Mall</Link>
        <form onSubmit={submit} className="flex min-w-0 flex-1 overflow-hidden rounded-full border-2 border-orange-500 bg-white">
          <input value={q} onChange={(event) => setQ(event.target.value)} className="min-w-0 flex-1 px-5 outline-none" placeholder="Search products" />
          <button className="flex items-center gap-2 bg-orange-500 px-5 py-2 font-semibold text-white">
            <Search size={18} /> Search
          </button>
        </form>
        <Link href="/cart" className="flex items-center gap-2 text-sm font-semibold"><ShoppingCart size={18} /> Cart</Link>
        <Link href="/orders" className="flex items-center gap-2 text-sm font-semibold"><UserRound size={18} /> Orders</Link>
        {isMounted && user ? (
          <button onClick={logout} className="rounded-full border px-4 py-2 text-sm">Logout</button>
        ) : (
          <Link href="/login" className="rounded-full bg-neutral-900 px-4 py-2 text-sm font-semibold text-white">Login</Link>
        )}
      </div>
    </header>
  );
}
