import {
  HiArrowPath,
  HiCloud,
  HiMapPin,
  HiShoppingCart,
  HiStop,
} from "react-icons/hi2";
import type { IconType } from "react-icons";
import type { SyncJobType } from "../../api/sync";
import { useSyncJobs } from "../../context/SyncJobsContext";
import { Button } from "../ui/Button";
import { Card } from "../ui/Card";
import { ProgressBar } from "../ui/ProgressBar";

type SyncItem = {
  job: SyncJobType;
  label: string;
  description: string;
  icon: IconType;
};

const SYNC_ITEMS: SyncItem[] = [
  {
    job: "weather",
    label: "Sync weather",
    description: "Fetch latest forecast for all geocoded villages",
    icon: HiCloud,
  },
  {
    job: "data-gov",
    label: "Sync market data",
    description: "Refresh mandi master and price data from data.gov.in",
    icon: HiShoppingCart,
  },
  {
    job: "village-geocoding",
    label: "Sync village geocoding",
    description: "Resolve missing village coordinates via Nominatim",
    icon: HiMapPin,
  },
];

function isActive(status: string): boolean {
  return status === "starting" || status === "running";
}

function statusLabel(status: string): string | undefined {
  if (status === "starting") return "Starting…";
  if (status === "running") return "In progress…";
  if (status === "completed") return "Completed";
  if (status === "stopped") return "Stopped";
  return undefined;
}

export function AdminSyncPanel() {
  const { states, stoppingAll, triggerSync, stopSync, stopAllSyncs } =
    useSyncJobs();

  return (
    <Card className="p-5 sm:p-6">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div className="flex items-start gap-3">
          <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-brand-100 text-brand-700 dark:bg-brand-900/30 dark:text-brand-300">
            <HiArrowPath className="h-5 w-5" />
          </div>
          <div>
            <h2 className="text-lg font-semibold text-slate-800 dark:text-slate-100">
              Data sync
            </h2>
            <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
              Refresh external weather, market, and geocoding data
            </p>
          </div>
        </div>
        <Button
          variant="secondary"
          size="sm"
          loading={stoppingAll}
          icon={!stoppingAll ? <HiStop className="h-4 w-4" /> : undefined}
          onClick={() => void stopAllSyncs()}
          className="w-full shrink-0 sm:w-auto"
        >
          Stop all syncs
        </Button>
      </div>

      <div className="mt-5 space-y-3">
        {SYNC_ITEMS.map(({ job, label, description, icon: Icon }) => {
          const state = states[job];
          const active = isActive(state.status);
          const badge = statusLabel(state.status);

          return (
            <div
              key={job}
              className="rounded-xl border border-border-light bg-muted-light/50 p-4 dark:border-border-dark dark:bg-muted-dark/50"
            >
              <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                <div className="flex min-w-0 flex-1 items-center gap-3">
                  <div
                    className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-white shadow-sm dark:bg-slate-900 ${
                      active
                        ? "text-brand-600 dark:text-brand-300"
                        : "text-brand-600 dark:text-brand-300"
                    }`}
                  >
                    <Icon
                      className={`h-5 w-5 ${active ? "animate-spin" : ""}`}
                    />
                  </div>
                  <div className="min-w-0">
                    <div className="flex flex-wrap items-center gap-2">
                      <p className="font-medium text-slate-800 dark:text-slate-100">
                        {label}
                      </p>
                      {badge && (
                        <span
                          className={`rounded-full px-2 py-0.5 text-[10px] font-semibold uppercase tracking-wide ${
                            active
                              ? "bg-brand-100 text-brand-700 dark:bg-brand-900/40 dark:text-brand-300"
                              : state.status === "error"
                                ? "bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-300"
                                : "bg-slate-200 text-slate-600 dark:bg-slate-700 dark:text-slate-300"
                          }`}
                        >
                          {badge}
                        </span>
                      )}
                    </div>
                    <p className="mt-0.5 text-xs text-slate-500 dark:text-slate-400 sm:text-sm">
                      {description}
                    </p>
                  </div>
                </div>

                <div className="flex w-full shrink-0 flex-col gap-2 sm:w-auto sm:flex-row">
                  <Button
                    variant="secondary"
                    size="sm"
                    loading={state.status === "starting"}
                    icon={
                      !active ? <HiArrowPath className="h-4 w-4" /> : undefined
                    }
                    className="w-full sm:w-auto"
                    onClick={() => void triggerSync(job)}
                    disabled={active}
                  >
                    {active ? "Syncing…" : "Run sync"}
                  </Button>
                  <Button
                    variant="secondary"
                    size="sm"
                    icon={<HiStop className="h-4 w-4" />}
                    className="w-full sm:w-auto"
                    onClick={() => void stopSync(job)}
                    disabled={!active}
                  >
                    Stop
                  </Button>
                </div>
              </div>

              {active && (
                <ProgressBar
                  className="mt-3"
                  label={state.message ?? "Sync in progress…"}
                />
              )}

              {!active && state.status === "completed" && state.message && (
                <p className="mt-2 text-xs font-medium text-brand-700 dark:text-brand-300">
                  {state.message}
                </p>
              )}
              {state.status === "stopped" && state.message && (
                <p className="mt-2 text-xs font-medium text-amber-700 dark:text-amber-300">
                  {state.message}
                </p>
              )}
              {state.status === "error" && state.message && (
                <p className="mt-2 text-xs font-medium text-red-600 dark:text-red-400">
                  {state.message}
                </p>
              )}
            </div>
          );
        })}
      </div>
    </Card>
  );
}
