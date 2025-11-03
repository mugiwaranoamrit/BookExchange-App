import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { listUsers, setUserActive, deleteUserAdmin } from "../../api/user";

export default function AdminUsersPage() {
  const qc = useQueryClient();

  const q = useQuery({
    queryKey: ["admin-users"],
    queryFn: () => listUsers({ size: 100 }),
    staleTime: 10_000,
  });

  // Toggle active
  const toggle = useMutation({
    mutationFn: ({ id, active }: { id: string; active: boolean }) =>
      // IMPORTANT: backend expects { active } in the body
      setUserActive(id, active),
    onMutate: async (vars) => {
      await qc.cancelQueries({ queryKey: ["admin-users"] });
      const prev = qc.getQueryData<any>(["admin-users"]);
      qc.setQueryData(["admin-users"], (old: any) => {
        if (!old?.content) return old;
        return {
          ...old,
          content: old.content.map((u: any) =>
            u.id === vars.id ? { ...u, active: vars.active } : u
          ),
        };
      });
      return { prev };
    },
    onError: (_err, _vars, ctx) => {
      if (ctx?.prev) qc.setQueryData(["admin-users"], ctx.prev); // rollback
      alert("Failed to update user status.");
    },
    onSettled: () => {
      qc.invalidateQueries({ queryKey: ["admin-users"] });
    },
  });

  // Delete user
  const del = useMutation({
    mutationFn: (id: string) => deleteUserAdmin(id),
    onMutate: async (id) => {
      await qc.cancelQueries({ queryKey: ["admin-users"] });
      const prev = qc.getQueryData<any>(["admin-users"]);
      // remove
      qc.setQueryData(["admin-users"], (old: any) => {
        if (!old?.content) return old;
        return {
          ...old,
          content: old.content.filter((u: any) => u.id !== id),
        };
      });
      return { prev };
    },
    onError: (_err, _vars, ctx) => {
      if (ctx?.prev) qc.setQueryData(["admin-users"], ctx.prev); // rollback
      alert("Failed to delete user.");
    },
    onSettled: () => {
      qc.invalidateQueries({ queryKey: ["admin-users"] });
    },
  });

  const rows = q.data?.content ?? [];

  return (
    <div className="mt-4">
      <h2 className="text-lg font-semibold mb-2">Users</h2>

      <div className="overflow-auto rounded border">
        <table className="min-w-full text-sm">
          <thead className="bg-gray-50">
            <tr>
              <th className="text-left p-2">Username</th>
              <th className="text-left p-2">Email</th>
              <th className="text-left p-2">Active</th>
              <th className="text-left p-2">Actions</th>
            </tr>
          </thead>

          <tbody>
            {rows.map((u: any) => {
              const isToggling =
                toggle.isPending &&
                (toggle.variables as any)?.id === u.id;
              const isDeleting =
                del.isPending && del.variables === u.id;

              return (
                <tr key={u.id} className="border-t">
                  <td className="p-2">{u.username}</td>
                  <td className="p-2">{u.email}</td>
                  <td className="p-2">{String(u.active)}</td>
                  <td className="p-2 flex gap-2">
                    <button
                      className="px-2 py-1 rounded bg-gray-100 disabled:opacity-50"
                      disabled={isToggling || isDeleting}
                      onClick={() =>
                        toggle.mutate({ id: u.id, active: !u.active })
                      }
                    >
                      {u.active ? "Deactivate" : "Activate"}
                    </button>

                    <button
                      className="px-2 py-1 rounded bg-red-600 text-white disabled:opacity-50"
                      disabled={isToggling || isDeleting}
                      onClick={() => {
                        if (confirm(`Delete user "${u.username}"?`)) {
                          del.mutate(u.id);
                        }
                      }}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              );
            })}
            {rows.length === 0 && (
              <tr>
                <td colSpan={4} className="p-4 text-center text-gray-500">
                  {q.isLoading ? "Loading…" : "No users found."}
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
