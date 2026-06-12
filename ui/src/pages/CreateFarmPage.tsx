import { useCallback, useState } from "react";
import { useNavigate } from "react-router-dom";
import { HiArrowLeft } from "react-icons/hi2";
import {
  createCrop,
  createFarm,
  createSoil,
  searchVillages,
} from "../api/farms";
import { fetchSuggestions } from "../api/suggestions";
import { useAuth } from "../context/AuthContext";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";
import { SearchAutocomplete } from "../components/ui/SearchAutocomplete";
import { CustomSelect } from "../components/ui/CustomSelect";
import { Card } from "../components/ui/Card";
import type { Season, SoilColor, Village, WaterSource } from "../types/api";

const seasons: { value: Season; label: string }[] = [
  { value: "KHARIF", label: "Kharif (Monsoon)" },
  { value: "RABI", label: "Rabi (Winter)" },
  { value: "ZAID", label: "Zaid (Summer)" },
];

const waterSources: { value: WaterSource; label: string }[] = [
  { value: "RAIN", label: "Rain" },
  { value: "CANAL", label: "Canal" },
  { value: "BOREWELL", label: "Borewell" },
  { value: "POND", label: "Pond" },
];

const soilColors: { value: SoilColor; label: string }[] = [
  { value: "BLACK", label: "Black" },
  { value: "RED", label: "Red" },
  { value: "SANDY", label: "Sandy" },
  { value: "MIXED", label: "Mixed" },
];

const languages = [
  { value: "Hindi", label: "Hindi" },
  { value: "English", label: "English" },
  { value: "Gujarati", label: "Gujarati" },
  { value: "Marathi", label: "Marathi" },
];

