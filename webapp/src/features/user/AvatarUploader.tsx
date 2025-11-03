import { useRef } from "react";
import Button from "../../components/Button";

export default function AvatarUploader({ onPick }: { onPick: (file: File) => void }) {
  const ref = useRef<HTMLInputElement | null>(null);

  return (
    <div className="flex items-center gap-3">
      <input
        ref={ref}
        type="file"
        accept="image/png,image/jpeg"
        className="hidden"
        onChange={(e) => {
          const f = e.target.files?.[0];
          if (f) onPick(f);
          if (ref.current) ref.current.value = ""; // allow re-select same file
        }}
      />
      <Button type="button" onClick={() => ref.current?.click()}>Upload avatar</Button>
      <span className="text-xs text-gray-500">PNG or JPEG, up to 5MB</span>
    </div>
  );
}
