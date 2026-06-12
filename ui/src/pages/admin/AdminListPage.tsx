import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import { useParams } from "react-router-dom";
import {
  getAdminCropRevenue,
  getAdminFarmCrops,
  getAdminFarms,
  getAdminMarketPrices,
  getAdminMarkets,
  getAdminUsers,
  getAdminVillages,
  getAdminWeatherReports,
  PAGE_SIZE,
} from "../../api/admin";
import { AdminDataTable, type AdminColumn } from "../../components/admin/AdminDataTable";
import { AdminPageHeader } from "../../components/admin/AdminPageHeader";
import { Badge } from "../../components/ui/Badge";
import { Spinner } from "../../components/ui/Spinner";
import { useInfiniteScroll } from "../../hooks/useInfiniteScroll";
import { getErrorMessage } from "../../utils/errors";
import type {
  AdminCropRevenueSummary,
  AdminFarmCropSummary,
  AdminFarmSummary,
  AdminMarketPriceSummary,
  AdminMarketSummary,
  AdminUserSummary,
  AdminVillageSummary,
  AdminWeatherReportSummary,
} from "../../types/api";

type ListResource =
  | "users"
  | "farmers"
  | "admins"
  | "farms"
  | "farm-crops"
  | "villages"
  | "markets"
  | "market-prices"
  | "weather"
  | "crop-revenue";

type ListConfig<T> = {
  title: string;
  description: string;
  fetch: (offset: number) => Promise<T[]>;
  columns: AdminColumn<T>[];
  rowKey: (row: T) => string | number;
};

const formatDate = (value?: string) =>
  value ? new Date(value).toLocaleDateString("en-IN") : "—";

const formatCurrency = (value?: number) =>
  value === undefined || value === null
    ? "—"
    : `₹${value.toLocaleString("en-IN", { maximumFractionDigits: 0 })}`;

const userColumns: AdminColumn<AdminUserSummary>[] = [
  { key: "name", header: "Name", render: (row) => row.name },
  { key: "email", header: "Email", render: (row) => row.email, hideOnMobile: true },
  { key: "phone", header: "Phone", render: (row) => row.phoneNumber, hideOnMobile: true },
  {
    key: "role",
    header: "Role",
    render: (row) => (
      <Badge variant={row.role === "ADMIN" ? "info" : "default"}>{row.role}</Badge>
    ),
  },
  { key: "status", header: "Status", render: (row) => row.status },
  {
    key: "created",
    header: "Joined",
    render: (row) => formatDate(row.createdAt),
    hideOnMobile: true,
  },
];

