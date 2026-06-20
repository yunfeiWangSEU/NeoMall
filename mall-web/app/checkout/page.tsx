"use client";

import { useRouter } from "next/navigation";
import { FormEvent, useState } from "react";
import useSWR from "swr";
import { PageShell } from "@/components/PageShell";
import { api, money } from "@/lib/api";

export default function CheckoutPage() {
  const router = useRouter();
  const { data: cart } = useSWR("cart", api.cart);
  const [shippingName, setShippingName] = useState("Mini Customer");
  const [shippingPhone, setShippingPhone] = useState("13800000000");
  const [shippingAddress, setShippingAddress] = useState("Hangzhou Mini Mall Road 88");
  const [error, setError] = useState("");

  async function submit(event: FormEvent) {
    event.preventDefault();
    try {
      const order = await api.createOrder({ shippingName, shippingPhone, shippingAddress });
      router.push(`/orders?created=${order.id}`);
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : "Create order failed");
    }
  }

  return (
    <PageShell>
      <form onSubmit={submit} className="grid gap-6 lg:grid-cols-[1fr_360px]">
        <section className="rounded-lg bg-white p-6">
          <h1 className="text-3xl font-black">Confirm order</h1>
          <div className="mt-6 grid gap-3">
            <input value={shippingName} onChange={(event) => setShippingName(event.target.value)} className="rounded-md border px-4 py-3" placeholder="Shipping name" />
            <input value={shippingPhone} onChange={(event) => setShippingPhone(event.target.value)} className="rounded-md border px-4 py-3" placeholder="Phone" />
            <textarea value={shippingAddress} onChange={(event) => setShippingAddress(event.target.value)} className="min-h-28 rounded-md border px-4 py-3" placeholder="Address" />
          </div>
          {error ? <p className="mt-3 rounded-md bg-red-50 p-3 text-red-700">{error}</p> : null}
        </section>
        <aside className="rounded-lg bg-white p-6">
          <h2 className="font-black">Selected items</h2>
          <div className="mt-4 space-y-3">
            {cart?.items.filter((item) => item.selected).map((item) => (
              <div key={item.id} className="flex justify-between gap-3 text-sm">
                <span>{item.productName} x {item.quantity}</span>
                <strong>{money(item.subtotalCents)}</strong>
              </div>
            ))}
          </div>
          <div className="mt-5 border-t pt-5">
            <div className="flex items-center justify-between">
              <span>Total</span>
              <strong className="text-2xl text-orange-600">{money(cart?.selectedTotalCents ?? 0)}</strong>
            </div>
            <button className="mt-5 w-full rounded-full bg-orange-500 px-6 py-3 font-bold text-white">Submit order</button>
          </div>
        </aside>
      </form>
    </PageShell>
  );
}

