import type { Season, WaterSource } from "../../types/api";

export const cropSeasons: { value: Season; label: string }[] = [
  { value: "KHARIF", label: "Kharif (Monsoon)" },
  { value: "RABI", label: "Rabi (Winter)" },
  { value: "ZAID", label: "Zaid (Summer)" },
];

export const cropWaterSources: { value: WaterSource; label: string }[] = [
  { value: "RAIN", label: "Rain" },
  { value: "CANAL", label: "Canal" },
  { value: "BOREWELL", label: "Borewell" },
  { value: "POND", label: "Pond" },
];
