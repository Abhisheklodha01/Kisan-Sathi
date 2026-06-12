import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import {
  getRunningSyncJobs,
  stopAllSyncJobs,
  stopSyncJob,
  triggerSyncJob,
  type SyncJobType,
} from "../api/sync";
import { getErrorMessage } from "../utils/errors";
import { useAuth } from "./AuthContext";

const STORAGE_KEY = "kisansathi_sync_jobs";
const POLL_MS = 2500;

export type SyncUiStatus =
  | "idle"
  | "starting"
  | "running"
  | "completed"
  | "stopped"
  | "error";

export type SyncJobState = {
  status: SyncUiStatus;
  message?: string;
};

type SyncJobsContextValue = {
  states: Record<SyncJobType, SyncJobState>;
  stoppingAll: boolean;
  hasRunningJobs: boolean;
  triggerSync: (job: SyncJobType) => Promise<void>;
  stopSync: (job: SyncJobType) => Promise<void>;
  stopAllSyncs: () => Promise<void>;
};

const defaultStates = (): Record<SyncJobType, SyncJobState> => ({
  weather: { status: "idle" },
  "data-gov": { status: "idle" },
  "village-geocoding": { status: "idle" },
});

const SyncJobsContext = createContext<SyncJobsContextValue | null>(null);

function loadPersistedStates(): Record<SyncJobType, SyncJobState> {
  try {
    const raw = sessionStorage.getItem(STORAGE_KEY);
    if (!raw) return defaultStates();
    const parsed = JSON.parse(raw) as Record<SyncJobType, SyncJobState>;
    return { ...defaultStates(), ...parsed };
  } catch {
    return defaultStates();
  }
}

function persistStates(states: Record<SyncJobType, SyncJobState>) {
  sessionStorage.setItem(STORAGE_KEY, JSON.stringify(states));
}

function isJobRunningOnServer(job: SyncJobType, running: string[]): boolean {
  if (running.includes(job)) return true;
  if (
    job === "data-gov" &&
    (running.includes("market-master") || running.includes("market-prices"))
  ) {
    return true;
  }
  return false;
}

function statusFromTriggerResult(
  resultStatus: string,
): Pick<SyncJobState, "status" | "message"> {
  if (resultStatus === "started") {
    return { status: "running", message: "Sync in progress…" };
  }
  if (resultStatus === "stopped") {
    return { status: "stopped", message: "Sync stopped" };
  }
  return { status: "completed", message: "Sync completed successfully" };
}

export function SyncJobsProvider({ children }: { children: ReactNode }) {
  const { isAdmin } = useAuth();
  const [states, setStates] = useState(loadPersistedStates);
  const [stoppingAll, setStoppingAll] = useState(false);

  const updateStates = useCallback(
    (
      updater: (
        prev: Record<SyncJobType, SyncJobState>,
      ) => Record<SyncJobType, SyncJobState>,
    ) => {
      setStates((prev) => {
        const next = updater(prev);
        persistStates(next);
        return next;
      });
    },
    [],
  );

  const pollRunningJobs = useCallback(async () => {
    if (!isAdmin) return;
    try {
      const running = await getRunningSyncJobs();
      updateStates((prev) => {
        const next = { ...prev };
        (Object.keys(next) as SyncJobType[]).forEach((job) => {
          const current = next[job];
          const onServer = isJobRunningOnServer(job, running);

          if (onServer) {
            if (current.status !== "error") {
              next[job] = {
                status: "running",
                message: "Sync in progress…",
              };
            }
            return;
          }

          if (current.status === "running" || current.status === "starting") {
            next[job] = {
              status: "completed",
              message: "Sync completed successfully",
            };
          }
        });
        return next;
      });
    } catch {
      // ignore polling errors
    }
  }, [isAdmin, updateStates]);

  useEffect(() => {
    if (!isAdmin) return;
    void pollRunningJobs();
    const id = window.setInterval(() => void pollRunningJobs(), POLL_MS);
    return () => window.clearInterval(id);
  }, [isAdmin, pollRunningJobs]);

  const triggerSync = useCallback(
    async (job: SyncJobType) => {
      updateStates((prev) => ({
        ...prev,
        [job]: { status: "starting", message: "Starting sync…" },
      }));

      try {
        const result = await triggerSyncJob(job);
        const next = statusFromTriggerResult(result.status);
        updateStates((prev) => ({
          ...prev,
          [job]: next,
        }));
        if (next.status === "running") {
          void pollRunningJobs();
        }
      } catch (err) {
        updateStates((prev) => ({
          ...prev,
          [job]: {
            status: "error",
            message: getErrorMessage(err, "Sync failed"),
          },
        }));
      }
    },
    [pollRunningJobs, updateStates],
  );

  const stopSync = useCallback(
    async (job: SyncJobType) => {
      updateStates((prev) => ({
        ...prev,
        [job]: { status: "running", message: "Stopping…" },
      }));
      try {
        await stopSyncJob(job);
        updateStates((prev) => ({
          ...prev,
          [job]: { status: "stopped", message: "Stop requested" },
        }));
        void pollRunningJobs();
      } catch (err) {
        updateStates((prev) => ({
          ...prev,
          [job]: {
            status: "error",
            message: getErrorMessage(err, "Failed to stop sync"),
          },
        }));
      }
    },
    [pollRunningJobs, updateStates],
  );

  const stopAllSyncs = useCallback(async () => {
    setStoppingAll(true);
    try {
      await stopAllSyncJobs();
      updateStates(() => ({
        weather: { status: "stopped", message: "Stop requested" },
        "data-gov": { status: "stopped", message: "Stop requested" },
        "village-geocoding": { status: "stopped", message: "Stop requested" },
      }));
      void pollRunningJobs();
    } catch (err) {
      const message = getErrorMessage(err, "Failed to stop syncs");
      updateStates((prev) => ({
        weather: { ...prev.weather, status: "error", message },
        "data-gov": { ...prev["data-gov"], status: "error", message },
        "village-geocoding": {
          ...prev["village-geocoding"],
          status: "error",
          message,
        },
      }));
    } finally {
      setStoppingAll(false);
    }
  }, [pollRunningJobs, updateStates]);

  const hasRunningJobs = useMemo(
    () =>
      Object.values(states).some(
        (s) => s.status === "running" || s.status === "starting",
      ),
    [states],
  );

  const value = useMemo(
    () => ({
      states,
      stoppingAll,
      hasRunningJobs,
      triggerSync,
      stopSync,
      stopAllSyncs,
    }),
    [states, stoppingAll, hasRunningJobs, triggerSync, stopSync, stopAllSyncs],
  );

  return (
    <SyncJobsContext.Provider value={value}>{children}</SyncJobsContext.Provider>
  );
}

export function useSyncJobs() {
  const ctx = useContext(SyncJobsContext);
  if (!ctx) {
    throw new Error("useSyncJobs must be used within SyncJobsProvider");
  }
  return ctx;
}
