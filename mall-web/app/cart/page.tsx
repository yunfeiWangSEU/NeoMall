"use client";

import Image from "next/image";
import Link from "next/link";
import useSWR from "swr";
import { PageShell } from "@/components/PageShell";
import { api, money } from "@/lib/api";
import { displayProductName, displaySkuName } from "@/lib/i18n";

export default function CartPage() {
  const { data: cart, mutate, error } = useSWR("cart", api.cart);

  async function update(id: number, payload: { quantity?: number; selected?: boolean }) {
    await api.updateCart(id, payload);
    mutate();
  }

  async function remove(id: number) {
    await api.deleteCart(id);
    mutate();
  }

  return (
    <PageShell>
      <div className="mb-5 flex items-end justify-between">
        <div>
          <h1 className="text-3xl font-black">购物车</h1>
          <p className="text-neutral-500">勾选商品后即可创建订单，库存与价格来自后端实时数据。</p>
        </div>
        <Link href="/checkout" className="rounded-full bg-orange-500 px-6 py-3 font-bold text-white">去结算</Link>
      </div>
      {error ? <p className="rounded-lg bg-red-50 p-4 text-red-700">请先登录后查看购物车。</p> : null}
      <div className="space-y-3">
        {cart?.items.map((item) => (
          <div key={item.id} className="grid gap-4 rounded-lg border border-neutral-200 bg-white p-4 md:grid-cols-[36px_96px_1fr_170px_120px] md:items-center">
            <input type="checkbox" checked={item.selected} onChange={(event) => update(item.id, { selected: event.target.checked })} className="h-5 w-5" />
            <div className="relative aspect-square overflow-hidden rounded-md bg-neutral-100">
              <Image src={item.imageUrl} alt={displayProductName(item)} fill className="object-cover" />
            </div>
            <div>
              <Link href={`/products/${item.productId}`} className="font-bold">{displayProductName(item)}</Link>
              <p className="text-sm text-neutral-500">{displaySkuName(item.skuName)}</p>
              <p className="text-sm text-orange-600">{money(item.unitPriceCents)}</p>
            </div>
            <div className="flex items-center gap-2">
              <button onClick={() => update(item.id, { quantity: Math.max(1, item.quantity - 1) })} className="h-9 w-9 rounded-md border">-</button>
              <span className="w-8 text-center font-semibold">{item.quantity}</span>
              <button onClick={() => update(item.id, { quantity: item.quantity + 1 })} className="h-9 w-9 rounded-md border">+</button>
            </div>
            <div className="flex items-center justify-between gap-4">
              <strong className="text-orange-600">{money(item.subtotalCents)}</strong>
              <button onClick={() => remove(item.id)} className="text-sm text-neutral-500">删除</button>
            </div>
          </div>
        ))}
      </div>
      <div className="sticky bottom-0 mt-6 flex items-center justify-between rounded-lg border border-neutral-200 bg-white p-5 shadow-lg">
        <span className="font-semibold">已选合计</span>
        <div className="flex items-center gap-5">
          <strong className="text-2xl text-orange-600">{money(cart?.selectedTotalCents ?? 0)}</strong>
          <Link href="/checkout" className="rounded-full bg-orange-500 px-6 py-3 font-bold text-white">创建订单</Link>
        </div>
      </div>
    </PageShell>
  );
}

