"use client";

import Image from "next/image";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import useSWR from "swr";
import { PageShell } from "@/components/PageShell";
import { ApiError, api, getToken, money } from "@/lib/api";
import { displayProductName, displaySkuName } from "@/lib/i18n";
import type { Order } from "@/lib/types";

const orderStatusLabels: Record<Order["status"], string> = {
  PENDING_PAYMENT: "待支付",
  PAID: "已支付",
  CANCELLED: "已取消",
  SHIPPED: "已发货",
  COMPLETED: "已完成"
};

const statusStyles: Record<Order["status"], string> = {
  PENDING_PAYMENT: "bg-orange-50 text-orange-700",
  PAID: "bg-green-50 text-green-700",
  CANCELLED: "bg-red-50 text-red-700",
  SHIPPED: "bg-blue-50 text-blue-700",
  COMPLETED: "bg-emerald-50 text-emerald-700"
};

export default function OrdersPage() {
  const router = useRouter();
  const [isReady, setIsReady] = useState(false);
  const [hasToken, setHasToken] = useState(false);
  const [notice, setNotice] = useState("");
  const [busyOrderId, setBusyOrderId] = useState<number | null>(null);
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
    setBusyOrderId(id);
    setNotice("");
    try {
      await api.pay(id);
      await mutate();
      setNotice("支付成功，订单已更新。");
    } catch (exception) {
      handleOrderError(exception, "支付失败");
    } finally {
      setBusyOrderId(null);
    }
  }

  async function cancelOrder(order: Order) {
    if (!window.confirm("确定要取消该订单吗？取消后库存将释放。")) return;
    setBusyOrderId(order.id);
    setNotice("");
    try {
      await api.cancelOrder(order.id);
      await mutate();
      setNotice("订单已取消，库存已释放。");
    } catch (exception) {
      handleOrderError(exception, "取消订单失败");
    } finally {
      setBusyOrderId(null);
    }
  }

  function handleOrderError(exception: unknown, fallback: string) {
    if (exception instanceof ApiError && exception.status === 401) {
      router.push("/login");
      return;
    }
    setNotice(exception instanceof Error ? exception.message : fallback);
  }

  return (
    <PageShell>
      <h1 className="mb-5 text-3xl font-black">我的订单</h1>
      {isReady && !hasToken ? (
        <div className="rounded-lg border border-neutral-200 bg-white p-6">
          <p className="text-neutral-600">请先登录后查看订单。</p>
          <Link href="/login" className="mt-4 inline-flex rounded-full bg-neutral-900 px-5 py-2 font-semibold text-white">去登录</Link>
        </div>
      ) : null}
      {notice ? <p className={`mb-4 rounded-lg p-4 ${notice.includes("失败") ? "bg-red-50 text-red-700" : "bg-green-50 text-green-700"}`}>{notice}</p> : null}
      {error ? <p className="rounded-lg bg-red-50 p-4 text-red-700">{error.message ?? "订单加载失败。"}</p> : null}
      {isLoading ? <p className="rounded-lg border border-neutral-200 bg-white p-5 text-neutral-500">正在加载订单...</p> : null}
      {isReady && hasToken && !isLoading && !error && orders.length === 0 ? (
        <div className="rounded-lg border border-neutral-200 bg-white p-6">
          <p className="text-neutral-600">还没有订单。</p>
          <Link href="/products" className="mt-4 inline-flex rounded-full bg-orange-500 px-5 py-2 font-semibold text-white">去逛逛</Link>
        </div>
      ) : null}
      <div className="space-y-4">
        {orders.map((order) => (
          <section key={order.id} className="rounded-lg border border-neutral-200 bg-white p-5">
            <div className="flex flex-wrap items-center justify-between gap-3 border-b pb-4">
              <div>
                <strong>{order.orderNo}</strong>
                <p className="text-sm text-neutral-500">{new Date(order.createdAt).toLocaleString("zh-CN")}</p>
              </div>
              <span className={`rounded-full px-3 py-1 text-sm font-semibold ${statusStyles[order.status]}`}>
                {orderStatusLabels[order.status]}
              </span>
            </div>
            <div className="mt-4 space-y-3">
              {order.items.map((item) => (
                <div key={item.id} className="flex items-center gap-4">
                  <div className="relative h-16 w-16 overflow-hidden rounded-md bg-neutral-100">
                    <Image src={item.imageUrl} alt={displayProductName(item)} fill className="object-cover" />
                  </div>
                  <div className="flex-1">
                    <div className="font-semibold">{displayProductName(item)}</div>
                    <div className="text-sm text-neutral-500">{displaySkuName(item.skuName)} x {item.quantity}</div>
                  </div>
                  <strong>{money(item.subtotalCents)}</strong>
                </div>
              ))}
            </div>
            <div className="mt-5 flex flex-wrap items-center justify-between gap-3 border-t pt-4">
              <span>配送至 {order.shippingAddress}</span>
              <div className="flex flex-wrap items-center justify-end gap-3">
                <strong className="text-xl text-orange-600">{money(order.totalCents)}</strong>
                {order.status === "PENDING_PAYMENT" ? (
                  <>
                    <button
                      onClick={() => pay(order.id)}
                      disabled={busyOrderId === order.id}
                      className="rounded-full bg-orange-500 px-5 py-2 font-bold text-white disabled:cursor-not-allowed disabled:bg-neutral-300"
                    >
                      模拟支付
                    </button>
                    <button
                      onClick={() => cancelOrder(order)}
                      disabled={busyOrderId === order.id}
                      className="rounded-full border border-neutral-300 px-5 py-2 font-bold text-neutral-700 disabled:cursor-not-allowed disabled:text-neutral-400"
                    >
                      取消订单
                    </button>
                  </>
                ) : null}
              </div>
            </div>
          </section>
        ))}
      </div>
    </PageShell>
  );
}
