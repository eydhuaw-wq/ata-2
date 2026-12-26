import { getData } from "@/lib/api/client";
import type { User } from "@/types/api";

export const staffApi = {
  list: () => getData<User[]>("/staff"),
};
