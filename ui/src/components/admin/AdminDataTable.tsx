import type { ReactNode } from "react";
import { Card } from "../ui/Card";

export type AdminColumn<T> = {
  key: string;
  header: string;
  className?: string;
  hideOnMobile?: boolean;
  render: (row: T) => ReactNode;
  mobileLabel?: string;
};

type AdminDataTableProps<T> = {
  columns: AdminColumn<T>[];
  rows: T[];
  rowKey: (row: T) => string | number;
  emptyMessage?: string;
};

export function AdminDataTable<T>({
  columns,
  rows,
  rowKey,
  emptyMessage = "No records found.",
}: AdminDataTableProps<T>) {
  if (rows.length === 0) {
    return (
      <Card className="p-8 text-center text-slate-500 dark:text-slate-400">
        {emptyMessage}
      </Card>
    );
  }

  return (
    <>
      <div className="hidden overflow-hidden rounded-2xl border border-border-light bg-white dark:border-border-dark dark:bg-card-dark md:block">
        <div className="overflow-x-auto">
          <table className="min-w-full text-sm">
            <thead className="bg-muted-light text-left text-slate-500 dark:bg-muted-dark dark:text-slate-400">
              <tr>
                {columns.map((column) => (
                  <th
                    key={column.key}
                    className={`px-4 py-3 font-medium lg:px-5 ${column.className ?? ""}`}
                  >
                    {column.header}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {rows.map((row) => (
                <tr
                  key={rowKey(row)}
                  className="border-t border-border-light transition-colors hover:bg-slate-50/80 dark:border-border-dark dark:hover:bg-slate-800/40"
                >
                  {columns.map((column) => (
                    <td
                      key={column.key}
                      className={`px-4 py-3 text-slate-700 dark:text-slate-200 lg:px-5 ${column.className ?? ""}`}
                    >
                      {column.render(row)}
                    </td>
                  ))}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="space-y-3 md:hidden">
        {rows.map((row) => (
          <Card key={rowKey(row)} className="p-4">
            <dl className="space-y-2.5">
              {columns
                .filter((column) => !column.hideOnMobile)
                .map((column) => (
                  <div
                    key={column.key}
                    className="flex items-start justify-between gap-4 text-sm"
                  >
                    <dt className="shrink-0 font-medium text-slate-500 dark:text-slate-400">
                      {column.mobileLabel ?? column.header}
                    </dt>
                    <dd className="text-right text-slate-800 dark:text-slate-100">
                      {column.render(row)}
                    </dd>
                  </div>
                ))}
            </dl>
          </Card>
        ))}
      </div>
    </>
  );
}
