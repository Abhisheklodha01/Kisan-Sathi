import { HiMoon, HiSun } from "react-icons/hi2";
import { useTheme } from "../context/ThemeContext";

export function ThemeToggle() {
  const { theme, toggleTheme } = useTheme();

  return (
    <button
      onClick={toggleTheme}
      aria-label={`Switch to ${theme === "dark" ? "light" : "dark"} mode`}
      className="flex h-10 w-10 items-center justify-center rounded-xl border border-border-light bg-white text-slate-600 transition-colors hover:bg-slate-50 dark:border-border-dark dark:bg-card-dark dark:text-slate-300 dark:hover:bg-slate-800"
    >
      {theme === "dark" ? (
        <HiSun className="h-5 w-5 text-amber-400" />
      ) : (
        <HiMoon className="h-5 w-5" />
      )}
    </button>
  );
}
