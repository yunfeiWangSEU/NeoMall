"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { FormEvent, useState } from "react";
import { api, saveAuth } from "@/lib/api";

export default function LoginPage() {
  const router = useRouter();
  const [email, setEmail] = useState("customer@minimall.dev");
  const [password, setPassword] = useState("password123");
  const [error, setError] = useState("");

  async function submit(event: FormEvent) {
    event.preventDefault();
    try {
      const auth = await api.login(email, password);
      saveAuth(auth);
      router.push(auth.roles.includes("ADMIN") ? "/" : "/products");
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : "Login failed");
    }
  }

  return (
    <main className="grid min-h-screen place-items-center bg-neutral-100 px-5">
      <form onSubmit={submit} className="w-full max-w-md rounded-lg bg-white p-8 shadow-sm">
        <Link href="/" className="text-2xl font-black text-orange-600">Mini Mall</Link>
        <h1 className="mt-6 text-3xl font-black">Login</h1>
        <input value={email} onChange={(event) => setEmail(event.target.value)} className="mt-6 w-full rounded-md border px-4 py-3" placeholder="Email" />
        <input value={password} onChange={(event) => setPassword(event.target.value)} type="password" className="mt-3 w-full rounded-md border px-4 py-3" placeholder="Password" />
        {error ? <p className="mt-3 text-sm text-red-600">{error}</p> : null}
        <button className="mt-6 w-full rounded-md bg-orange-500 px-4 py-3 font-bold text-white">Login</button>
        <Link href="/register" className="mt-4 block text-center text-sm font-semibold text-orange-600">Create account</Link>
      </form>
    </main>
  );
}

