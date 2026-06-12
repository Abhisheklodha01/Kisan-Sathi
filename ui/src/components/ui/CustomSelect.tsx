import { useEffect, useId, useRef, useState } from "react";
import { HiCheck, HiChevronUpDown } from "react-icons/hi2";

export type SelectOption = {
  value: string;
  label: string;
  description?: string;
};

type CustomSelectProps = {
  label?: string;
  placeholder?: string;
  options: SelectOption[];
  value: string;
  onChange: (value: string) => void;
  error?: string;
  className?: string;
  disabled?: boolean;
};

export function CustomSelect({
  label,
  placeholder = "Select an option",
  options,
  value,
  onChange,
  error,
  className = "",
  disabled = false,
}: CustomSelectProps) {
  const [open, setOpen] = useState(false);
  const rootRef = useRef<HTMLDivElement>(null);
  const listId = useId();

  const selected = options.find((option) => option.value === value);

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (!rootRef.current?.contains(event.target as Node)) {
        setOpen(false);
      }
    };
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  return (
    <div ref={rootRef} className={`relative space-y-1.5 ${className}`}>
      {label && (
        <label className="block text-sm font-medium text-slate-700 dark:text-slate-300">
          {label}
        </label>
      )}

      <button
        type="button"
        disabled={disabled}
        aria-haspopup="listbox"
        aria-expanded={open}
        aria-controls={listId}
        onClick={() => !disabled && setOpen((prev) => !prev)}
        className={`flex w-full items-center justify-between gap-3 rounded-xl border bg-white px-4 py-2.5 text-left text-sm transition-colors focus:border-brand-500 focus:outline-none focus:ring-2 focus:ring-brand-500/20 disabled:cursor-not-allowed disabled:opacity-50 dark:bg-card-dark ${
          error
            ? "border-red-500"
            : "border-border-light dark:border-border-dark"
        }`}
      >
        <span
          className={
            selected
              ? "font-medium text-slate-800 dark:text-slate-100"
              : "text-slate-500 dark:text-slate-400"
          }
        >
          {selected?.label ?? placeholder}
        </span>
        <HiChevronUpDown className="h-4 w-4 shrink-0 text-slate-400" />
      </button>

      {open && (
        <ul
          id={listId}
          role="listbox"
          className="absolute z-50 mt-1 max-h-60 w-full overflow-auto rounded-xl border border-border-light bg-white py-1 shadow-xl dark:border-border-dark dark:bg-navy-800"
        >
          {options.map((option) => {
            const isSelected = option.value === value;
            return (
              <li key={option.value} role="option" aria-selected={isSelected}>
                <button
                  type="button"
                  onClick={() => {
                    onChange(option.value);
                    setOpen(false);
                  }}
                  className={`flex w-full items-start justify-between gap-3 px-4 py-2.5 text-left text-sm transition-colors hover:bg-brand-50 dark:hover:bg-brand-900/20 ${
                    isSelected
                      ? "bg-brand-50 text-brand-700 dark:bg-brand-900/30 dark:text-brand-300"
                      : "text-slate-700 dark:text-slate-200"
                  }`}
                >
                  <span>
                    <span className="block font-medium">{option.label}</span>
                    {option.description && (
                      <span className="mt-0.5 block text-xs text-slate-500 dark:text-slate-400">
                        {option.description}
                      </span>
                    )}
                  </span>
                  {isSelected && (
                    <HiCheck className="mt-0.5 h-4 w-4 shrink-0 text-brand-600 dark:text-brand-300" />
                  )}
                </button>
              </li>
            );
          })}
        </ul>
      )}

      {error && <p className="text-xs text-red-500">{error}</p>}
    </div>
  );
}
