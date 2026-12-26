import Link from "next/link";
import { Button } from "@/components/ui/button";

export default function NotFoundPage() {
  return <main className="grid min-h-screen place-items-center px-6 text-center"><div><p className="text-sm font-bold uppercase tracking-widest text-brand-700">404</p>  <h1 className="mt-2 text-3xl font-bold">Không tìm thấy trang</h1><p className="mt-2 text-sm text-muted">Trang bạn đang tìm không tồn tại hoặc đã được chuyển.</p>  <Button asChild className="mt-6"><Link href="/work-requests">Về yêu cầu công việc</Link></Button></div></main>;
}