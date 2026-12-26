import Link from "next/link";
import { ShieldX } from "lucide-react";
import { Button } from "@/components/ui/button";

export default function UnauthorizedPage() {
  return <main className="grid min-h-screen place-items-center px-6"><div className="max-w-md text-center"><div className="mx-auto mb-4 grid size-14 place-items-center rounded-2xl bg-red-50 text-red-600"><ShieldX /></div>  <h1 className="text-2xl font-bold">Truy cập bị hạn chế</h1><p className="mt-2 text-sm leading-6 text-muted">Tài khoản của bạn không có quyền truy cập khu vực này. Nếu đây là nhầm lẫn, vui lòng liên hệ quản trị viên hệ thống.</p>  <Button asChild className="mt-6"><Link href="/work-requests">Về yêu cầu công việc</Link></Button></div></main>;
}