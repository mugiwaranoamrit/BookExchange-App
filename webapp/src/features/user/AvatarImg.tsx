import { useEffect, useState } from "react";
import { http } from "../../api/http";

function FallbackAvatar() {
  return (
    <svg viewBox="0 0 96 96" className="h-24 w-24 rounded-full border bg-gray-100">
      <circle cx="48" cy="36" r="18" fill="#ddd"/>
      <rect x="18" y="58" width="60" height="26" rx="13" fill="#ddd"/>
    </svg>
  );
}

export default function AvatarImg({ url, alt }: { url?: string; alt?: string }) {
  const [src, setSrc] = useState<string>();
  const [err, setErr] = useState(false);

  useEffect(() => {
    let revoked: string | null = null;
    let active = true;

    async function load() {
      setErr(false);
      if (!url) { setSrc(undefined); return; }
      try {
        // Fetch via Axios so Authorization is included (secured /media/**)
        const res = await http.get(url, { responseType: "blob" });
        if (!active) return;
        const obj = URL.createObjectURL(res.data);
        revoked = obj;
        setSrc(obj);
      } catch {
        if (active) setErr(true);
      }
    }
    load();

    return () => {
      active = false;
      if (revoked) URL.revokeObjectURL(revoked);
    };
  }, [url]);

  if (err || !src) return <FallbackAvatar />;
  return <img src={src} alt={alt ?? "avatar"} className="h-24 w-24 rounded-full object-cover border" />;
}
