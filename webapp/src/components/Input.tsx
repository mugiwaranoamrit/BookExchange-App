import * as React from "react";

type Props = React.InputHTMLAttributes<HTMLInputElement>;

const Input = React.forwardRef<HTMLInputElement, Props>(function Input(
  { className, ...rest },
  ref
) {
  return (
    <input
      ref={ref}
      {...rest}                // <-- forward onChange, name, defaultValue, etc.
      className={`block w-full rounded border border-gray-300 px-3 py-2 focus:outline-none focus:ring ${className ?? ""}`}
    />
  );
});

export default Input;
