import { Link } from "react-router-dom";
import { HiArrowLeft } from "react-icons/hi2";

type AdminPageHeaderProps = {
  title: string;
  description?: string;
  totalCount?: number;
};

export function AdminPageHeader({ title, description, totalCount }: AdminPageHeaderProps) {
  return (
    <div className="space-y-4">
      <Link
        to="/admin"
        className="inline-flex items-center gap-2 rounded-xl px-3 py-2 text-sm font-medium text-slate-600 transition-colors hover:bg-white/80 hover:text-brand-700 dark:text-slate-400 dark:hover:bg-slate-800/80 dark:hover:text-brand-300"
      >
        <HiArrowLeft className="h-4 w-4" />
        Back to admin
      </Link>
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white sm:text-3xl">
          {title}
        </h1>
        {description && (
          <p className="mt-1 text-sm text-slate-500 dark:text-slate-400 sm:text-base">
            {description}
          </p>
        )}
        {totalCount !== undefined && (
          <p className="mt-2 text-sm font-medium text-brand-600 dark:text-brand-400">
            {totalCount.toLocaleString("en-IN")} total records
          </p>
        )}
      </div>
    </div>
  );
}
