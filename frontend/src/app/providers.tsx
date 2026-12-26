"use client";

import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { AuthBootstrap } from "@/components/auth/auth-bootstrap";
import { Toaster } from "sonner";

export function Providers({ children }: Readonly<{ children: React.ReactNode }>) {
  const [queryClient] = useState(() => new QueryClient({
    defaultOptions: {
      queries: { staleTime: 20_000, retry: 1, refetchOnWindowFocus: true },
      mutations: { retry: 0 },
    },
  }));
  useEffect(() => {
    const clearSessionData = () => queryClient.clear();
    window.addEventListener("auth:changed", clearSessionData);
    return () => window.removeEventListener("auth:changed", clearSessionData);
  }, [queryClient]);

  return (
    <QueryClientProvider client={queryClient}>
      <AuthBootstrap />
      {children}
      <Toaster richColors position="top-right" closeButton />
    </QueryClientProvider>
  );
}