import clsx from "classnames";
export default function Button({children,className,...p}:{children:React.ReactNode} & React.ButtonHTMLAttributes<HTMLButtonElement>){
  return <button className={clsx("px-4 py-2 rounded bg-indigo-600 text-white hover:bg-indigo-700 disabled:opacity-50",className)} {...p}>{children}</button>;
}
