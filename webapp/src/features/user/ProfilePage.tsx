import { useQuery, useQueryClient } from "@tanstack/react-query";
import { createProfile, getMe, updateMe, uploadAvatar, type UserProfile } from "../../api/user";
import Card from "../../components/Card";
import CreateProfileForm from "./CreateProfileForm";
import EditProfileForm from "./EditProfileForm";
import AvatarImg from "./AvatarImg";
import AvatarUploader from "./AvatarUploader";
import { useState } from "react";
import { stripMediaPrefix } from "./sanitize";
import { useAuthCtx } from "../../auth/AuthProvider";
import MyBooksPanel from "../books/MyBooksPanel";

export default function ProfilePage() {
  const qc = useQueryClient();
  const { username, email } = useAuthCtx();   // <— prefill from Keycloak
  const [error, setError] = useState<string>();

  // Swallow the 404 (new user without profile) so we don’t log a red error
  const me = useQuery({
    queryKey: ["me"],
    queryFn: async () => {
      try {
        return await getMe();
      } catch (e: any) {
        if (e?.response?.status === 404) return null;
        throw e;
      }
    },
    retry: false,
  });

  const reload = () => qc.invalidateQueries({ queryKey: ["me"] });

  // If your CreateProfileForm supports avatar file as 2nd arg, keep the signature.
  // Otherwise, ignore the avatar param and we’ll let users upload after creation.
  const onCreate = async (v: any, avatar?: File) => {
    setError(undefined);
    try {
      const payload = {
        username: stripMediaPrefix(v.username),
        email: stripMediaPrefix(v.email),
        fullName: stripMediaPrefix(v.fullName),
        phone: stripMediaPrefix(v.phone),
        bio: stripMediaPrefix(v.bio),
      };
      await createProfile(payload);
      if (avatar) {
        await uploadAvatar(avatar); // optional: only if your form passes a file
      }
      reload();
    } catch (e: any) {
      setError(e?.response?.data?.message ?? "Failed to create profile");
    }
  };

  const onUpdate = async (v: any) => {
    setError(undefined);
    try {
      await updateMe({
        email: stripMediaPrefix(v.email),
        fullName: stripMediaPrefix(v.fullName),
        phone: stripMediaPrefix(v.phone),
        bio: stripMediaPrefix(v.bio),
      });
      reload();
    } catch (e: any) {
      setError(e?.response?.data?.message ?? "Failed to update profile");
    }
  };

  const onAvatar = async (file: File) => {
    setError(undefined);
    try {
      await uploadAvatar(file);
      reload();
    } catch (e: any) {
      setError(e?.response?.data?.message ?? "Failed to upload avatar");
    }
  };

  if (me.isLoading || me.isPending) return <div className="p-6">Loading…</div>;

  // sanitize what we display
  const cleaned: UserProfile | undefined =
    me.data
      ? {
          ...(me.data as UserProfile),
          username: stripMediaPrefix((me.data as UserProfile).username),
          email: stripMediaPrefix((me.data as UserProfile).email),
          fullName: stripMediaPrefix((me.data as UserProfile).fullName),
          phone: stripMediaPrefix((me.data as UserProfile).phone),
          bio: stripMediaPrefix((me.data as UserProfile).bio),
        }
      : undefined;

  return (
    <div className="mx-auto max-w-5xl p-6 space-y-6">
      <h1 className="text-2xl font-semibold">Your Profile</h1>

      {error && (
        <div className="rounded bg-red-50 border border-red-200 text-red-700 p-3">
          {error}
        </div>
      )}

      {/* No profile yet */}
      {me.data === null ? (
        <Card>
          <h2 className="text-lg font-medium mb-4">Create your profile</h2>
          <CreateProfileForm
            defaults={{
              username: username ?? "",
              email: email ?? "",
            }}
            onSubmit={onCreate}
          />
        </Card>
      ) : (
        // Existing profile
        <>
          <Card>
            <div className="flex items-start gap-6">
              <AvatarImg url={cleaned?.avatarUrl} alt="avatar" />
              <div className="flex-1 space-y-2">
                <div>
                  <span className="font-medium">Username: </span>
                  {cleaned?.username || "-"}
                </div>
                <div>
                  <span className="font-medium">Email: </span>
                  {cleaned?.email || "-"}
                </div>
                <div>
                  <span className="font-medium">Full name: </span>
                  {cleaned?.fullName || "-"}
                </div>
                <div>
                  <span className="font-medium">Phone: </span>
                  {cleaned?.phone || "-"}
                </div>
                <div className="text-xs text-gray-500">ID: {cleaned?.id}</div>
                <AvatarUploader onPick={onAvatar} />
              </div>
            </div>
          </Card>

          <Card>
            <h2 className="text-lg font-medium mb-4">Edit profile</h2>
            <EditProfileForm profile={cleaned!} onSubmit={onUpdate} />
          </Card>

          <MyBooksPanel />
        </>
      )}
    </div>
  );
}
