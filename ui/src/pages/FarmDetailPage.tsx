import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import {
  HiArrowLeft,
  HiChatBubbleLeftRight,
  HiMapPin,
  HiTrash,
} from "react-icons/hi2";
import { GiPlantRoots, GiWheat } from "react-icons/gi";
import {
  deleteFarm,
  getCurrentCrop,
  getFarm,
  getSoilByFarm,
} from "../api/farms";
import { Badge } from "../components/ui/Badge";
import { Button } from "../components/ui/Button";
import { Card } from "../components/ui/Card";
import { Spinner } from "../components/ui/Spinner";
import type { Farm, FarmCrop, FarmSoil } from "../types/api";

export function FarmDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [farm, setFarm] = useState<Farm | null>(null);
  const [crop, setCrop] = useState<FarmCrop | null>(null);
  const [soil, setSoil] = useState<FarmSoil | null>(null);
  const [loading, setLoading] = useState(true);
  const [deleting, setDeleting] = useState(false);

  useEffect(() => {
    if (!id) return;
    const farmId = Number(id);
    Promise.all([
      getFarm(farmId),
      getCurrentCrop(farmId),
      getSoilByFarm(farmId),
    ])
      .then(([f, c, s]) => {
        setFarm(f);
        setCrop(c);
        setSoil(s);
      })
      .finally(() => setLoading(false));
  }, [id]);

  const handleDelete = async () => {
    if (!farm || !confirm("Delete this farm? This cannot be undone.")) return;
    setDeleting(true);
    try {
      await deleteFarm(farm.id);
      navigate("/dashboard");
    } catch {
      setDeleting(false);
    }
  };

  if (loading) return <Spinner className="py-20" />;
  if (!farm) {
    return (
      <div className="text-center py-20">
        <p className="text-slate-500">Farm not found</p>
        <Link to="/dashboard" className="mt-4 inline-block text-brand-600">
          Back to farms
        </Link>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-4xl">
      <button
        onClick={() => navigate("/dashboard")}
        className="mb-6 flex items-center gap-2 text-sm text-slate-500 hover:text-slate-700 dark:hover:text-slate-300"
      >
        <HiArrowLeft className="h-4 w-4" />
        Back to farms
      </button>

      <div className="mb-8 flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div className="flex items-start gap-4">
          <div className="flex h-14 w-14 items-center justify-center rounded-2xl gradient-brand shadow-lg shadow-brand-600/30">
            <GiWheat className="h-7 w-7 text-white" />
          </div>
          <div>
            <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
              {farm.farmName}
            </h1>
            <p className="mt-1 flex items-center gap-1 text-slate-500">
              <HiMapPin className="h-4 w-4" />
              {farm.villageName}, {farm.taluka}, {farm.district}, {farm.state}
            </p>
            <div className="mt-2 flex flex-wrap gap-2">
              <Badge variant="success">{farm.areaAcres} acres</Badge>
              <Badge variant="info">{farm.preferredLanguage}</Badge>
            </div>
          </div>
        </div>
        <div className="flex gap-2">
          <Link to={`/chat?farmId=${farm.id}`}>
            <Button icon={<HiChatBubbleLeftRight className="h-4 w-4" />}>
              Ask AI
            </Button>
          </Link>
          <Button
            variant="danger"
            size="sm"
            loading={deleting}
            icon={<HiTrash className="h-4 w-4" />}
            onClick={handleDelete}
          >
            Delete
          </Button>
        </div>
      </div>

      <div className="grid gap-5 md:grid-cols-2">
        <Card>
          <div className="mb-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-amber-100 dark:bg-amber-900/30">
              <GiWheat className="h-5 w-5 text-amber-600 dark:text-amber-400" />
            </div>
            <h3 className="font-semibold text-slate-800 dark:text-slate-200">
              Current Crop
            </h3>
          </div>
          {crop ? (
            <dl className="space-y-3 text-sm">
              <div className="flex justify-between">
                <dt className="text-slate-500">Crop</dt>
                <dd className="font-medium">{crop.cropName}</dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-slate-500">Season</dt>
                <dd>
                  <Badge variant="warning">{crop.season}</Badge>
                </dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-slate-500">Sowing</dt>
                <dd className="font-medium">{crop.sowingMonth}</dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-slate-500">Water</dt>
                <dd className="font-medium">{crop.waterSource}</dd>
              </div>
            </dl>
          ) : (
            <p className="text-sm text-slate-500">No crop recorded yet</p>
          )}
        </Card>

        <Card>
          <div className="mb-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-earth-400/20">
              <GiPlantRoots className="h-5 w-5 text-earth-500" />
            </div>
            <h3 className="font-semibold text-slate-800 dark:text-slate-200">
              Soil Profile
            </h3>
          </div>
          {soil ? (
            <dl className="space-y-3 text-sm">
              <div className="flex justify-between">
                <dt className="text-slate-500">Color</dt>
                <dd className="font-medium">{soil.soilColor}</dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-slate-500">Type</dt>
                <dd className="font-medium">{soil.soilTypeDerived}</dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-slate-500">Waterlogged</dt>
                <dd className="font-medium">
                  {soil.getsWaterlogged ? "Yes" : "No"}
                </dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-slate-500">Last fertilizer</dt>
                <dd className="font-medium">
                  {soil.lastFertilizerUsed || "—"}
                </dd>
              </div>
            </dl>
          ) : (
            <p className="text-sm text-slate-500">No soil record yet</p>
          )}
        </Card>
      </div>
    </div>
  );
}