export function CreateFarmPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [step, setStep] = useState(1);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [villageQuery, setVillageQuery] = useState("");
  const [selectedVillage, setSelectedVillage] = useState<Village | null>(null);

  const [farm, setFarm] = useState({
    farmName: "",
    areaAcres: "",
    preferredLanguage: "Hindi",
  });

  const [crop, setCrop] = useState({
    cropName: "",
    season: "KHARIF" as Season,
    sowingMonth: "",
    waterSource: "RAIN" as WaterSource,
  });

  const [soil, setSoil] = useState({
    soilColor: "BLACK" as SoilColor,
    getsWaterlogged: false,
    lastFertilizerUsed: "",
  });

  const suggestVillages = useCallback(async (query: string) => {
    const villages = await searchVillages(query);
    return villages.map((village) => ({
      value: village.villageName,
      label: village.villageName,
      subtitle: `${village.district}, ${village.state}`,
      data: village,
    }));
  }, []);

  const suggestCrops = useCallback(
    (query: string) =>
      fetchSuggestions({
        type: "commodity",
        q: query,
        district: selectedVillage?.district,
        state: selectedVillage?.state,
      }),
    [selectedVillage],
  );

  const handleSubmit = async () => {
    if (!user || !selectedVillage) return;
    setError("");
    setLoading(true);
    try {
      const hasCoords =
        selectedVillage.latitude != null && selectedVillage.longitude != null;

      const created = await createFarm({
        userId: user.id,
        farmName: farm.farmName,
        villageName: selectedVillage.villageName,
        taluka: selectedVillage.taluka,
        district: selectedVillage.district,
        state: selectedVillage.state,
        ...(hasCoords
          ? {
              latitude: String(selectedVillage.latitude),
              longitude: String(selectedVillage.longitude),
            }
          : {}),
        areaAcres: farm.areaAcres,
        preferredLanguage: farm.preferredLanguage,
      });

      if (crop.cropName) {
        await createCrop({ farmId: created.id, ...crop });
      }

      await createSoil({ farmId: created.id, ...soil });
      navigate(`/farms/${created.id}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to create farm");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="mx-auto max-w-2xl">
      <button
        onClick={() => (step > 1 ? setStep(step - 1) : navigate("/dashboard"))}
        className="mb-6 flex items-center gap-2 text-sm text-slate-500 hover:text-slate-700 dark:hover:text-slate-300"
      >
        <HiArrowLeft className="h-4 w-4" />
        {step > 1 ? "Previous step" : "Back to farms"}
      </button>

      <div className="mb-6 flex gap-2">
        {[1, 2, 3].map((s) => (
          <div
            key={s}
            className={`h-1.5 flex-1 rounded-full transition-colors ${s <= step ? "bg-brand-500" : "bg-slate-200 dark:bg-slate-700"}`}
          />
        ))}
      </div>

      <Card>
        {step === 1 && (
          <div className="space-y-5">
            <h2 className="text-xl font-bold">Farm details</h2>
            <Input
              label="Farm Name"
              placeholder="Patel Farm"
              value={farm.farmName}
              onChange={(e) => setFarm({ ...farm, farmName: e.target.value })}
              required
            />
            <Input
              label="Area (acres)"
              placeholder="2.5"
              value={farm.areaAcres}
              onChange={(e) => setFarm({ ...farm, areaAcres: e.target.value })}
              required
            />
            <CustomSelect
              label="Preferred Language"
              options={languages}
              value={farm.preferredLanguage}
              onChange={(value) =>
                setFarm({ ...farm, preferredLanguage: value })
              }
            />
            <SearchAutocomplete
              label="Village"
              value={villageQuery}
              onValueChange={(value) => {
                setVillageQuery(value);
                setSelectedVillage(null);
              }}
              onSelect={(option) => {
                setSelectedVillage(option.data as Village);
                setVillageQuery(option.label);
              }}
              fetchSuggestions={suggestVillages}
              placeholder="Search village..."
              minChars={2}
            />
            {selectedVillage && (
              <p className="text-sm text-brand-600 dark:text-brand-400">
                Selected: {selectedVillage.villageName}, {selectedVillage.district}
              </p>
            )}
            <Button
              className="w-full"
              disabled={!farm.farmName || !farm.areaAcres || !selectedVillage}
              onClick={() => setStep(2)}
            >
              Next: Crop details
            </Button>
          </div>
        )}

        {step === 2 && (
          <div className="space-y-5">
            <h2 className="text-xl font-bold">Current crop</h2>
            <SearchAutocomplete
              label="Crop Name"
              value={crop.cropName}
              onValueChange={(value) => setCrop({ ...crop, cropName: value })}
              onSelect={(option) => setCrop({ ...crop, cropName: option.value })}
              fetchSuggestions={suggestCrops}
              placeholder="Cotton, Wheat, Rice..."
              minChars={1}
            />
            <CustomSelect
              label="Season"
              options={seasons}
              value={crop.season}
              onChange={(value) =>
                setCrop({ ...crop, season: value as Season })
              }
            />
            <Input
              label="Sowing Month"
              placeholder="June"
              value={crop.sowingMonth}
              onChange={(e) => setCrop({ ...crop, sowingMonth: e.target.value })}
            />
            <CustomSelect
              label="Water Source"
              options={waterSources}
              value={crop.waterSource}
              onChange={(value) =>
                setCrop({ ...crop, waterSource: value as WaterSource })
              }
            />
            <Button className="w-full" onClick={() => setStep(3)}>
              Next: Soil details
            </Button>
          </div>
        )}

        {step === 3 && (
          <div className="space-y-5">
            <h2 className="text-xl font-bold">Soil profile</h2>
            <CustomSelect
              label="Soil Color"
              options={soilColors}
              value={soil.soilColor}
              onChange={(value) =>
                setSoil({ ...soil, soilColor: value as SoilColor })
              }
            />
            <label className="flex items-center gap-3">
              <input
                type="checkbox"
                checked={soil.getsWaterlogged}
                onChange={(e) =>
                  setSoil({ ...soil, getsWaterlogged: e.target.checked })
                }
                className="h-4 w-4 rounded border-slate-300 text-brand-600 focus:ring-brand-500"
              />
              <span className="text-sm text-slate-700 dark:text-slate-300">
                Gets waterlogged during rains
              </span>
            </label>
            <Input
              label="Last Fertilizer Used"
              placeholder="Urea, DAP, Compost..."
              value={soil.lastFertilizerUsed}
              onChange={(e) =>
                setSoil({ ...soil, lastFertilizerUsed: e.target.value })
              }
            />

            {error && (
              <div className="rounded-xl bg-red-50 px-4 py-3 text-sm text-red-600 dark:bg-red-900/20">
                {error}
              </div>
            )}

            <Button className="w-full" loading={loading} onClick={handleSubmit}>
              Create farm
            </Button>
          </div>
        )}
      </Card>
    </div>
  );
}
