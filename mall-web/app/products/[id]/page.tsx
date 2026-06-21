"use client";

import Image from "next/image";
import { useParams, useRouter } from "next/navigation";
import { ShoppingCart } from "lucide-react";
import useSWR from "swr";
import { useEffect, useState } from "react";
import { PageShell } from "@/components/PageShell";
import { ApiError, api, money } from "@/lib/api";
import { displayCategoryName, displayProductDescription, displayProductName, displayProductSubtitle, displaySkuName } from "@/lib/i18n";

export default function ProductDetailPage() {
  const params = useParams<{ id: string }>();
  const router = useRouter();
  const { data: product, error } = useSWR(["product", params.id], () => api.product(params.id));
  const [skuId, setSkuId] = useState<number | null>(null);
  const [quantity, setQuantity] = useState(1);
  const [message, setMessage] = useState("");

  const activeSku = product?.skus.find((sku) => sku.id === (skuId ?? product.skus[0]?.id));
  const availableStock = Math.max(0, activeSku?.availableStock ?? 0);
  const canBuy = Boolean(activeSku && availableStock > 0);

  useEffect(() => {
    if (!activeSku) return;
    setQuantity((current) => clampQuantity(current, activeSku.availableStock));
  }, [activeSku?.id, activeSku?.availableStock]);

  function clampQuantity(value: number, maxStock = availableStock) {
    if (maxStock <= 0) return 1;
    const next = Number.isFinite(value) ? Math.floor(value) : 1;
    return Math.min(Math.max(next, 1), maxStock);
  }

  function updateQuantity(value: number) {
    setQuantity(clampQuantity(value));
    setMessage("");
  }

  async function addToCart(redirectToCart = false) {
    if (!product) return;
    const selectedSku = skuId ?? product.skus[0]?.id;
    if (!selectedSku) return;
    if (!canBuy) {
      setMessage("当前规格库存不足");
      return;
    }
    try {
      await api.addCart(selectedSku, clampQuantity(quantity));
      setMessage("已加入购物车");
      if (redirectToCart) router.push("/cart");
    } catch (exception) {
      if (exception instanceof ApiError && exception.status === 401) {
        router.push("/login");
        return;
      }
      setMessage(exception instanceof Error ? exception.message : "加入购物车失败");
    }
  }

  if (error) return <PageShell><p className="rounded-lg bg-red-50 p-4 text-red-700">{error.message}</p></PageShell>;
  if (!product) return <PageShell><p>正在加载商品...</p></PageShell>;

  return (
    <PageShell>
      <div className="grid gap-8 rounded-lg bg-white p-6 shadow-sm lg:grid-cols-[460px_1fr]">
        <div className="relative aspect-square overflow-hidden rounded-lg bg-neutral-100">
          <Image src={product.coverUrl} alt={displayProductName(product)} fill className="object-cover" />
        </div>
        <div>
          <p className="text-sm font-semibold text-orange-600">{displayCategoryName(product.category)}</p>
          <h1 className="mt-2 text-4xl font-black">{displayProductName(product)}</h1>
          <p className="mt-3 text-neutral-500">{displayProductSubtitle(product)}</p>
          <div className="mt-6 rounded-lg bg-orange-50 p-5">
            <span className="text-sm text-neutral-500">NeoMall 售价</span>
            <div className="text-4xl font-black text-orange-600">{money(activeSku?.priceCents ?? product.minPriceCents)}</div>
          </div>
          <div className="mt-6">
            <div className="mb-2 text-sm font-semibold">选择规格</div>
            <div className="flex flex-wrap gap-2">
              {product.skus.map((sku) => (
                <button
                  key={sku.id}
                  onClick={() => {
                    setSkuId(sku.id);
                    setMessage("");
                  }}
                  className={`rounded-full border px-4 py-2 ${activeSku?.id === sku.id ? "border-orange-500 bg-orange-50 text-orange-600" : ""}`}
                >
                  {displaySkuName(sku.skuName)} · 库存 {sku.availableStock}
                </button>
              ))}
            </div>
          </div>
          <div className="mt-6">
            <div className="mb-2 text-sm font-semibold">购买数量</div>
            <div className="inline-flex overflow-hidden rounded-full border border-neutral-200 bg-white">
              <button
                type="button"
                disabled={!canBuy || quantity <= 1}
                onClick={() => updateQuantity(quantity - 1)}
                className="h-11 w-11 text-lg font-bold text-neutral-700 disabled:cursor-not-allowed disabled:text-neutral-300"
              >
                -
              </button>
              <input
                aria-label="购买数量"
                type="number"
                min={1}
                max={availableStock || 1}
                value={quantity}
                disabled={!canBuy}
                onChange={(event) => updateQuantity(Number(event.target.value))}
                className="h-11 w-16 border-x border-neutral-200 text-center font-bold outline-none disabled:bg-neutral-50 disabled:text-neutral-400"
              />
              <button
                type="button"
                disabled={!canBuy || quantity >= availableStock}
                onClick={() => updateQuantity(quantity + 1)}
                className="h-11 w-11 text-lg font-bold text-neutral-700 disabled:cursor-not-allowed disabled:text-neutral-300"
              >
                +
              </button>
            </div>
            <span className="ml-3 text-sm text-neutral-500">可售库存 {availableStock}</span>
          </div>
          <div className="mt-8 flex flex-wrap gap-3">
            <button
              onClick={() => addToCart(false)}
              disabled={!canBuy}
              className="flex items-center gap-2 rounded-full bg-orange-500 px-6 py-3 font-bold text-white disabled:cursor-not-allowed disabled:bg-neutral-300"
            >
              <ShoppingCart size={18} /> {canBuy ? "加入购物车" : "库存不足"}
            </button>
            <button
              onClick={() => addToCart(true)}
              disabled={!canBuy}
              className="rounded-full border px-6 py-3 font-bold disabled:cursor-not-allowed disabled:text-neutral-400"
            >
              去结算
            </button>
          </div>
          {message ? <p className={`mt-3 text-sm font-semibold ${message.includes("失败") || message.includes("不足") ? "text-red-700" : "text-green-700"}`}>{message}</p> : null}
          <div className="mt-8 border-t pt-6 leading-7 text-neutral-700">{displayProductDescription(product)}</div>
        </div>
      </div>
    </PageShell>
  );
}
