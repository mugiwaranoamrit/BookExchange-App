import * as React from "react";

type Props = React.TextareaHTMLAttributes<HTMLTextAreaElement>;

const Textarea = React.forwardRef<HTMLTextAreaElement, Props>(function Textarea(
  { className, ...rest },
  ref
) {
  return (
    <textarea
      ref={ref}
      {...rest}                // forward all handlers/attrs
      className={`block w-full rounded border border-gray-300 px-3 py-2 focus:outline-none focus:ring ${className ?? ""}`}
    />
  );
});

export default Textarea;
