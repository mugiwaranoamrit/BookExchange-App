import { http } from "./http";

export type ThreadSummary = {
  threadId: string;
  exchangeId: string;
  participants: string[];
  lastMessageSnippet?: string | null;
  lastMessageAt?: string | null;
  unreadCount: number;
};

export type ThreadResponse = {
  threadId: string;
  exchangeId: string;
  participants: string[];
};

export type Message = {
  id: string;
  threadId: string;
  senderUserId: string;
  content: string;
  createdAt: string;
};

export async function ensureThread(
  exchangeId: string,
  participants?: string[]
): Promise<ThreadResponse> {
  const body: any = { exchangeId: String(exchangeId) };
  if (participants && participants.length >= 2) body.participants = participants;
  const { data } = await http.post("/api/v1/threads", body);
  return data;
}

export async function listThreads(page = 0, size = 20) {
  const { data } = await http.get(`/api/v1/threads?page=${page}&size=${size}`);
  return data as {
    content: ThreadSummary[];
    page: number; size: number; totalElements: number; totalPages: number;
  };
}

export async function getThread(threadId: string) {
  const { data } = await http.get(`/api/v1/threads/${threadId}`);
  return data as ThreadResponse;
}

export async function listMessages(threadId: string, page = 0, size = 50) {
  const { data } = await http.get(`/api/v1/threads/${threadId}/messages`, {
    params: { page, size },
  });
  return data as {
    content: Message[];
    page: number; size: number; totalElements: number; totalPages: number;
  };
}

export async function sendMessage(threadId: string, content: string) {
  const { data } = await http.post(`/api/v1/threads/${threadId}/messages`, { content });
  return data as Message;
}

export async function markRead(threadId: string, upToTime?: string) {
  // send no body when undefined; controller treats null body as "now"
  await http.post(`/api/v1/threads/${threadId}/read`, upToTime ? { upToTime } : undefined);
}
