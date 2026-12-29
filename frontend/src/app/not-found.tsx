import Link from "next/link";
import { Button } from "@/components/ui/button";

export default function NotFoundPage() {
  return <main className="grid min-h-screen place-items-center px-6 text-center"><div><p className="text-sm font-bold uppercase tracking-widest text-brand-700">404</p><h1 className="mt-2 text-3xl font-bold">ページが見つかりません</h1><p className="mt-2 text-sm text-muted">お探しのページは存在しないか、移動されています。</p><Button asChild className="mt-6"><Link href="/work-requests">作業依頼へ戻る</Link></Button></div></main>;
}