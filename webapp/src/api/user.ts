import { http } from "./http";

export type UserProfile = {
  id: string;
  username: string;
  email: string;
  fullName?: string;
  phone?: string;
  bio?: string;
  avatarUrl?: string;
  active: boolean;
  createdAt: string;
  updatedAt: string;
};

export type CreateUserProfile = {
  username: string;
  email: string;
  fullName?: string;
  phone?: string;
  bio?: string;
};

export type UpdateUserProfile = {
  fullName?: string;
  phone?: string;
  bio?: string;
  email?: string;
};

export const getPublicPing = () => http.get<{message:string}>("/users/public/ping").then(r=>r.data);
export async function getMe() {
  try {
    const r = await http.get<UserProfile>("/users/me");
    return r.data;                 // User exists
  } catch (e: any) {
    if (e?.response?.status === 404) return null; // No profile yet
    throw e;
  }
}
export const createProfile = (p: CreateUserProfile) => http.post<UserProfile>("/users", p).then(r=>r.data);
export const updateMe = (p: UpdateUserProfile) => http.put<UserProfile>("/users/me", p).then(r=>r.data);
export const uploadAvatar = (file: File) => {
  const form = new FormData(); form.append("file", file);
  return http.post<UserProfile>("/users/me/avatar", form, { headers: { "Content-Type": "multipart/form-data" } }).then(r=>r.data);
};

export type AdminUser = UserProfile;

export type Page<T> = {
  content: T[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
};

export const listUsers = (params?: { q?: string; page?: number; size?: number }) =>
  http.get<Page<UserProfile>>("/users/admin", { params: { q: params?.q ?? "", page: params?.page ?? 0, size: params?.size ?? 20 } })
      .then(r=>r.data);

//export const setUserActive = (id: string, active: boolean) =>
  //http.put<UserProfile>(`/users/admin/${id}`, { active }, {
    //headers: { "Content-Type": "application/json" }
  //}).then(r => r.data);
export const setUserActive = (id: string, active: boolean) =>
  http.put(`/users/admin/${id}`, { active });

export const deleteUserAdmin = (id: string) =>
  http.delete(`/users/admin/${id}`);

export const deactivateUser = (id: string) => {
  return http.put(`/users/admin/${id}`, { active: false });
};

