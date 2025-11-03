export default function FormField({label,children,error}:{label:string;children:React.ReactNode;error?:string}){
  return (
    <label className="block space-y-1">
      <span className="text-sm text-gray-700">{label}</span>
      {children}
      {error && <span className="text-xs text-red-600">{error}</span>}
    </label>
  );
}
