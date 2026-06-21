import Image from "next/image";
import Link from "next/link";
import { money } from "@/lib/api";
import { displayProductName, displayProductSubtitle } from "@/lib/i18n";
import type { ProductSummary } from "@/lib/types";

export function ProductCard({ product }: { product: ProductSummary }) {
  return (
    <Link href={`/products/${product.id}`} className="group overflow-hidden rounded-lg border border-neutral-200 bg-white shadow-sm transition hover:-translate-y-1 hover:shadow-lg">
      <div className="relative aspect-square overflow-hidden bg-neutral-100">
        <Image src={product.coverUrl} alt={displayProductName(product)} fill className="object-cover transition group-hover:scale-105" sizes="(max-width: 768px) 50vw, 25vw" />
      </div>
      <div className="space-y-2 p-4">
        <div className="line-clamp-1 font-semibold">{displayProductName(product)}</div>
        <div className="line-clamp-1 text-sm text-neutral-500">{displayProductSubtitle(product)}</div>
        <div className="flex items-center justify-between">
          <span className="text-xl font-black text-orange-600">{money(product.minPriceCents)}</span>
          <span className="text-xs text-neutral-500">已售 {product.sales}</span>
        </div>
      </div>
    </Link>
  );
}

