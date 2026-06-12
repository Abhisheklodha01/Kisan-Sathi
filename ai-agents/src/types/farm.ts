export type Season = "KHARIF" | "RABI" | "ZAID";

export type WaterSource = "RAIN" | "CANAL" | "BOREWELL" | "POND";

export type SoilColor = "BLACK" | "RED" | "SANDY" | "MIXED";

export type Farm = {
  id: number;
  userId: number;
  farmName: string;
  villageName: string;
  taluka: string;
  district: string;
  state: string;
  latitude: string;
  longitude: string;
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

export type FarmContext = {
  farm: Farm;
  currentCrop: FarmCrop | null;
  soil: FarmSoil | null;
};
