import { useCallback, useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import {
  HiArrowPath,
  HiChatBubbleLeftRight,
  HiMapPin,
  HiPlus,
  HiSparkles,
} from "react-icons/hi2";
import { GiWheat } from "react-icons/gi";
import { getUserDashboard } from "../api/analytics";
import { getCurrentCrop, getFarmsByUser } from "../api/farms";
import { useAuth } from "../context/AuthContext";
import { AnalyticsDashboardView } from "../components/dashboard/AnalyticsDashboardView";
import { Badge } from "../components/ui/Badge";
import { Button } from "../components/ui/Button";
import { Card } from "../components/ui/Card";
import { Spinner } from "../components/ui/Spinner";
import { getErrorMessage } from "../utils/errors";
import type { AnalyticsDashboard, Farm } from "../types/api";

export function DashboardPage() {
  const { user } = useAuth();
  const [farms, setFarms] = useState<Farm[]>([]);
  const [analytics, setAnalytics] = useState<AnalyticsDashboard | null>(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [analyticsError, setAnalyticsError] = useState("");

  const primaryFarm = farms[0];
  const district = primaryFarm?.district;
  const state = primaryFarm?.state;

  const analyticsSubtitle = useMemo(() => {
    if (!primaryFarm) {
      return "Add a farm to personalize mandi and crop trends for your region";
    }
    return `Personalized for ${primaryFarm.villageName}, ${primaryFarm.district}`;
  }, [primaryFarm]);

  const loadDashboard = useCallback(async () => {
    if (!user) return;

    setAnalyticsError("");

    try {
      const userFarms = await getFarmsByUser(user.id);
      setFarms(userFarms);

      if (userFarms.length === 0) {
        setAnalytics(null);
        return;
      }

      const cropNames = (
        await Promise.all(
          userFarms.map((farm) => getCurrentCrop(farm.id).catch(() => null)),
        )
      )
        .map((crop) => crop?.cropName)
        .filter((name): name is string => Boolean(name));

      const firstFarm = userFarms[0];
      try {
        const dashboard = await getUserDashboard({
          state: firstFarm.state,
          district: firstFarm.district,
          crops: cropNames.length > 0 ? cropNames : undefined,
          trendDays: 14,
        });
        setAnalytics(dashboard);
      } catch (err) {
        setAnalyticsError(getErrorMessage(err, "Failed to load analytics"));
        setAnalytics(null);
      }
    } catch (err) {
      setAnalyticsError(getErrorMessage(err, "Failed to refresh dashboard"));
    }
  }, [user]);

  useEffect(() => {
    if (!user) return;
    setLoading(true);
    void loadDashboard().finally(() => setLoading(false));
  }, [user, loadDashboard]);

  const handleRefresh = async () => {
    setRefreshing(true);
    try {
      await loadDashboard();
    } finally {
      setRefreshing(false);
    }
  };

  if (loading) return <Spinner className="py-20" />;

  return (
    <div className="mx-auto max-w-7xl space-y-8">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white lg:text-3xl">
            Namaste, {user?.name?.split(" ")[0]}!
          </h1>
          <p className="mt-1 text-slate-500 dark:text-slate-400">
            Your farms, market trends, and weather in one place
          </p>
        </div>
        <div className="flex flex-col gap-2 sm:flex-row sm:items-center">
          <Button
            variant="secondary"
            icon={<HiArrowPath className={`h-4 w-4 ${refreshing ? "animate-spin" : ""}`} />}
            loading={refreshing}
            onClick={() => void handleRefresh()}
          >
            Refresh
          </Button>
          <Link to="/farms/new">
            <Button icon={<HiPlus className="h-4 w-4" />}>Add Farm</Button>
          </Link>
        </div>
      </div>

      {analytics ? (
        <AnalyticsDashboardView
          data={analytics}
          title="Your farming dashboard"
          subtitle={analyticsSubtitle}
        />
      ) : analyticsError ? (
        <Card className="border-amber-200 bg-amber-50 p-5 text-amber-800 dark:border-amber-900/40 dark:bg-amber-900/20 dark:text-amber-200">
          {analyticsError}
        </Card>
      ) : (
        <Card className="p-6">
          <h2 className="text-lg font-semibold text-slate-800 dark:text-slate-100">
            Analytics will appear after you add a farm
          </h2>
          <p className="mt-2 text-sm text-slate-500">
            We use your farm district and current crops to show top mandi and crop
            price trends near you.
          </p>
          <Link to="/insights" className="mt-4 inline-block text-sm text-brand-600">
            View public insights meanwhile
          </Link>
        </Card>
      )}

      <div>
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-xl font-semibold text-slate-900 dark:text-white">
            My farms
          </h2>
          {district && state && (
            <span className="text-sm text-slate-500">
              Region: {district}, {state}
            </span>
          )}
        </div>

        {farms.length === 0 ? (
          <Card className="py-16 text-center">
            <div className="mx-auto mb-4 flex h-16 w-16 items-center justify-center rounded-2xl bg-brand-100 dark:bg-brand-900/30">
              <GiWheat className="h-8 w-8 text-brand-600 dark:text-brand-400" />
            </div>
            <h3 className="text-lg font-semibold text-slate-800 dark:text-slate-200">
              No farms yet
            </h3>
            <p className="mx-auto mt-2 max-w-sm text-sm text-slate-500">
              Add your first farm to unlock personalized crop and mandi analytics.
            </p>
            <Link to="/farms/new" className="mt-6 inline-block">
              <Button icon={<HiPlus className="h-4 w-4" />}>
                Add your first farm
              </Button>
            </Link>
          </Card>
        ) : (
          <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
            {farms.map((farm) => (
              <Link key={farm.id} to={`/farms/${farm.id}`}>
                <Card hover className="h-full">
                  <div className="mb-4 flex items-start justify-between">
                    <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-brand-100 dark:bg-brand-900/30">
                      <GiWheat className="h-5 w-5 text-brand-600 dark:text-brand-400" />
                    </div>
                    <Badge variant="success">{farm.areaAcres} acres</Badge>
                  </div>
                  <h3 className="text-lg font-semibold text-slate-800 dark:text-slate-100">
                    {farm.farmName}
                  </h3>
                  <p className="mt-1 flex items-center gap-1 text-sm text-slate-500">
                    <HiMapPin className="h-4 w-4 shrink-0" />
                    {farm.villageName}, {farm.district}
                  </p>
                  <div className="mt-4 flex items-center gap-2 border-t border-border-light pt-4 dark:border-border-dark">
                    <HiSparkles className="h-4 w-4 text-brand-500" />
                    <span className="text-xs text-slate-500">
                      {farm.preferredLanguage || "Hindi"}
                    </span>
                  </div>
                </Card>
              </Link>
            ))}
          </div>
        )}
      </div>

      {farms.length > 0 && (
        <Card className="flex flex-col items-center gap-4 p-6 sm:flex-row sm:justify-between">
          <div className="flex items-center gap-4">
            <div className="flex h-12 w-12 items-center justify-center rounded-2xl gradient-brand">
              <HiChatBubbleLeftRight className="h-6 w-6 text-white" />
            </div>
            <div>
              <h3 className="font-semibold text-slate-800 dark:text-slate-200">
                Ask Kisansathi AI
              </h3>
              <p className="text-sm text-slate-500">
                Get crop, soil, and fertilizer advice instantly
              </p>
            </div>
          </div>
          <Link to="/chat">
            <Button variant="secondary" icon={<HiSparkles className="h-4 w-4" />}>
              Open AI Advisor
            </Button>
          </Link>
        </Card>
      )}
    </div>
  );
}
