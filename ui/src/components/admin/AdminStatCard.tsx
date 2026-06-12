import type { IconType } from "react-icons";
import { HiArrowRight } from "react-icons/hi2";
import { Link } from "react-router-dom";
import { Card } from "../ui/Card";

type AdminStatCardProps = {
  label: string;
  value: number;
  icon: IconType;
  to: string;
  accent?: string;
};

export function AdminStatCard({
  label,
  value,
  icon: Icon,
  to,
  accent = "bg-brand-100 text-brand-700 dark:bg-brand-900/30 dark:text-brand-300",
}: AdminStatCardProps) {
  return (
    <Card className="group flex h-full flex-col p-4 transition-all duration-200 hover:-translate-y-0.5 hover:shadow-lg sm:p-5">
      <div className="flex items-start justify-between gap-3">
        <div
          className={`flex h-11 w-11 shrink-0 items-center justify-center rounded-xl ${accent}`}
        >
          <Icon className="h-5 w-5" />
        </div>
        <span className="rounded-full bg-slate-100 px-2.5 py-1 text-xs font-semibold text-slate-600 dark:bg-slate-800 dark:text-slate-300">
          {value.toLocaleString("en-IN")}
        </span>
      </div>
      <div className="mt-4 flex flex-1 flex-col">
        <p className="text-sm font-medium text-slate-500 dark:text-slate-400">{label}</p>
        <p className="mt-1 text-2xl font-bold tracking-tight text-slate-900 dark:text-white sm:text-3xl">
          {value.toLocaleString("en-IN")}
        </p>
        <Link
          to={to}
          className="mt-4 inline-flex w-full items-center justify-center gap-2 rounded-xl border border-border-light bg-white px-4 py-2.5 text-sm font-semibold text-brand-700 transition-all group-hover:border-brand-200 group-hover:bg-brand-50 dark:border-border-dark dark:bg-slate-900/50 dark:text-brand-300 dark:group-hover:border-brand-800 dark:group-hover:bg-brand-900/20"
        >
          View all
          <HiArrowRight className="h-4 w-4 transition-transform group-hover:translate-x-0.5" />
        </Link>
      </div>
    </Card>
  );
}
