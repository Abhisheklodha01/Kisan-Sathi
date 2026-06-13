import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { GiWheat } from "react-icons/gi";
import { HiArrowRight } from "react-icons/hi2";
import { getPublicDashboard } from "../api/analytics";
import { fetchSuggestions } from "../api/suggestions";
import { AnalyticsDashboardView } from "../components/dashboard/AnalyticsDashboardView";
import { Button } from "../components/ui/Button";
import { SearchAutocomplete } from "../components/ui/SearchAutocomplete";
import { Spinner } from "../components/ui/Spinner";
import { ThemeToggle } from "../components/ThemeToggle";
import { useAuth } from "../context/AuthContext";
import { getErrorMessage } from "../utils/errors";
import type { AnalyticsDashboard } from "../types/api";

export function PublicInsightsPage() {
  const { isAuthenticated, isReady } = useAuth();
  const [state, setState] = useState("Maharashtra");
  const [district, setDistrict] = useState("");
  const [data, setData] = useState<AnalyticsDashboard | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadDashboard = async (nextState = state, nextDistrict = district) => {
    setLoading(true);
    setError("");
    try {
      const dashboard = await getPublicDashboard({
        state: nextState || undefined,
        district: nextDistrict || undefined,
        trendDays: 14,
      });
      setData(dashboard);
    } catch (err) {
      setError(getErrorMessage(err, "Failed to load public insights"));
      setData(null);
    } finally {
      setLoading(false);
    }
  };

  const suggestStates = useCallback(
    (query: string) => fetchSuggestions({ type: "state", q: query }),
    [],
  );

  const suggestDistricts = useCallback(
    (query: string) =>
      fetchSuggestions({
        type: "district",
        q: query,
        state: state || undefined,
      }),
    [state],
  );

  useEffect(() => {
    void loadDashboard();
  }, []);

  return (
    <div className="min-h-screen gradient-mesh">
      <header className="sticky top-0 z-50 border-b border-border-light bg-white/80 backdrop-blur-xl dark:border-border-dark dark:bg-navy-900/80">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-4 lg:px-8">
          <Link to="/" className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl gradient-brand shadow-lg shadow-brand-600/30">
              <GiWheat className="h-5 w-5 text-white" />
            </div>
            <div>
              <p className="text-lg font-bold text-slate-900 dark:text-white">
                Kisansathi Insights
              </p>
              <p className="text-xs text-slate-500">Public market & weather analytics</p>
            </div>
          </Link>
          <div className="flex items-center gap-2 sm:gap-3">
            <ThemeToggle />
            {isReady && isAuthenticated ? (
              <Link to="/dashboard">
                <Button size="sm" icon={<HiArrowRight className="h-4 w-4" />}>
                  Get started
                </Button>
              </Link>
            ) : (
              <>
                <Link to="/login" className="hidden sm:block">
                  <Button variant="secondary" size="sm">
                    Sign in
                  </Button>
                </Link>
                <Link
                  to="/login"
                  className="rounded-lg px-2 py-1.5 text-sm font-medium text-slate-600 hover:text-brand-600 sm:hidden dark:text-slate-300"
                >
                  Sign in
                </Link>
                <Link to="/register">
                  <Button size="sm" icon={<HiArrowRight className="h-4 w-4" />}>
                    Get started
                  </Button>
                </Link>
              </>
            )}
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-4 py-8 lg:px-8">
        <div className="mb-6 grid gap-4 rounded-2xl border border-border-light bg-white/80 p-4 dark:border-border-dark dark:bg-navy-800/80 sm:grid-cols-[1fr_1fr_auto]">
          <SearchAutocomplete
            label="State"
            value={state}
            onValueChange={setState}
            onSelect={(option) => setState(option.value)}
            fetchSuggestions={suggestStates}
            placeholder="Type state name..."
            minChars={1}
          />
          <SearchAutocomplete
            label="District (optional)"
            value={district}
            onValueChange={setDistrict}
            onSelect={(option) => setDistrict(option.value)}
            fetchSuggestions={suggestDistricts}
            placeholder="Type district name..."
            minChars={1}
          />
          <div className="flex items-end">
            <Button onClick={() => void loadDashboard()} className="w-full sm:w-auto">
              Apply filters
            </Button>
          </div>
        </div>

        {loading ? (
          <Spinner className="py-20" />
        ) : error ? (
          <div className="rounded-2xl border border-red-200 bg-red-50 p-6 text-red-700 dark:border-red-900/40 dark:bg-red-900/20 dark:text-red-300">
            {error}
          </div>
        ) : data ? (
          <AnalyticsDashboardView
            data={data}
            title="Market & weather insights"
            subtitle="Top mandis and crops with modal price trends from government APMC data"
          />
        ) : null}
      </main>
    </div>
  );
}
