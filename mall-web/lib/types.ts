export type Category = {
  id: number;
  name: string;
  slug: string;
  sortOrder: number;
};

export type ProductSummary = {
  id: number;
  name: string;
  slug: string;
  subtitle: string;
  coverUrl: string;
  sales: number;
  status: "ACTIVE" | "INACTIVE";
  category: Category;
  minPriceCents: number;
  totalStock?: number;
  availableStock?: number;
};

export type ProductDetail = ProductSummary & {
  description: string;
  images: string[];
  skus: Array<{
    id: number;
    skuName: string;
    priceCents: number;
    stock: number;
    availableStock: number;
  }>;
};

export type AuthResponse = {
  token: string;
  userId: number;
  email: string;
  nickname: string;
  roles: string[];
};

export type CartResponse = {
  selectedTotalCents: number;
  items: Array<{
    id: number;
    productId: number;
    skuId: number;
    productName: string;
    skuName: string;
    imageUrl: string;
    unitPriceCents: number;
    quantity: number;
    selected: boolean;
    subtotalCents: number;
    availableStock: number;
  }>;
};

export type Order = {
  id: number;
  orderNo: string;
  status: "PENDING_PAYMENT" | "PAID" | "CANCELLED" | "SHIPPED" | "COMPLETED";
  totalCents: number;
  shippingName: string;
  shippingPhone: string;
  shippingAddress: string;
  createdAt: string;
  items: Array<{
    id: number;
    productId: number;
    skuId: number;
    productName: string;
    skuName: string;
    imageUrl: string;
    unitPriceCents: number;
    quantity: number;
    subtotalCents: number;
  }>;
};

