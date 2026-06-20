"use client";

import Image from "next/image";
import Link from "next/link";
import { useEffect, useState } from "react";
import useSWR from "swr";
import { PageShell } from "@/components/PageShell";
import { api, getToken, money } from "@/lib/api";

export default function OrdersPage() {
  const [isReady, setIsReady] = useState(false);
  const [hasToken, setHasToken] = useState(false);
  const { data: orders = [], mutate, error, isLoading } = useSWR(
    isReady && hasToken ? "orders" : null,
    api.orders,
    { shouldRetryOnError: false }
  );

  useEffect(() => {
    setHasToken(Boolean(getToken()));
    setIsReady(true);
  }, []);

  async function pay(id: number) {
    await api.pay(id);
    mutate();
  }

  return (
    <PageShell>
      <h1 className="mb-5 text-3xl font-black">My orders</h1>
      {isReady && !hasToken ? (
        <div className="rounded-lg border border-neutral-200 bg-white p-6">
          <p className="text-neutral-600">Please login first to view your orders.</p>
          <Link href="/login" className="mt-4 inline-flex rounded-full bg-neutral-900 px-5 py-2 font-semibold text-white">Login</Link>
        </div>
      ) : null}
      {error ? <p className="rounded-lg bg-red-50 p-4 text-red-700">{error.message ?? "Failed to load orders."}</p> : null}
      {isLoading ? <p className="rounded-lg border border-neutral-200 bg-white p-5 text-neutral-500">Loading orders...</p> : null}
      {isReady && hasToken && !isLoading && !error && orders.length === 0 ? (
        <div className="rounded-lg border border-neutral-200 bg-white p-6">
          <p className="text-neutral-600">No orders yet.</p>
          <Link href="/products" className="mt-4 inline-flex rounded-full bg-orange-500 px-5 py-2 font-semibold text-white">Browse products</Link>
        </div>
      ) : null}
      <div className="space-y-4">
        {orders.map((order) => (
          <section key={order.id} className="rounded-lg border border-neutral-200 bg-white p-5">
            <div className="flex flex-wrap items-center justify-between gap-3 border-b pb-4">
              <div>
                <strong>{order.orderNo}</strong>
                <p className="text-sm text-neutral-500">{new Date(order.createdAt).toLocaleString()}</p>
              </div>
              <span className="rounded-full bg-neutral-100 px-3 py-1 text-sm font-semibold">{order.status}</span>
            </div>
            <div className="mt-4 space-y-3">
              {order.items.map((item) => (
                <div key={item.id} className="flex items-center gap-4">
                  <div className="relative h-16 w-16 overflow-hidden rounded-md bg-neutral-100">
                    <Image src={item.imageUrl} alt={item.productName} fill className="object-cover" />
                  </div>
                  <div className="flex-1">
                    <div className="font-semibold">{item.productName}</div>
                    <div className="text-sm text-neutral-500">{item.skuName} x {item.quantity}</div>
                  </div>
                  <strong>{money(item.subtotalCents)}</strong>
                </div>
              ))}
            </div>
            <div className="mt-5 flex items-center justify-between border-t pt-4">
              <span>Ship to {order.shippingAddress}</span>
              <div className="flex items-center gap-3">
                <strong className="text-xl text-orange-600">{money(order.totalCents)}</strong>
                {order.status === "PENDING_PAYMENT" ? <button onClick={() => pay(order.id)} className="rounded-full bg-orange-500 px-5 py-2 font-bold text-white">Simulate pay</button> : null}
              </div>
            </div>
          </section>
        ))}
      </div>
    </PageShell>
  );
}
