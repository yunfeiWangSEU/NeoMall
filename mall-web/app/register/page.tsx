"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { FormEvent, useState } from "react";
import { api, saveAuth } from "@/lib/api";

export default function RegisterPage() {
  const router = useRouter();
  const [nickname, setNickname] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");

  async function submit(event: FormEvent) {
    event.preventDefault();
    try {
      const auth = await api.register(email, password, nickname);
      saveAuth(auth);
      router.push("/");
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : "注册失败");
    }
  }

  return (
    <main className="grid min-h-screen place-items-center bg-neutral-100 px-5">
      <form onSubmit={submit} className="w-full max-w-md rounded-lg bg-white p-8 shadow-sm">
        <Link href="/" className="text-2xl font-black text-orange-600">NeoMall</Link>
        <h1 className="mt-6 text-3xl font-black">创建账号</h1>
        <input value={nickname} onChange={(event) => setNickname(event.target.value)} className="mt-6 w-full rounded-md border px-4 py-3" placeholder="昵称" />
        <input value={email} onChange={(event) => setEmail(event.target.value)} className="mt-3 w-full rounded-md border px-4 py-3" placeholder="邮箱" />
        <input value={password} onChange={(event) => setPassword(event.target.value)} type="password" className="mt-3 w-full rounded-md border px-4 py-3" placeholder="密码，至少 8 位" />
        {error ? <p className="mt-3 text-sm text-red-600">{error}</p> : null}
        <button className="mt-6 w-full rounded-md bg-orange-500 px-4 py-3 font-bold text-white">注册</button>
      </form>
    </main>
  );
}

