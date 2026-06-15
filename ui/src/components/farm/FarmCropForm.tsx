import { useCallback, useState } from "react";
import { fetchSuggestions } from "../../api/suggestions";
import { Button } from "../ui/Button";
import { Input } from "../ui/Input";
import { SearchAutocomplete } from "../ui/SearchAutocomplete";
import { CustomSelect } from "../ui/CustomSelect";
import { cropSeasons, cropWaterSources } from "./farmCropOptions";
import type { Farm, FarmCrop, Season, WaterSource } from "../../types/api";

type Props = {
  farm: Farm;
  crop?: FarmCrop | null;
  onCancel: () => void;
  onSaved: (crop: FarmCrop) => void;
  onSubmit: (payload: {
    cropName: string;
    season: Season;
    sowingMonth: string;
    waterSource: WaterSource;
  }) => Promise<FarmCrop>;
};

export function FarmCropForm({ farm, crop, onCancel, onSaved, onSubmit }: Props) {
  const [form, setForm] = useState({
    cropName: crop?.cropName ?? "",
    season: (crop?.season ?? "KHARIF") as Season,
    sowingMonth: crop?.sowingMonth ?? "",
    waterSource: (crop?.waterSource ?? "RAIN") as WaterSource,
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const suggestCrops = useCallback(
    (query: string) =>
      fetchSuggestions({
        type: "commodity",
        q: query,
        district: farm.district,
        state: farm.state,
      }),
    [farm.district, farm.state],
  );

  const handleSave = async () => {
    if (!form.cropName.trim() || !form.sowingMonth.trim()) {
      setError("Crop name and sowing month are required");
      return;
    }

    setError("");
    setLoading(true);
    try {
      const saved = await onSubmit({
        cropName: form.cropName.trim(),
        season: form.season,
        sowingMonth: form.sowingMonth.trim(),
        waterSource: form.waterSource,
      });
      onSaved(saved);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to save crop");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-4 border-t border-border-light pt-4 dark:border-border-dark">
      <SearchAutocomplete
        label="Crop Name"
        value={form.cropName}
        onValueChange={(value) => setForm({ ...form, cropName: value })}
        onSelect={(option) => setForm({ ...form, cropName: option.value })}
        fetchSuggestions={suggestCrops}
        placeholder="Cotton, Wheat, Rice..."
        minChars={1}
      />
      <CustomSelect
        label="Season"
        options={cropSeasons}
        value={form.season}
        onChange={(value) => setForm({ ...form, season: value as Season })}
      />
      <Input
        label="Sowing Month"
        placeholder="June"
        value={form.sowingMonth}
        onChange={(e) => setForm({ ...form, sowingMonth: e.target.value })}
      />
      <CustomSelect
        label="Water Source"
        options={cropWaterSources}
        value={form.waterSource}
        onChange={(value) =>
          setForm({ ...form, waterSource: value as WaterSource })
        }
      />

      {error && (
        <p className="text-sm text-red-600 dark:text-red-400">{error}</p>
      )}

      <div className="flex gap-2">
        <Button className="flex-1" loading={loading} onClick={() => void handleSave()}>
          {crop ? "Update crop" : "Save crop"}
        </Button>
        <Button variant="secondary" onClick={onCancel} disabled={loading}>
          Cancel
        </Button>
      </div>
    </div>
  );
}