const listConfigs: Record<ListResource, ListConfig<unknown>> = {
  users: {
    title: "All users",
    description: "Registered platform users",
    fetch: (offset) => getAdminUsers(undefined, { offset }),
    columns: userColumns as AdminColumn<unknown>[],
    rowKey: (row) => (row as AdminUserSummary).id,
  },
  farmers: {
    title: "Farmers",
    description: "Users with farmer role",
    fetch: (offset) => getAdminUsers("FARMER", { offset }),
    columns: userColumns as AdminColumn<unknown>[],
    rowKey: (row) => (row as AdminUserSummary).id,
  },
  admins: {
    title: "Admins",
    description: "Users with admin role",
    fetch: (offset) => getAdminUsers("ADMIN", { offset }),
    columns: userColumns as AdminColumn<unknown>[],
    rowKey: (row) => (row as AdminUserSummary).id,
  },
  farms: {
    title: "Farms",
    description: "All registered farms",
    fetch: (offset) => getAdminFarms({ offset }),
    columns: [
      { key: "farm", header: "Farm", render: (row) => (row as AdminFarmSummary).farmName },
      {
        key: "location",
        header: "Location",
        render: (row) => {
          const farm = row as AdminFarmSummary;
          return `${farm.villageName}, ${farm.district}`;
        },
      },
      { key: "state", header: "State", render: (row) => (row as AdminFarmSummary).state },
      { key: "owner", header: "Owner", render: (row) => (row as AdminFarmSummary).ownerName },
      {
        key: "area",
        header: "Area",
        render: (row) => `${(row as AdminFarmSummary).areaAcres} ac`,
      },
    ] as AdminColumn<unknown>[],
    rowKey: (row) => (row as AdminFarmSummary).id,
  },
  "farm-crops": {
    title: "Farm crops",
    description: "Crops linked to farms",
    fetch: (offset) => getAdminFarmCrops({ offset }),
    columns: [
      { key: "farm", header: "Farm", render: (row) => (row as AdminFarmCropSummary).farmName },
      { key: "crop", header: "Crop", render: (row) => (row as AdminFarmCropSummary).cropName },
      { key: "season", header: "Season", render: (row) => (row as AdminFarmCropSummary).season },
      {
        key: "sowing",
        header: "Sowing",
        render: (row) => (row as AdminFarmCropSummary).sowingMonth,
        hideOnMobile: true,
      },
      {
        key: "water",
        header: "Water",
        render: (row) => (row as AdminFarmCropSummary).waterSource,
        hideOnMobile: true,
      },
      {
        key: "current",
        header: "Current",
        render: (row) =>
          (row as AdminFarmCropSummary).current ? (
            <Badge variant="success">Yes</Badge>
          ) : (
            <Badge variant="default">No</Badge>
          ),
      },
    ] as AdminColumn<unknown>[],
    rowKey: (row) => (row as AdminFarmCropSummary).id,
  },
  villages: {
    title: "Villages",
    description: "Village master records",
    fetch: (offset) => getAdminVillages({ offset }),
    columns: [
      {
        key: "village",
        header: "Village",
        render: (row) => (row as AdminVillageSummary).villageName,
      },
      { key: "taluka", header: "Taluka", render: (row) => (row as AdminVillageSummary).taluka },
      {
        key: "district",
        header: "District",
        render: (row) => (row as AdminVillageSummary).district,
      },
      { key: "state", header: "State", render: (row) => (row as AdminVillageSummary).state },
    ] as AdminColumn<unknown>[],
    rowKey: (row) => (row as AdminVillageSummary).id,
  },
  markets: {
    title: "Markets",
    description: "Mandi / market master records",
    fetch: (offset) => getAdminMarkets({ offset }),
    columns: [
      {
        key: "market",
        header: "Market",
        render: (row) => (row as AdminMarketSummary).marketName,
      },
      {
        key: "district",
        header: "District",
        render: (row) => (row as AdminMarketSummary).district,
      },
      { key: "state", header: "State", render: (row) => (row as AdminMarketSummary).state },
    ] as AdminColumn<unknown>[],
    rowKey: (row) => (row as AdminMarketSummary).id,
  },
  "market-prices": {
    title: "Market prices",
    description: "Latest synced mandi price records",
    fetch: (offset) => getAdminMarketPrices({ offset }),
    columns: [
      {
        key: "commodity",
        header: "Commodity",
        render: (row) => (row as AdminMarketPriceSummary).commodity,
      },
      {
        key: "market",
        header: "Market",
        render: (row) => (row as AdminMarketPriceSummary).marketName,
      },
      {
        key: "district",
        header: "District",
        render: (row) => (row as AdminMarketPriceSummary).district,
        hideOnMobile: true,
      },
      {
        key: "price",
        header: "Modal price",
        render: (row) => formatCurrency((row as AdminMarketPriceSummary).modalPrice),
      },
      {
        key: "date",
        header: "Date",
        render: (row) => formatDate((row as AdminMarketPriceSummary).priceDate),
      },
    ] as AdminColumn<unknown>[],
    rowKey: (row) => (row as AdminMarketPriceSummary).id,
  },
  weather: {
    title: "Weather reports",
    description: "Village-level weather data",
    fetch: (offset) => getAdminWeatherReports({ offset }),
    columns: [
      {
        key: "village",
        header: "Village",
        render: (row) => (row as AdminWeatherReportSummary).villageName,
      },
      {
        key: "district",
        header: "District",
        render: (row) => (row as AdminWeatherReportSummary).district,
        hideOnMobile: true,
      },
      {
        key: "date",
        header: "Date",
        render: (row) => formatDate((row as AdminWeatherReportSummary).reportDate),
      },
      {
        key: "weather",
        header: "Condition",
        render: (row) => (row as AdminWeatherReportSummary).weatherDescription,
      },
      {
        key: "temp",
        header: "Temp (°C)",
        render: (row) => {
          const report = row as AdminWeatherReportSummary;
          if (report.temperatureMin === undefined || report.temperatureMax === undefined) {
            return "—";
          }
          return `${report.temperatureMin} – ${report.temperatureMax}`;
        },
        hideOnMobile: true,
      },
    ] as AdminColumn<unknown>[],
    rowKey: (row) => (row as AdminWeatherReportSummary).id,
  },
  "crop-revenue": {
    title: "Crop revenue history",
    description: "Historical crop revenue entries",
    fetch: (offset) => getAdminCropRevenue({ offset }),
    columns: [
      { key: "farm", header: "Farm", render: (row) => (row as AdminCropRevenueSummary).farmName },
      { key: "crop", header: "Crop", render: (row) => (row as AdminCropRevenueSummary).cropName },
      { key: "season", header: "Season", render: (row) => (row as AdminCropRevenueSummary).season },
      {
        key: "harvest",
        header: "Harvest",
        render: (row) => (row as AdminCropRevenueSummary).harvestMonth,
        hideOnMobile: true,
      },
      {
        key: "revenue",
        header: "Revenue",
        render: (row) => formatCurrency((row as AdminCropRevenueSummary).revenue),
      },
    ] as AdminColumn<unknown>[],
    rowKey: (row) => (row as AdminCropRevenueSummary).id,
  },
};

