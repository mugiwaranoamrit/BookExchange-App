import { useForm } from "react-hook-form";
import Button from "../../components/Button";
import FormField from "../../components/FormField";
import Input from "../../components/Input";
import Textarea from "../../components/Textarea";
import type { CreateUserProfile } from "../../api/user";
import * as React from "react";

export default function CreateProfileForm({
  defaults,
  onSubmit
}: {
  defaults: Partial<CreateUserProfile>;
  onSubmit: (p: CreateUserProfile, avatar?: File) => void;
}) {
  const { register, handleSubmit, formState: { isSubmitting } } =
    useForm<CreateUserProfile>({
      defaultValues: {
        username: defaults.username ?? "",
        email: defaults.email ?? "",
        fullName: defaults.fullName ?? "",
        phone: defaults.phone ?? "",
        bio: defaults.bio ?? ""
      }
    });

  const [file, setFile] = React.useState<File | undefined>(undefined);

  return (
    <form
      className="space-y-4"
      onSubmit={handleSubmit(v =>
        onSubmit(
          {
            username: v.username.trim(),
            email: v.email.trim(),
            fullName: v.fullName?.trim(),
            phone: v.phone?.trim(),
            bio: v.bio?.trim()
          },
          file
        )
      )}
    >
      <FormField label="Username">
        <Input {...register("username", { required: true })} />
      </FormField>

      <FormField label="Email">
        <Input type="email" {...register("email", { required: true })} />
      </FormField>

      <FormField label="Full name">
        <Input {...register("fullName")} />
      </FormField>

      <FormField label="Phone">
        <Input {...register("phone")} />
      </FormField>

      <FormField label="Bio">
        <Textarea rows={4} {...register("bio")} />
      </FormField>

      <FormField label="Avatar (optional)">
        <Input
          type="file"
          accept="image/*"
          onChange={e => setFile(e.target.files?.[0])}
        />
      </FormField>

      <Button disabled={isSubmitting}>Create profile</Button>
    </form>
  );
}
