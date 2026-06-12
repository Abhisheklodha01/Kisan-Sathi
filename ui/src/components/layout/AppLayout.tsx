import { useState } from "react";
import { Link, NavLink, Outlet, useNavigate } from "react-router-dom";
import {
  HiArrowPath,
  HiArrowRightOnRectangle,
  HiBars3,
  HiChatBubbleLeftRight,
  HiChartBar,
  HiCog6Tooth,
  HiCloud,
  HiHome,
  HiPlus,
  HiSparkles,
  HiXMark,
} from "react-icons/hi2";
import { GiWheat } from "react-icons/gi";
import { useAuth } from "../../context/AuthContext";
import { SyncJobsProvider, useSyncJobs } from "../../context/SyncJobsContext";
import { ThemeToggle } from "../ThemeToggle";

const baseNavItems = [
  { to: "/dashboard", icon: HiHome, label: "Dashboard" },
  { to: "/weather", icon: HiCloud, label: "Weather" },
  { to: "/insights", icon: HiChartBar, label: "Public Insights" },
  { to: "/farms/new", icon: HiPlus, label: "Add Farm" },
  { to: "/chat", icon: HiChatBubbleLeftRight, label: "AI Advisor" },
];

const adminNavItem = { to: "/admin", icon: HiCog6Tooth, label: "Admin" };

function SyncStatusBanner({ compact = false }: { compact?: boolean }) {
  const { hasRunningJobs } = useSyncJobs();
  if (!hasRunningJobs) return null;

  if (compact) {
    return (
      <div
        className="flex items-center gap-1 rounded-full bg-brand-50 px-2 py-1 text-[10px] font-semibold text-brand-700 dark:bg-brand-900/30 dark:text-brand-300 sm:px-2.5 sm:text-xs"
        title="Data sync in progress"
      >
        <HiArrowPath className="h-3 w-3 shrink-0 animate-spin sm:h-3.5 sm:w-3.5" />
        <span className="hidden sm:inline">Syncing</span>
      </div>
    );
  }

  return (
    <div className="flex items-center gap-2 rounded-full bg-brand-50 px-3 py-1.5 text-xs font-medium text-brand-700 dark:bg-brand-900/30 dark:text-brand-300">
      <HiArrowPath className="h-3.5 w-3.5 animate-spin" />
      Data sync in progress
    </div>
  );
}

export function AppLayout() {
  const { user, logout, isAdmin } = useAuth();
  const navItems = isAdmin ? [adminNavItem, ...baseNavItems] : baseNavItems;
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate("/");
  };

  return (
    <SyncJobsProvider>
      <div className="flex min-h-screen">
      {sidebarOpen && (
        <div
          className="fixed inset-0 z-40 bg-black/50 lg:hidden"
          onClick={() => setSidebarOpen(false)}
        />
      )}

      <aside
        className={`fixed inset-y-0 left-0 z-50 flex w-72 flex-col border-r border-border-light bg-white transition-transform duration-300 dark:border-border-dark dark:bg-navy-800 lg:static lg:translate-x-0 ${sidebarOpen ? "translate-x-0" : "-translate-x-full"}`}
      >
        <div className="flex items-center justify-between border-b border-border-light p-5 dark:border-border-dark">
          <Link to="/dashboard" className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl gradient-brand shadow-lg shadow-brand-600/30">
              <GiWheat className="h-5 w-5 text-white" />
            </div>
            <div>
              <p className="text-lg font-bold text-slate-900 dark:text-white">
                Kisansathi
              </p>
              <p className="text-xs text-slate-500 dark:text-slate-400">
                Your farming companion
              </p>
            </div>
          </Link>
          <button
            className="lg:hidden"
            onClick={() => setSidebarOpen(false)}
          >
            <HiXMark className="h-6 w-6 text-slate-500" />
          </button>
        </div>

        <nav className="flex-1 space-y-1 p-4">
          {navItems.map(({ to, icon: Icon, label }) => (
            <NavLink
              key={to}
              to={to}
              end={to === "/dashboard"}
              onClick={() => setSidebarOpen(false)}
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-xl px-4 py-3 text-sm font-medium transition-colors ${
                  isActive
                    ? "bg-brand-50 text-brand-700 dark:bg-brand-900/30 dark:text-brand-300"
                    : "text-slate-600 hover:bg-slate-50 dark:text-slate-400 dark:hover:bg-slate-800"
                }`
              }
            >
              <Icon className="h-5 w-5" />
              {label}
            </NavLink>
          ))}
        </nav>

        <div className="border-t border-border-light p-4 dark:border-border-dark">
          <div className="mb-3 rounded-xl bg-muted-light p-3 dark:bg-muted-dark">
            <p className="truncate text-sm font-medium text-slate-800 dark:text-slate-200">
              {user?.name}
            </p>
            <p className="truncate text-xs text-slate-500">{user?.email}</p>
          </div>
          <button
            onClick={handleLogout}
            className="flex w-full items-center gap-2 rounded-xl px-4 py-2.5 text-sm font-medium text-red-600 transition-colors hover:bg-red-50 dark:hover:bg-red-900/20"
          >
            <HiArrowRightOnRectangle className="h-5 w-5" />
            Logout
          </button>
        </div>
      </aside>

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-30 border-b border-border-light bg-white/90 backdrop-blur-xl dark:border-border-dark dark:bg-navy-900/90">
          <div className="flex h-14 items-center gap-2 px-3 sm:gap-3 sm:px-4 lg:px-8">
            <button
              type="button"
              aria-label="Open menu"
              className="shrink-0 rounded-xl p-2 text-slate-700 hover:bg-slate-100 lg:hidden dark:text-slate-200 dark:hover:bg-slate-800"
              onClick={() => setSidebarOpen(true)}
            >
              <HiBars3 className="h-6 w-6" />
            </button>

            <Link
              to="/dashboard"
              className="flex min-w-0 flex-1 items-center gap-2 lg:hidden"
            >
              <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg gradient-brand shadow-md shadow-brand-600/20">
                <GiWheat className="h-4 w-4 text-white" />
              </div>
              <span className="truncate text-base font-bold text-slate-900 dark:text-white">
                Kisansathi
              </span>
            </Link>

            <div className="hidden flex-1 items-center justify-center gap-3 lg:flex">
              <SyncStatusBanner />
              <div className="flex items-center gap-2">
                <HiSparkles className="h-4 w-4 text-brand-500" />
                <span className="text-sm text-slate-500 dark:text-slate-400">
                  Smart farming advice powered by AI
                </span>
              </div>
            </div>

            <div className="ml-auto flex shrink-0 items-center gap-2">
              <div className="lg:hidden">
                <SyncStatusBanner compact />
              </div>
              <ThemeToggle />
            </div>
          </div>
        </header>

        <main className="flex-1 gradient-mesh p-4 lg:p-8">
          <Outlet />
        </main>
      </div>
    </div>
    </SyncJobsProvider>
  );
}
