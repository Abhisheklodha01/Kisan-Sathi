type ProgressBarProps = {
  label?: string;
  indeterminate?: boolean;
  className?: string;
};

export function ProgressBar({
  label,
  indeterminate = true,
  className = "",
}: ProgressBarProps) {
  return (
    <div className={className}>
      {label && (
        <p className="mb-1.5 text-xs font-medium text-brand-700 dark:text-brand-300">
          {label}
        </p>
      )}
      <div className="h-1.5 overflow-hidden rounded-full bg-slate-200 dark:bg-slate-700">
        {indeterminate ? (
          <div className="relative h-full w-full">
            <div className="absolute inset-y-0 left-0 w-1/3 animate-[sync-slide_1.4s_ease-in-out_infinite] rounded-full bg-brand-500" />
          </div>
        ) : (
          <div className="h-full w-full rounded-full bg-brand-500" />
        )}
      </div>
    </div>
  );
}
