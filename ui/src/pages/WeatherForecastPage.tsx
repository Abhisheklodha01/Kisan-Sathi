import { useEffect, useMemo, useState, type ComponentType } from "react";
import { HiCloud, HiOutlineBeaker, HiOutlineSun } from "react-icons/hi2";
import { GiDroplets, GiWindSlap } from "react-icons/gi";
import { getFarmsByUser, searchVillages } from "../api/farms";
import { getWeatherForecast } from "../api/weather";
import { CustomSelect } from "../components/ui/CustomSelect";
import { Card } from "../components/ui/Card";
import { Spinner } from "../components/ui/Spinner";
import { useAuth } from "../context/AuthContext";
import { getErrorMessage } from "../utils/errors";
import type { Farm, WeatherReport } from "../types/api";

function formatDate(date: string, style: "short" | "long" = "short") {
  return new Date(date).toLocaleDateString("en-IN", {
    weekday: style === "long" ? "long" : "short",
    day: "numeric",
    month: style === "long" ? "short" : "short",
  });
}

function isToday(date: string) {
  const today = new Date();
  const value = new Date(date);
  return (
    today.getFullYear() === value.getFullYear() &&
    today.getMonth() === value.getMonth() &&
    today.getDate() === value.getDate()
  );
}

function weatherEmoji(code: number) {
  if (code === 0) return "☀️";
  if (code <= 3) return "⛅";
  if (code <= 48) return "🌫️";
  if (code <= 57) return "🌦️";
  if (code <= 67) return "🌧️";
  if (code <= 77) return "❄️";
  if (code <= 82) return "🌧️";
  if (code <= 86) return "🌨️";
  return "⛈️";
}

function formatTemp(value?: number) {
  return value === undefined || value === null ? "—" : `${value}°C`;
}

function formatMm(value?: number) {
  return value === undefined || value === null ? "—" : `${value} mm`;
}

function formatPercent(value?: number) {
  return value === undefined || value === null ? "—" : `${value}%`;
}

async function resolveVillageId(farm: Farm): Promise<number | null> {
  const villages = await searchVillages(farm.villageName);
  if (villages.length === 0) return null;

  const exact = villages.find(
    (village) =>
      village.villageName.toLowerCase() === farm.villageName.toLowerCase() &&
      village.district.toLowerCase() === farm.district.toLowerCase() &&
      village.state.toLowerCase() === farm.state.toLowerCase(),
  );

  return (exact ?? villages[0]).id;
}

