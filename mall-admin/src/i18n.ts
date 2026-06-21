import type { Category, Order, Product, User } from "./types";

const categoryNames: Record<string, string> = {
  digital: "数码科技",
  home: "居家生活",
  fashion: "潮流穿搭",
  food: "美食礼盒"
};

const fallbackCategoryNames: Record<string, string> = {
  Digital: "数码科技",
  Home: "居家生活",
  Fashion: "潮流穿搭",
  Food: "美食礼盒"
};

const productNames: Record<string, string> = {
  "aurora-wireless-headphones": "极光无线降噪耳机",
  "cloud-cotton-sheet-set": "云感纯棉四件套",
  "everyday-canvas-tote": "日常帆布托特包",
  "roasted-nut-gift-box": "综合烘焙坚果礼盒"
};

const productNamesByName: Record<string, string> = {
  "Aurora Wireless Headphones": "极光无线降噪耳机",
  "Cloud Cotton Sheet Set": "云感纯棉四件套",
  "Everyday Canvas Tote": "日常帆布托特包",
  "Roasted Nut Gift Box": "综合烘焙坚果礼盒"
};

const productSubtitles: Record<string, string> = {
  "aurora-wireless-headphones": "低延迟降噪，通勤、学习和会议都轻松。",
  "cloud-cotton-sheet-set": "亲肤柔软的酒店级触感，让每天都更好睡。",
  "everyday-canvas-tote": "容量充足、耐用百搭，适合通勤与周末出行。",
  "roasted-nut-gift-box": "独立小包装，分享、送礼和办公室补给都体面。"
};

const skuNames: Record<string, string> = {
  Black: "黑色",
  Cream: "米白色",
  "Queen / White": "大号 / 白色",
  Natural: "原色",
  "12 Packs": "12 包装",
  Default: "默认规格"
};

const orderStatusLabels: Record<Order["status"], string> = {
  PENDING_PAYMENT: "待支付",
  PAID: "已支付",
  CANCELLED: "已取消",
  SHIPPED: "已发货",
  COMPLETED: "已完成"
};

const productStatusLabels: Record<Product["status"], string> = {
  ACTIVE: "上架中",
  INACTIVE: "已下架"
};

const roleLabels: Record<string, string> = {
  ADMIN: "管理员",
  CUSTOMER: "客户"
};

const userStatusLabels: Record<string, string> = {
  ACTIVE: "正常",
  DISABLED: "已禁用"
};

export function displayCategoryName(category?: Pick<Category, "slug" | "name"> | null) {
  if (!category) return "";
  return categoryNames[category.slug] ?? fallbackCategoryNames[category.name] ?? category.name;
}

export function displayProductName(product: Pick<Product, "slug" | "name"> | { productName: string; productSlug?: string }) {
  if ("productName" in product) return product.productSlug ? productNames[product.productSlug] ?? product.productName : productNamesByName[product.productName] ?? product.productName;
  return productNames[product.slug] ?? product.name;
}

export function displayProductSubtitle(product: Pick<Product, "slug" | "subtitle">) {
  return productSubtitles[product.slug] ?? product.subtitle;
}

export function displaySkuName(name: string) {
  return skuNames[name] ?? name;
}

export function displayOrderStatus(status: Order["status"]) {
  return orderStatusLabels[status] ?? status;
}

export function displayProductStatus(status: Product["status"]) {
  return productStatusLabels[status] ?? status;
}

export function displayRole(role: User["roles"][number]) {
  return roleLabels[role] ?? role;
}

export function displayUserStatus(status: User["status"]) {
  return userStatusLabels[status] ?? status;
}
