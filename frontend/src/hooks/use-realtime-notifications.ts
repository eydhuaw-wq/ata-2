"use client";

import { Client } from "@stomp/stompjs";
import { useQueryClient } from "@tanstack/react-query";
import { useEffect } from "react";
import { useAuthStore } from "@/stores/auth-store";

export function useRealtimeNotifications() {
  const token = useAuthStore((state) => state.token);
  const queryClient = useQueryClient();
  const apiBaseUrl = process.env.NEXT_PUBLIC_API_URL;

  useEffect(() => {
    if (!token || !apiBaseUrl) return;
    const apiUrl = new URL(apiBaseUrl);
    apiUrl.protocol = apiUrl.protocol === "https:" ? "wss:" : "ws:";
    apiUrl.pathname = "/ws";
    apiUrl.search = "";

    const client = new Client({
      brokerURL: apiUrl.toString(),
      debug: () => undefined,
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      heartbeatIncoming: 10_000,
      heartbeatOutgoing: 10_000,
      onConnect: () => {
        client.subscribe("/user/queue/notifications", () => {
          void queryClient.invalidateQueries({ queryKey: ["notifications"] });
          void queryClient.invalidateQueries({ queryKey: ["notifications", "unread-count"] });
        });
      },
    });
    client.activate();
    return () => { void client.deactivate(); };
  }, [apiBaseUrl, queryClient, token]);
}