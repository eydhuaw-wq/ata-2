"use client";

import { useEffect } from "react";
import { useAuthStore } from "@/stores/auth-store";

export function AuthBootstrap() {
  const restoreSession = useAuthStore((state) => state.restoreSession);
  useEffect(() => restoreSession(), [restoreSession]);
  return null;
}