export function stripMediaPrefix(s?: string | null) {
  if (!s) return "";
  let out = s.trim();
  out = out.replace(/^\/+media\/+/i, ""); 
  out = out.replace(/^\/+/, "");          
  return out;
}
