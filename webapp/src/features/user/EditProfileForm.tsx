import { useForm } from "react-hook-form";
import Button from "../../components/Button";
import FormField from "../../components/FormField";
import Input from "../../components/Input";
import Textarea from "../../components/Textarea";
import type { UpdateUserProfile, UserProfile } from "../../api/user";

export default function EditProfileForm({
  profile,
  onSubmit
}: {
  profile: UserProfile;
  onSubmit: (p: UpdateUserProfile) => void;
}) {
  const { register, handleSubmit, formState: { isSubmitting } } = useForm<UpdateUserProfile>({
    defaultValues: {
      email: profile.email ?? "",
      fullName: profile.fullName ?? "",
      phone: profile.phone ?? "",
      bio: profile.bio ?? ""
    }
  });

  return (
    <form onSubmit={handleSubmit(v => onSubmit(v))} className="space-y-4">
      
      <FormField label="Email">
        <Input type="email" {...register("email")} />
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

      <Button disabled={isSubmitting}>Save changes</Button>
    </form>
  );
}
