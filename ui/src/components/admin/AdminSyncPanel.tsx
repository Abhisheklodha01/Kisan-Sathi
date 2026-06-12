import { useState } from "react";
import {
  HiArrowPath,
  HiCloud,
  HiMapPin,
  HiShoppingCart,
  HiStop,
} from "react-icons/hi2";
import type { IconType } from "react-icons";
import {
  stopAllSyncJobs,
  stopSyncJob,
  triggerSyncJob,
  type SyncJobType,
} from "../../api/sync";
import { Button } from "../ui/Button";
import { Card } from "../ui/Card";
import { getErrorMessage } from "../../utils/errors";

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

type SyncState = {
  status: "idle" | "loading" | "success" | "error";
  message?: string;
};

export function AdminSyncPanel() {
  const [states, setStates] = useState<Record<SyncJobType, SyncState>>({
    weather: { status: "idle" },
    "data-gov": { status: "idle" },
    "village-geocoding": { status: "idle" },
  });
  const [stoppingAll, setStoppingAll] = useState(false);

  const handleSync = async (job: SyncJobType) => {
    setStates((prev) => ({
      ...prev,
      [job]: { status: "loading" },
    }));

    try {
      const result = await triggerSyncJob(job);
      const message =
        result.status === "started"
          ? "Sync started in background"
          : result.status === "stopped"
            ? "Sync stopped"
            : "Sync completed successfully";
      setStates((prev) => ({
        ...prev,
        [job]: {
          status: "success",
          message,
        },
      }));
    } catch (err) {
      setStates((prev) => ({
        ...prev,
        [job]: {
          status: "error",
          message: getErrorMessage(err, "Sync failed"),
        },
      }));
    }
  };

  const handleStop = async (job: SyncJobType) => {
    setStates((prev) => ({
      ...prev,
      [job]: { status: "loading", message: "Stopping…" },
    }));
    try {
      await stopSyncJob(job);
      setStates((prev) => ({
        ...prev,
        [job]: { status: "success", message: "Stop requested" },
      }));
    } catch (err) {
      setStates((prev) => ({
        ...prev,
        [job]: {
          status: "error",
          message: getErrorMessage(err, "Failed to stop sync"),
        },
      }));
    }
  };

  const handleStopAll = async () => {
    setStoppingAll(true);
    try {
      await stopAllSyncJobs();
      setStates({
        weather: { status: "success", message: "Stop requested" },
        "data-gov": { status: "success", message: "Stop requested" },
        "village-geocoding": { status: "success", message: "Stop requested" },
      });
    } catch (err) {
      setStates((prev) => ({
        weather: {
          ...prev.weather,
          status: "error",
          message: getErrorMessage(err, "Failed to stop syncs"),
        },
        "data-gov": {
          ...prev["data-gov"],
          status: "error",
          message: getErrorMessage(err, "Failed to stop syncs"),
        },
        "village-geocoding": {
          ...prev["village-geocoding"],
          status: "error",
          message: getErrorMessage(err, "Failed to stop syncs"),
        },
      }));
    } finally {
      setStoppingAll(false);
    }
  };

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
          onClick={() => void handleStopAll()}
          className="w-full shrink-0 sm:w-auto"
        >
          Stop all syncs
        </Button>
      </div>

      <div className="mt-5 space-y-3">
        {SYNC_ITEMS.map(({ job, label, description, icon: Icon }) => {
          const state = states[job];
          const isLoading = state.status === "loading";

          return (
            <div
              key={job}
              className="rounded-xl border border-border-light bg-muted-light/50 p-4 dark:border-border-dark dark:bg-muted-dark/50"
            >
              <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                <div className="flex min-w-0 flex-1 items-center gap-3">
                  <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-white text-brand-600 shadow-sm dark:bg-slate-900 dark:text-brand-300">
                    <Icon className="h-5 w-5" />
                  </div>
                  <div className="min-w-0">
                    <p className="font-medium text-slate-800 dark:text-slate-100">
                      {label}
                    </p>
                    <p className="mt-0.5 text-xs text-slate-500 dark:text-slate-400 sm:text-sm">
                      {description}
                    </p>
                  </div>
                </div>

                <div className="flex w-full shrink-0 flex-col gap-2 sm:w-auto sm:flex-row">
                  <Button
                    variant="secondary"
                    size="sm"
                    loading={isLoading}
                    icon={!isLoading ? <HiArrowPath className="h-4 w-4" /> : undefined}
                    className="w-full sm:w-auto"
                    onClick={() => void handleSync(job)}
                    disabled={isLoading}
                  >
                    {isLoading ? "Starting…" : "Run sync"}
                  </Button>
                  <Button
                    variant="secondary"
                    size="sm"
                    icon={<HiStop className="h-4 w-4" />}
                    className="w-full sm:w-auto"
                    onClick={() => void handleStop(job)}
                    disabled={isLoading}
                  >
                    Stop
                  </Button>
                </div>
              </div>

              {state.status === "success" && state.message && (
                <p className="mt-2 text-xs font-medium text-brand-700 dark:text-brand-300 sm:text-right">
                  {state.message}
                </p>
              )}
              {state.status === "error" && state.message && (
                <p className="mt-2 text-xs font-medium text-red-600 dark:text-red-400 sm:text-right">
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
