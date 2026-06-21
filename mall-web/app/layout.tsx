import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "NeoMall",
  description: "NeoMall 是覆盖前台商城、购物车、结算、订单支付与后台运营的完整电商项目展示。"
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="zh-CN">
      <body>{children}</body>
    </html>
  );
}

