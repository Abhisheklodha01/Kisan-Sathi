import type { ReactNode } from "react";
import {
  CartesianGrid,
  Legend,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import {
  HiArrowTrendingUp,
  HiCloud,
  HiShoppingCart,
  HiSun,
} from "react-icons/hi2";
import type { AnalyticsDashboard } from "../../types/api";
import { Card } from "../ui/Card";
import { Badge } from "../ui/Badge";

type Props = {
  data: AnalyticsDashboard;
  title: string;
  subtitle: string;
};

const chartColors = ["#16a34a", "#2563eb", "#d97706", "#7c3aed", "#dc2626"];

function formatDate(value: string) {
  return new Date(value).toLocaleDateString("en-IN", {
    day: "numeric",
    month: "short",
  });
}

function formatPrice(value?: number) {
  if (value == null) return "—";
  return `₹${value.toLocaleString("en-IN", { maximumFractionDigits: 0 })}/q`;
}

export function AnalyticsDashboardView({ data, title, subtitle }: Props) {
  const cropChartData = mergeTrends(
    data.topCrops.map((crop) => ({
      key: crop.commodity,
      points: crop.trend,
    })),
  );

  const mandiChartData = mergeTrends(
    data.topMandis.map((mandi) => ({
      key: mandi.marketName,
      points: mandi.trend,
    })),
  );

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white lg:text-3xl">
          {title}
        </h1>
        <p className="mt-1 text-slate-500 dark:text-slate-400">{subtitle}</p>
        {data.latestPriceDate ? (
          <p className="mt-2 text-sm text-brand-600 dark:text-brand-400">
            Latest mandi prices as of {formatDate(data.latestPriceDate)}
            {data.district ? ` · ${data.district}` : ""}
            {data.state ? `, ${data.state}` : ""}
          </p>
        ) : (
          <p className="mt-2 text-sm text-amber-700 dark:text-amber-300">
            No mandi price data synced yet for this region. Ask an admin to run market
            data sync, then refresh.
          </p>
        )}
      </div>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard
          icon={<HiShoppingCart className="h-5 w-5" />}
          label="Top mandis tracked"
          value={String(data.topMandis.length)}
        />
        <StatCard
          icon={<HiArrowTrendingUp className="h-5 w-5" />}
          label="Top crops tracked"
          value={String(data.topCrops.length)}
        />
        <StatCard
          icon={<HiSun className="h-5 w-5" />}
          label="Avg max temp today"
          value={
            data.weatherSummary?.avgTemperatureMax != null
              ? `${data.weatherSummary.avgTemperatureMax}°C`
              : "—"
          }
        />
        <StatCard
          icon={<HiCloud className="h-5 w-5" />}
          label="Villages with weather"
          value={String(data.weatherSummary?.villageReportCount ?? 0)}
        />
      </div>

      <div className="grid gap-6 xl:grid-cols-2">
        <Card className="p-5">
          <div className="mb-4 flex items-center justify-between">
            <h2 className="text-lg font-semibold text-slate-800 dark:text-slate-100">
              Top 5 crops · modal price trend
            </h2>
            <Badge variant="info">₹/quintal</Badge>
          </div>
          {cropChartData.length > 0 ? (
            <div className="h-72">
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={cropChartData}>
                  <CartesianGrid strokeDasharray="3 3" opacity={0.2} />
                  <XAxis dataKey="date" tickFormatter={formatDate} fontSize={12} />
                  <YAxis fontSize={12} />
                  <Tooltip
                    formatter={(value) => formatPrice(Number(value))}
                    labelFormatter={(label) => formatDate(String(label))}
                  />
                  <Legend />
                  {data.topCrops.map((crop, index) => (
                    <Line
                      key={crop.commodity}
                      type="monotone"
                      dataKey={crop.commodity}
                      stroke={chartColors[index % chartColors.length]}
                      strokeWidth={2}
                      dot={false}
                    />
                  ))}
                </LineChart>
              </ResponsiveContainer>
            </div>
          ) : (
            <EmptyChart message="No crop price trends available yet." />
          )}
        </Card>

        <Card className="p-5">
          <div className="mb-4 flex items-center justify-between">
            <h2 className="text-lg font-semibold text-slate-800 dark:text-slate-100">
              Top 5 mandis · modal price trend
            </h2>
            <Badge variant="info">₹/quintal</Badge>
          </div>
          {mandiChartData.length > 0 ? (
            <div className="h-72">
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={mandiChartData}>
                  <CartesianGrid strokeDasharray="3 3" opacity={0.2} />
                  <XAxis dataKey="date" tickFormatter={formatDate} fontSize={12} />
                  <YAxis fontSize={12} />
                  <Tooltip
                    formatter={(value) => formatPrice(Number(value))}
                    labelFormatter={(label) => formatDate(String(label))}
                  />
                  <Legend />
                  {data.topMandis.map((mandi, index) => (
                    <Line
                      key={`${mandi.marketName}-${mandi.district}`}
                      type="monotone"
                      dataKey={mandi.marketName}
                      stroke={chartColors[index % chartColors.length]}
                      strokeWidth={2}
                      dot={false}
                    />
                  ))}
                </LineChart>
              </ResponsiveContainer>
            </div>
          ) : (
            <EmptyChart message="No mandi price trends available yet." />
          )}
        </Card>
      </div>

      <div className="grid gap-6 xl:grid-cols-2">
        <RankingTable
          title="Top mandis by activity"
          headers={["Mandi", "District", "Avg modal", "Records"]}
          rows={data.topMandis.map((mandi) => [
            mandi.marketName,
            mandi.district,
            formatPrice(mandi.avgModalPrice),
            String(mandi.recordCount),
          ])}
        />
        <RankingTable
          title="Top crops by activity"
          headers={["Crop", "Avg modal", "Records"]}
          rows={data.topCrops.map((crop) => [
            crop.commodity,
            formatPrice(crop.avgModalPrice),
            String(crop.recordCount),
          ])}
        />
      </div>
    </div>
  );
}