export function AdminListPage() {
  const { resource } = useParams<{ resource: string }>();
  const config = useMemo(
    () => (resource && resource in listConfigs ? listConfigs[resource as ListResource] : null),
    [resource],
  );

  const [rows, setRows] = useState<unknown[]>([]);
  const [offset, setOffset] = useState(0);
  const [hasMore, setHasMore] = useState(true);
  const [loading, setLoading] = useState(true);
  const [loadingMore, setLoadingMore] = useState(false);
  const [error, setError] = useState("");
  const loadingMoreRef = useRef(false);

  const loadPage = useCallback(
    async (nextOffset: number, append: boolean) => {
      if (!config) return;
      if (append) {
        if (loadingMoreRef.current) return;
        loadingMoreRef.current = true;
        setLoadingMore(true);
      } else {
        setLoading(true);
      }

      try {
        const batch = await config.fetch(nextOffset);
        setRows((prev) => (append ? [...prev, ...batch] : batch));
        setOffset(nextOffset + batch.length);
        setHasMore(batch.length === PAGE_SIZE);
        setError("");
      } catch (err) {
        setError(getErrorMessage(err, "Failed to load records"));
      } finally {
        setLoading(false);
        setLoadingMore(false);
        loadingMoreRef.current = false;
      }
    },
    [config],
  );

  const loadMore = useCallback(() => {
    if (loading || loadingMore || !hasMore || error) return;
    void loadPage(offset, true);
  }, [error, hasMore, loadPage, loading, loadingMore, offset]);

  const scrollSentinelRef = useInfiniteScroll(loadMore, hasMore && !error && !loading);

  useEffect(() => {
    setRows([]);
    setOffset(0);
    setHasMore(true);
    if (config) {
      void loadPage(0, false);
    } else {
      setLoading(false);
      setError("Unknown admin listing.");
    }
  }, [config, loadPage]);

  if (!config) {
    return (
      <div className="rounded-2xl border border-red-200 bg-red-50 p-6 text-red-700 dark:border-red-900/40 dark:bg-red-900/20 dark:text-red-300">
        Listing not found.
      </div>
    );
  }

  if (loading) return <Spinner className="py-20" />;

  return (
    <div className="mx-auto max-w-7xl space-y-6">
      <AdminPageHeader
        title={config.title}
        description={config.description}
        totalCount={rows.length > 0 ? rows.length : undefined}
      />
      {rows.length > 0 && (
        <p className="-mt-4 text-xs text-slate-500 dark:text-slate-400 sm:text-sm">
          Showing {rows.length.toLocaleString("en-IN")} records
          {hasMore ? " — scroll for more" : " — end of list"}
        </p>
      )}

      {error && (
        <div className="rounded-2xl border border-red-200 bg-red-50 p-4 text-sm text-red-700 dark:border-red-900/40 dark:bg-red-900/20 dark:text-red-300">
          {error}
        </div>
      )}

      <AdminDataTable
        columns={config.columns}
        rows={rows}
        rowKey={config.rowKey}
      />

      <div ref={scrollSentinelRef} className="flex min-h-8 justify-center py-4">
        {loadingMore && <Spinner className="py-2" />}
      </div>
    </div>
  );
}
