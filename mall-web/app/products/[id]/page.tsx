"use client";

import Image from "next/image";
import { useParams, useRouter } from "next/navigation";
import { ShoppingCart } from "lucide-react";
import useSWR from "swr";
import { useState } from "react";
import { PageShell } from "@/components/PageShell";
import { api, money } from "@/lib/api";

export default function ProductDetailPage() {
  const params = useParams<{ id: string }>();
  const router = useRouter();
  const { data: product, error } = useSWR(["product", params.id], () => api.product(params.id));
  const [skuId, setSkuId] = useState<number | null>(null);
  const [message, setMessage] = useState("");

  async function addToCart() {
    if (!product) return;
    const selectedSku = skuId ?? product.skus[0]?.id;
    if (!selectedSku) return;
    try {
      await api.addCart(selectedSku, 1);
      setMessage("Added to cart");
    } catch (exception) {
      router.push("/login");
    }
  }

  if (error) return <PageShell><p className="rounded-lg bg-red-50 p-4 text-red-700">{error.message}</p></PageShell>;
  if (!product) return <PageShell><p>Loading...</p></PageShell>;
  const activeSku = product.skus.find((sku) => sku.id === (skuId ?? product.skus[0]?.id));

  return (
    <PageShell>
      <div className="grid gap-8 rounded-lg bg-white p-6 shadow-sm lg:grid-cols-[460px_1fr]">
        <div className="relative aspect-square overflow-hidden rounded-lg bg-neutral-100">
          <Image src={product.coverUrl} alt={product.name} fill className="object-cover" />
        </div>
        <div>
          <p className="text-sm font-semibold text-orange-600">{product.category.name}</p>
          <h1 className="mt-2 text-4xl font-black">{product.name}</h1>
          <p className="mt-3 text-neutral-500">{product.subtitle}</p>
          <div className="mt-6 rounded-lg bg-orange-50 p-5">
            <span className="text-sm text-neutral-500">Mini Mall price</span>
            <div className="text-4xl font-black text-orange-600">{money(activeSku?.priceCents ?? product.minPriceCents)}</div>
          </div>
          <div className="mt-6">
            <div className="mb-2 text-sm font-semibold">Choose SKU</div>
            <div className="flex flex-wrap gap-2">
              {product.skus.map((sku) => (
                <button key={sku.id} onClick={() => setSkuId(sku.id)} className={`rounded-full border px-4 py-2 ${activeSku?.id === sku.id ? "border-orange-500 bg-orange-50 text-orange-600" : ""}`}>
                  {sku.skuName} · {sku.availableStock} left
                </button>
              ))}
            </div>
          </div>
          <div className="mt-8 flex gap-3">
            <button onClick={addToCart} className="flex items-center gap-2 rounded-full bg-orange-500 px-6 py-3 font-bold text-white"><ShoppingCart size={18} /> Add to cart</button>
            <button onClick={() => router.push("/cart")} className="rounded-full border px-6 py-3 font-bold">Go checkout</button>
          </div>
          {message ? <p className="mt-3 text-sm font-semibold text-green-700">{message}</p> : null}
          <div className="mt-8 border-t pt-6 leading-7 text-neutral-700">{product.description}</div>
        </div>
      </div>
    </PageShell>
  );
}