function StatCard({
  icon,
  label,
  value,
}: {
  icon: ReactNode;
  label: string;
  value: string;
}) {
  return (
    <Card className="p-4">
      <div className="mb-3 flex h-10 w-10 items-center justify-center rounded-xl bg-brand-100 text-brand-700 dark:bg-brand-900/30 dark:text-brand-300">
        {icon}
      </div>
      <p className="text-sm text-slate-500 dark:text-slate-400">{label}</p>
      <p className="mt-1 text-2xl font-bold text-slate-900 dark:text-white">
        {value}
      </p>
    </Card>
  );
}

function RankingTable({
  title,
  headers,
  rows,
}: {
  title: string;
  headers: string[];
  rows: string[][];
}) {
  return (
    <Card className="overflow-hidden p-0">
      <div className="border-b border-border-light px-5 py-4 dark:border-border-dark">
        <h2 className="text-lg font-semibold text-slate-800 dark:text-slate-100">
          {title}
        </h2>
      </div>
      {rows.length > 0 ? (
        <div className="overflow-x-auto">
          <table className="min-w-full text-sm">
            <thead className="bg-muted-light text-left text-slate-500 dark:bg-muted-dark dark:text-slate-400">
              <tr>
                {headers.map((header) => (
                  <th key={header} className="px-5 py-3 font-medium">
                    {header}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {rows.map((row, index) => (
                <tr
                  key={`${title}-${index}`}
                  className="border-t border-border-light dark:border-border-dark"
                >
                  {row.map((cell, cellIndex) => (
                    <td
                      key={`${title}-${index}-${cellIndex}`}
                      className="px-5 py-3 text-slate-700 dark:text-slate-200"
                    >
                      {cell}
                    </td>
                  ))}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : (
        <div className="px-5 py-8 text-sm text-slate-500">No data available.</div>
      )}
    </Card>
  );
}

function EmptyChart({ message }: { message: string }) {
  return (
    <div className="flex h-72 items-center justify-center rounded-xl border border-dashed border-border-light text-sm text-slate-500 dark:border-border-dark">
      {message}
    </div>
  );
}

function mergeTrends(
  series: { key: string; points: { date: string; avgModalPrice: number }[] }[],
) {
  const map = new Map<string, Record<string, string | number>>();

  for (const item of series) {
    for (const point of item.points) {
      const existing = map.get(point.date) ?? { date: point.date };
      existing[item.key] = point.avgModalPrice;
      map.set(point.date, existing);
    }
  }

  return Array.from(map.values()).sort(
    (a, b) => new Date(String(a.date)).getTime() - new Date(String(b.date)).getTime(),
  );
}