export function WeatherForecastPage() {
  const { user } = useAuth();
  const [farms, setFarms] = useState<Farm[]>([]);
  const [selectedFarmId, setSelectedFarmId] = useState("");
  const [forecast, setForecast] = useState<WeatherReport[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const selectedFarm = useMemo(
    () => farms.find((farm) => String(farm.id) === selectedFarmId),
    [farms, selectedFarmId],
  );

  useEffect(() => {
    if (!user) return;
    getFarmsByUser(user.id)
      .then((userFarms) => {
        setFarms(userFarms);
        if (userFarms.length > 0) {
          setSelectedFarmId(String(userFarms[0].id));
        }
      })
      .catch((err) => setError(getErrorMessage(err, "Failed to load farms")))
      .finally(() => setLoading(false));
  }, [user]);

  useEffect(() => {
    if (!selectedFarm) {
      setForecast([]);
      return;
    }

    setLoading(true);
    setError("");

    resolveVillageId(selectedFarm)
      .then((villageId) => {
        if (!villageId) {
          throw new Error("Village not found in master data for this farm");
        }
        return getWeatherForecast(villageId);
      })
      .then(setForecast)
      .catch((err) => {
        setForecast([]);
        setError(getErrorMessage(err, "Failed to load weather forecast"));
      })
      .finally(() => setLoading(false));
  }, [selectedFarm]);

  const todayReport = forecast.find((day) => isToday(day.reportDate));
  const upcoming = forecast
    .slice()
    .sort(
      (a, b) =>
        new Date(a.reportDate).getTime() - new Date(b.reportDate).getTime(),
    );

  if (!loading && farms.length === 0) {
    return (
      <Card className="mx-auto max-w-3xl p-8 text-center">
        <HiCloud className="mx-auto mb-3 h-10 w-10 text-brand-500" />
        <h1 className="text-xl font-bold text-slate-900 dark:text-white">
          No farms yet
        </h1>
        <p className="mt-2 text-sm text-slate-500">
          Add a farm first to view weather for your village.
        </p>
      </Card>
    );
  }

  return (
    <div className="mx-auto max-w-6xl space-y-6">
      <div className="flex flex-col gap-4 lg:flex-row lg:items-end lg:justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white sm:text-3xl">
            7-day weather forecast
          </h1>
          <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
            Village-level forecast synced from Open-Meteo
          </p>
        </div>

        <CustomSelect
          label="Select farm"
          className="w-full lg:w-72"
          value={selectedFarmId}
          onChange={setSelectedFarmId}
          options={farms.map((farm) => ({
            value: String(farm.id),
            label: farm.farmName,
            description: `${farm.villageName}, ${farm.district}`,
          }))}
        />
      </div>

      {selectedFarm && (
        <Card className="p-4 sm:p-5">
          <p className="text-sm text-slate-500 dark:text-slate-400">Location</p>
          <p className="mt-1 font-semibold text-slate-900 dark:text-white">
            {selectedFarm.villageName}, {selectedFarm.taluka}, {selectedFarm.district},{" "}
            {selectedFarm.state}
          </p>
        </Card>
      )}

      {error && (
        <div className="rounded-2xl border border-red-200 bg-red-50 p-4 text-sm text-red-700 dark:border-red-900/40 dark:bg-red-900/20 dark:text-red-300">
          {error}
        </div>
      )}

      {loading ? (
        <Spinner className="py-16" />
      ) : (
        <>
          {todayReport && (
            <Card className="overflow-hidden p-0">
              <div className="bg-gradient-to-br from-brand-600 to-sky-600 p-5 text-white sm:p-6">
                <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
                  <div>
                    <p className="text-sm text-white/80">Today</p>
                    <h2 className="mt-1 text-2xl font-bold sm:text-3xl">
                      {weatherEmoji(todayReport.weatherCode)}{" "}
                      {todayReport.weatherDescription}
                    </h2>
                    <p className="mt-2 text-sm text-white/90">
                      {formatDate(todayReport.reportDate, "long")}
                    </p>
                  </div>
                  <div className="text-left sm:text-right">
                    <p className="text-4xl font-bold">
                      {formatTemp(
                        todayReport.currentTemperature ?? todayReport.temperatureMax,
                      )}
                    </p>
                    <p className="mt-1 text-sm text-white/90">
                      {formatTemp(todayReport.temperatureMin)} –{" "}
                      {formatTemp(todayReport.temperatureMax)}
                    </p>
                  </div>
                </div>
              </div>

              <div className="grid gap-3 p-4 sm:grid-cols-2 lg:grid-cols-4 sm:p-5">
                <Metric
                  icon={GiDroplets}
                  label="Rain chance"
                  value={formatPercent(todayReport.precipitationProbabilityMax)}
                />
                <Metric
                  icon={HiOutlineBeaker}
                  label="Rainfall"
                  value={formatMm(todayReport.precipitationSum)}
                />
                <Metric
                  icon={GiWindSlap}
                  label="Wind speed"
                  value={
                    todayReport.currentWindSpeed !== undefined
                      ? `${todayReport.currentWindSpeed} km/h`
                      : "—"
                  }
                />
                <Metric
                  icon={HiOutlineSun}
                  label="Humidity"
                  value={
                    todayReport.currentHumidity !== undefined
                      ? `${todayReport.currentHumidity}%`
                      : "—"
                  }
                />
              </div>
            </Card>
          )}

          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-4">
            {upcoming.map((day) => (
              <ForecastDayCard key={day.id} day={day} highlight={isToday(day.reportDate)} />
            ))}
          </div>

          {upcoming.length === 0 && !error && (
            <Card className="p-8 text-center text-slate-500">
              No forecast data yet. Run weather sync from the admin dashboard.
            </Card>
          )}
        </>
      )}
    </div>
  );
}

function Metric({
  icon: Icon,
  label,
  value,
}: {
  icon: ComponentType<{ className?: string }>;
  label: string;
  value: string;
}) {
  return (
    <div className="rounded-xl border border-border-light bg-white p-3 dark:border-border-dark dark:bg-card-dark">
      <div className="flex items-center gap-2 text-slate-500 dark:text-slate-400">
        <Icon className="h-4 w-4" />
        <span className="text-xs font-medium">{label}</span>
      </div>
      <p className="mt-2 text-lg font-semibold text-slate-900 dark:text-white">
        {value}
      </p>
    </div>
  );
}

function ForecastDayCard({
  day,
  highlight,
}: {
  day: WeatherReport;
  highlight: boolean;
}) {
  return (
    <Card
      className={`p-4 ${highlight ? "ring-2 ring-brand-500 ring-offset-2 dark:ring-offset-navy-900" : ""}`}
    >
      <div className="flex items-start justify-between gap-3">
        <div>
          <p className="text-sm font-semibold text-slate-900 dark:text-white">
            {formatDate(day.reportDate, "long")}
          </p>
          {highlight && (
            <span className="mt-1 inline-block rounded-full bg-brand-100 px-2 py-0.5 text-xs font-medium text-brand-700 dark:bg-brand-900/40 dark:text-brand-300">
              Today
            </span>
          )}
        </div>
        <span className="text-2xl">{weatherEmoji(day.weatherCode)}</span>
      </div>

      <p className="mt-3 font-medium text-slate-800 dark:text-slate-100">
        {day.weatherDescription}
      </p>

      <div className="mt-4 space-y-2 text-sm">
        <Row label="High / Low" value={`${formatTemp(day.temperatureMax)} / ${formatTemp(day.temperatureMin)}`} />
        <Row label="Rain chance" value={formatPercent(day.precipitationProbabilityMax)} />
        <Row label="Rainfall" value={formatMm(day.precipitationSum)} />
        {highlight && day.currentWindSpeed !== undefined && (
          <Row label="Wind" value={`${day.currentWindSpeed} km/h`} />
        )}
        {highlight && day.currentHumidity !== undefined && (
          <Row label="Humidity" value={`${day.currentHumidity}%`} />
        )}
        {highlight && day.currentPrecipitation !== undefined && (
          <Row label="Current rain" value={formatMm(day.currentPrecipitation)} />
        )}
      </div>
    </Card>
  );
}

function Row({ label, value }: { label: string; value: string }) {
  return (
    <div className="flex items-center justify-between gap-3">
      <span className="text-slate-500 dark:text-slate-400">{label}</span>
      <span className="font-medium text-slate-800 dark:text-slate-100">{value}</span>
    </div>
  );
}
