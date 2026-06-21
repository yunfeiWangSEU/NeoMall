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
  totalStock: number;
  availableStock: number;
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
  status: "ACTIVE" | "DISABLED";
  roles: string[];
  createdAt: string | null;
};

export type CreateUserRequest = {
  email: string;
  nickname: string;
  password: string;
  roles: string[];
  status: User["status"];
};

export type UpdateUserStatusRequest = {
  status: User["status"];
};

