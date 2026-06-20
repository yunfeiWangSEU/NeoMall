import { Suspense } from "react";
import { Header } from "./Header";

export function PageShell({ children }: { children: React.ReactNode }) {
  return (
    <>
      <Suspense>
        <Header />
      </Suspense>
      <main className="mx-auto max-w-7xl px-5 py-6">{children}</main>
    </>
  );
}

