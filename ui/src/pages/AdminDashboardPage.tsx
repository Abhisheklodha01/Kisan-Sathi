import { useEffect, useState } from "react";
import {
  HiBuildingStorefront,
  HiCloud,
  HiCurrencyRupee,
  HiMapPin,
  HiUsers,
} from "react-icons/hi2";
import { GiWheat } from "react-icons/gi";
import { getAdminDashboard } from "../api/admin";
import { AdminStatCard } from "../components/admin/AdminStatCard";
import { AdminCreateAdminPanel } from "../components/admin/AdminCreateAdminPanel";
import { AdminSyncPanel } from "../components/admin/AdminSyncPanel";
import { Spinner } from "../components/ui/Spinner";
import { getErrorMessage } from "../utils/errors";
import type { AdminDashboard } from "../types/api";

export function AdminDashboardPage() {
  const [dashboard, setDashboard] = useState<AdminDashboard | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    getAdminDashboard()
      .then(setDashboard)
      .catch((err) => setError(getErrorMessage(err, "Failed to load admin dashboard")))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <Spinner className="py-20" />;
  if (error) {
    return (
      <div className="rounded-2xl border border-red-200 bg-red-50 p-6 text-red-700 dark:border-red-900/40 dark:bg-red-900/20 dark:text-red-300">
        {error}
      </div>
    );
  }
  if (!dashboard) return null;

  const { stats } = dashboard;

  const statCards = [
    {
      label: "Users",
      value: stats.totalUsers,
      icon: HiUsers,
      to: "/admin/users",
      accent: "bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-300",
    },
    {
      label: "Farmers",
      value: stats.totalFarmers,
      icon: GiWheat,
      to: "/admin/farmers",
      accent: "bg-emerald-100 text-emerald-700 dark:bg-emerald-900/30 dark:text-emerald-300",
    },
    {
      label: "Admins",
      value: stats.totalAdmins,
      icon: HiUsers,
      to: "/admin/admins",
      accent: "bg-violet-100 text-violet-700 dark:bg-violet-900/30 dark:text-violet-300",
    },
    {
      label: "Farms",
      value: stats.totalFarms,
      icon: GiWheat,
      to: "/admin/farms",
      accent: "bg-brand-100 text-brand-700 dark:bg-brand-900/30 dark:text-brand-300",
    },
    {
      label: "Farm crops",
      value: stats.totalFarmCrops,
      icon: GiWheat,
      to: "/admin/farm-crops",
      accent: "bg-lime-100 text-lime-700 dark:bg-lime-900/30 dark:text-lime-300",
    },
    {
      label: "Villages",
      value: stats.totalVillages,
      icon: HiMapPin,
      to: "/admin/villages",
      accent: "bg-amber-100 text-amber-700 dark:bg-amber-900/30 dark:text-amber-300",
    },
    {
      label: "Markets",
      value: stats.totalMarkets,
      icon: HiBuildingStorefront,
      to: "/admin/markets",
      accent: "bg-orange-100 text-orange-700 dark:bg-orange-900/30 dark:text-orange-300",
    },
    {
      label: "Market prices",
      value: stats.totalMarketPrices,
      icon: HiCurrencyRupee,
      to: "/admin/market-prices",
      accent: "bg-rose-100 text-rose-700 dark:bg-rose-900/30 dark:text-rose-300",
    },
    {
      label: "Weather reports",
      value: stats.totalWeatherReports,
      icon: HiCloud,
      to: "/admin/weather",
      accent: "bg-sky-100 text-sky-700 dark:bg-sky-900/30 dark:text-sky-300",
    },
    {
      label: "Crop revenue rows",
      value: stats.totalCropRevenueHistory,
      icon: HiCurrencyRupee,
      to: "/admin/crop-revenue",
      accent: "bg-teal-100 text-teal-700 dark:bg-teal-900/30 dark:text-teal-300",
    },
  ];

  return (
    <div className="mx-auto max-w-7xl space-y-8">
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white sm:text-3xl">
          Admin dashboard
        </h1>
        <p className="mt-1 text-sm text-slate-500 dark:text-slate-400 sm:text-base">
          Platform overview — tap a card to open the full listing
        </p>
        {stats.latestMarketPriceDate && (
          <p className="mt-2 text-sm font-medium text-brand-600 dark:text-brand-400">
            Latest mandi price date: {stats.latestMarketPriceDate}
          </p>
        )}
      </div>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-5">
        {statCards.map((card) => (
          <AdminStatCard key={card.to} {...card} />
        ))}
      </div>

      <AdminCreateAdminPanel />

      <AdminSyncPanel />
    </div>
  );
}
