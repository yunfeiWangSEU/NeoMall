export type AuthResponse = {
  token: string;
  userId: number;
  email: string;
  nickname: string;
  roles: string[];
};

export type Category = {
  id: number;
  name: string;
  slug: string;
  sortOrder: number;
};

export type Product = {
  id: number;
  name: string;
  slug: string;
  subtitle: string;
  coverUrl: string;
  sales: number;
  status: "ACTIVE" | "INACTIVE";
  category: Category;
  minPriceCents: number;
};

export type ProductRequest = {
  categoryId: number;
  name: string;
  slug: string;
  subtitle: string;
  description: string;
  coverUrl: string;
  status: "ACTIVE" | "INACTIVE";
  skuName: string;
  priceCents: number;
  stock: number;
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
  items: Array<{ id: number; productName: string; skuName: string; quantity: number; subtotalCents: number }>;
};

export type User = {
  id: number;
  email: string;
  nickname: string;
  status: string;
  roles: string[];
  createdAt: string;
};

