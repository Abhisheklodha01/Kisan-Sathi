import { useState } from "react";
import { Button } from "../ui/Button";
import { Input } from "../ui/Input";
import { CustomSelect } from "../ui/CustomSelect";
import { soilColors } from "./farmSoilOptions";
import type { FarmSoil, SoilColor } from "../../types/api";

type Props = {
  soil?: FarmSoil | null;
  onCancel: () => void;
  onSaved: (soil: FarmSoil) => void;
  onSubmit: (payload: {
    soilColor: SoilColor;
    getsWaterlogged: boolean;
    lastFertilizerUsed: string;
  }) => Promise<FarmSoil>;
};

export function FarmSoilForm({ soil, onCancel, onSaved, onSubmit }: Props) {
  const [form, setForm] = useState({
    soilColor: (soil?.soilColor ?? "BLACK") as SoilColor,
    getsWaterlogged: soil?.getsWaterlogged ?? false,
    lastFertilizerUsed: soil?.lastFertilizerUsed ?? "",
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleSave = async () => {
    setError("");
    setLoading(true);
    try {
      const saved = await onSubmit({
        soilColor: form.soilColor,
        getsWaterlogged: form.getsWaterlogged,
        lastFertilizerUsed: form.lastFertilizerUsed.trim(),
      });
      onSaved(saved);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to save soil profile");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-4 border-t border-border-light pt-4 dark:border-border-dark">
      <CustomSelect
        label="Soil Color"
        options={soilColors}
        value={form.soilColor}
        onChange={(value) =>
          setForm({ ...form, soilColor: value as SoilColor })
        }
      />
      <label className="flex items-center gap-3">
        <input
          type="checkbox"
          checked={form.getsWaterlogged}
          onChange={(e) =>
            setForm({ ...form, getsWaterlogged: e.target.checked })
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
        value={form.lastFertilizerUsed}
        onChange={(e) =>
          setForm({ ...form, lastFertilizerUsed: e.target.value })
        }
      />

      {error && (
        <p className="text-sm text-red-600 dark:text-red-400">{error}</p>
      )}

      <div className="flex gap-2">
        <Button className="flex-1" loading={loading} onClick={() => void handleSave()}>
          {soil ? "Update soil" : "Save soil"}
        </Button>
        <Button variant="secondary" onClick={onCancel} disabled={loading}>
          Cancel
        </Button>
      </div>
    </div>
  );
}
