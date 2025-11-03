// src/api/trade.ts
import { http } from "./http";

export type TradeStatus = "PROPOSED" | "COUNTERED" | "ACCEPTED" | "CANCELLED" | "COMPLETED";

export type TradeResponse = {
  id: number;
  proposerId: string;
  responderId: string;
  status: TradeStatus;
  note?: string | null;
  offeredBookIds: number[];
  requestedBookIds: number[];
  createdAt?: string;
  updatedAt?: string;
  proposerUsername?: string;
  responderUsername?: string;
};

export type Page<T> = {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number; // current page index
  size: number;
};

// make note optional
export const proposeTrade = (
  offeredBookIds: number[],
  requestedBookIds: number[],
  note?: string
) =>
  http.post("/trades", { offeredBookIds, requestedBookIds, note }, { validateStatus: () => true })
      .then(res => {
        if (res.status >= 400) {
          const msg = (res.data as any)?.message || `HTTP ${res.status}`;
          const err: any = new Error(msg);
          (err.response as any) = res;
          throw err;
        }
        return res.data;
      });


export const counterTrade = (id: number, offeredBookIds: number[], requestedBookIds: number[], note: string) =>
  http.post<TradeResponse>(`/trades/${id}/counter`, { offeredBookIds, requestedBookIds, note }).then(r => r.data);

export const acceptTrade   = (id: number) => http.post<TradeResponse>(`/trades/${id}/accept`,   {}).then(r => r.data);
export const cancelTrade   = (id: number) => http.post<TradeResponse>(`/trades/${id}/cancel`,   {}).then(r => r.data);
export const completeTrade = (id: number) => http.post<TradeResponse>(`/trades/${id}/complete`, {}).then(r => r.data);

export const getTrade = (id: number) =>
  http.get<TradeResponse>(`/trades/${id}`).then(r => r.data);

export const getMyTrades = (statuses: TradeStatus[] | undefined, page = 0, size = 10) => {
  const qs = new URLSearchParams();
  qs.set("page", String(page));
  qs.set("size", String(size));
  (statuses ?? []).forEach(s => qs.append("status", s));
  return http.get<Page<TradeResponse>>(`/trades?${qs}`).then(r => r.data);
};

export type CreateTradeRequest = {
  requestedBookIds: number[];
  offeredBookIds: number[];
  note?: string;
};
