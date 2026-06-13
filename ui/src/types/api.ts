export type ApiResponse<T> = {
  code: number;
  message: string;
  data: T | null;
  access_token?: string;
};

export type Season = "KHARIF" | "RABI" | "ZAID";
export type WaterSource = "RAIN" | "CANAL" | "BOREWELL" | "POND";
export type SoilColor = "BLACK" | "RED" | "SANDY" | "MIXED";

export type User = {
  id: number;
  name: string;
  email: string;
  phoneNumber: string;
  role: string;
  status: string;
  createdAt: string;
  updatedAt: string;
};

export type Farm = {
  id: number;
  userId: number;
  farmName: string;
  villageName: string;
  taluka: string;
  district: string;
  state: string;
  latitude: string | null;
  longitude: string | null;
  areaAcres: string;
  preferredLanguage: string;
  createdAt: string;
  updatedAt: string;
};

export type FarmCrop = {
  id: number;
  farmId: number;
  cropName: string;
  season: Season;
  sowingMonth: string;
  waterSource: WaterSource;
  isCurrent: boolean;
  createdAt: string;
  updatedAt: string;
};

export type FarmSoil = {
  id: number;
  farmId: number;
  soilColor: SoilColor;
  soilTypeDerived: string;
  getsWaterlogged: boolean;
  lastFertilizerUsed: string;
  createdAt: string;
  updatedAt: string;
};

export type WeatherReport = {
  id: number;
  villageId: number;
  reportDate: string;
  weatherCode: number;
  weatherDescription: string;
  temperatureMax?: number;
  temperatureMin?: number;
  precipitationSum?: number;
  precipitationProbabilityMax?: number;
  currentTemperature?: number;
  currentHumidity?: number;
  currentWindSpeed?: number;
  currentPrecipitation?: number;
  fetchedAt?: string;
};

export type Village = {
  id: number;
  villageName: string;
  taluka: string;
  district: string;
  state: string;
  latitude: number | null;
  longitude: number | null;
  typicalSoilTypes: string[];
};

export type ChatMessage = {
  id: string;
  role: "user" | "assistant";
  content: string;
  timestamp: Date;
};

export type PriceTrendPoint = {
  date: string;
  avgModalPrice: number;
};

export type TopMandi = {
  marketName: string;
  district: string;
  avgModalPrice: number;
  recordCount: number;
  trend: PriceTrendPoint[];
};

export type TopCrop = {
  commodity: string;
  avgModalPrice: number;
  recordCount: number;
  trend: PriceTrendPoint[];
};

export type WeatherSummary = {
  reportDate: string;
  state?: string;
  district?: string;
  avgTemperatureMax?: number;
  avgTemperatureMin?: number;
  avgPrecipitation?: number;
  villageReportCount: number;
};

export type AnalyticsDashboard = {
  latestPriceDate?: string | null;
  state?: string;
  district?: string;
  topMandis: TopMandi[];
  topCrops: TopCrop[];
  weatherSummary?: WeatherSummary;
};

export type AdminDashboardStats = {
  totalUsers: number;
  totalFarmers: number;
  totalAdmins: number;
  totalFarms: number;
  totalFarmCrops: number;
  totalFarmSoils: number;
  totalVillages: number;
  totalMarkets: number;
  totalMarketPrices: number;
  totalWeatherReports: number;
  totalCropRevenueHistory: number;
  latestMarketPriceDate?: string;
};

export type AdminUserSummary = {
  id: number;
  name: string;
  email: string;
  phoneNumber: string;
  role: string;
  status: string;
  createdAt: string;
};

export type AdminFarmSummary = {
  id: number;
  farmName: string;
  villageName: string;
  district: string;
  state: string;
  areaAcres: string;
  ownerName: string;
};

export type AdminVillageSummary = {
  id: number;
  villageName: string;
  taluka: string;
  district: string;
  state: string;
};

export type AdminMarketSummary = {
  id: number;
  state: string;
  district: string;
  marketName: string;
};

export type AdminDashboard = {
  stats: AdminDashboardStats;
  recentUsers: AdminUserSummary[];
  recentFarms: AdminFarmSummary[];
  recentVillages: AdminVillageSummary[];
  recentMarkets: AdminMarketSummary[];
};

export type AdminFarmCropSummary = {
  id: number;
  farmId: number;
  farmName: string;
  cropName: string;
  season: string;
  sowingMonth: string;
  waterSource: string;
  current: boolean;
};

export type AdminMarketPriceSummary = {
  id: number;
  state: string;
  district: string;
  marketName: string;
  commodity: string;
  variety: string;
  modalPrice: number;
  priceDate: string;
};

export type AdminWeatherReportSummary = {
  id: number;
  villageId: number;
  villageName: string;
  district: string;
  state: string;
  reportDate: string;
  weatherDescription: string;
  temperatureMax?: number;
  temperatureMin?: number;
  precipitationSum?: number;
};

export type SyncJobResponse = {
  job: string;
  status: string;
  totalRecordsFetched?: number;
  uniqueRecords?: number;
  insertedRecords?: number;
  failedRecords?: number;
  executionTimeMs?: number;
};

export type AdminCropRevenueSummary = {
  id: number;
  farmId: number;
  farmName: string;
  cropName: string;
  season: string;
  harvestMonth: string;
  revenue: number;
};
