import {
  useEffect,
  useId,
  useRef,
  useState,
  type InputHTMLAttributes,
  type KeyboardEvent,
} from "react";
import { HiMagnifyingGlass } from "react-icons/hi2";
import { useDebouncedValue } from "../../utils/debounce";
import { Spinner } from "./Spinner";

export type AutocompleteOption = {
  value: string;
  label: string;
  subtitle?: string;
  data?: unknown;
};

type SearchAutocompleteProps = Omit<
  InputHTMLAttributes<HTMLInputElement>,
  "onChange" | "onSelect" | "value"
> & {
  label?: string;
  value: string;
  onValueChange: (value: string) => void;
  onSelect?: (option: AutocompleteOption) => void;
  fetchSuggestions: (query: string) => Promise<AutocompleteOption[]>;
  minChars?: number;
  emptyMessage?: string;
};

export function SearchAutocomplete({
  label,
  value,
  onValueChange,
  onSelect,
  fetchSuggestions,
  minChars = 1,
  emptyMessage = "No suggestions found",
  placeholder,
  className = "",
  id,
  ...props
}: SearchAutocompleteProps) {
  const generatedId = useId();
  const inputId = id ?? generatedId;
  const containerRef = useRef<HTMLDivElement>(null);
  const debouncedQuery = useDebouncedValue(value, 300);
  const [options, setOptions] = useState<AutocompleteOption[]>([]);
  const [loading, setLoading] = useState(false);
  const [open, setOpen] = useState(false);
  const [activeIndex, setActiveIndex] = useState(-1);

  useEffect(() => {
    if (!open || debouncedQuery.trim().length < minChars) {
      setOptions([]);
      setLoading(false);
      return;
    }

    let cancelled = false;
    setLoading(true);

    fetchSuggestions(debouncedQuery.trim())
      .then((items) => {
        if (!cancelled) {
          setOptions(items);
          setActiveIndex(items.length > 0 ? 0 : -1);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setOptions([]);
          setActiveIndex(-1);
        }
      })
      .finally(() => {
        if (!cancelled) {
          setLoading(false);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [debouncedQuery, fetchSuggestions, minChars, open]);

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (!containerRef.current?.contains(event.target as Node)) {
        setOpen(false);
      }
    };

    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  const handleSelect = (option: AutocompleteOption) => {
    onValueChange(option.label);
    onSelect?.(option);
    setOpen(false);
    setOptions([]);
    setActiveIndex(-1);
  };

  const handleKeyDown = (event: KeyboardEvent<HTMLInputElement>) => {
    if (!open || options.length === 0) {
      if (event.key === "ArrowDown" && value.trim().length >= minChars) {
        setOpen(true);
      }
      return;
    }

    if (event.key === "ArrowDown") {
      event.preventDefault();
      setActiveIndex((current) => (current + 1) % options.length);
    } else if (event.key === "ArrowUp") {
      event.preventDefault();
      setActiveIndex((current) =>
        current <= 0 ? options.length - 1 : current - 1,
      );
    } else if (event.key === "Enter" && activeIndex >= 0) {
      event.preventDefault();
      handleSelect(options[activeIndex]);
    } else if (event.key === "Escape") {
      setOpen(false);
    }
  };

  const showDropdown = open && value.trim().length >= minChars;

  return (
    <div ref={containerRef} className="relative space-y-1.5">
      {label && (
        <label
          htmlFor={inputId}
          className="block text-sm font-medium text-slate-700 dark:text-slate-300"
        >
          {label}
        </label>
      )}
      <div className="relative">
        <HiMagnifyingGlass className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
        <input
          id={inputId}
          value={value}
          placeholder={placeholder}
          autoComplete="off"
          className={`w-full rounded-xl border border-border-light bg-white py-2.5 pl-10 pr-10 text-sm text-slate-800 placeholder:text-slate-400 transition-colors focus:border-brand-500 focus:outline-none focus:ring-2 focus:ring-brand-500/20 dark:border-border-dark dark:bg-card-dark dark:text-slate-100 dark:placeholder:text-slate-500 ${className}`}
          onChange={(event) => {
            onValueChange(event.target.value);
            setOpen(true);
          }}
          onFocus={() => setOpen(true)}
          onKeyDown={handleKeyDown}
          {...props}
        />
        {loading && (
          <div className="absolute right-3 top-1/2 -translate-y-1/2">
            <Spinner className="h-4 w-4" />
          </div>
        )}
      </div>

      {showDropdown && (
        <ul className="absolute z-50 mt-1 max-h-48 w-full overflow-auto rounded-xl border border-border-light bg-white shadow-lg dark:border-border-dark dark:bg-navy-800">
          {loading && options.length === 0 ? (
            <li className="px-4 py-3 text-sm text-slate-500">Searching...</li>
          ) : options.length > 0 ? (
            options.map((option, index) => (
              <li key={`${option.value}-${option.subtitle ?? index}`}>
                <button
                  type="button"
                  className={`w-full px-4 py-2.5 text-left text-sm transition-colors ${
                    index === activeIndex
                      ? "bg-brand-50 text-brand-800 dark:bg-brand-900/30 dark:text-brand-200"
                      : "hover:bg-slate-50 dark:hover:bg-slate-800"
                  }`}
                  onMouseEnter={() => setActiveIndex(index)}
                  onClick={() => handleSelect(option)}
                >
                  <span className="block font-medium text-slate-800 dark:text-slate-100">
                    {option.label}
                  </span>
                  {option.subtitle && (
                    <span className="block text-xs text-slate-500 dark:text-slate-400">
                      {option.subtitle}
                    </span>
                  )}
                </button>
              </li>
            ))
          ) : (
            <li className="px-4 py-3 text-sm text-slate-500">{emptyMessage}</li>
          )}
        </ul>
      )}
    </div>
  );
}
