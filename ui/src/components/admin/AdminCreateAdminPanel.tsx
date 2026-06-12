import { useState } from "react";
import { HiUserPlus } from "react-icons/hi2";
import { createAdminUser } from "../../api/users";
import { Button } from "../ui/Button";
import { Card } from "../ui/Card";
import { Input } from "../ui/Input";
import { getErrorMessage } from "../../utils/errors";

export function AdminCreateAdminPanel() {
  const [form, setForm] = useState({
    name: "",
    email: "",
    phoneNumber: "",
    password: "",
  });
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError("");
    setMessage("");
    try {
      await createAdminUser(form);
      setMessage("Admin user created successfully.");
      setForm({ name: "", email: "", phoneNumber: "", password: "" });
    } catch (err) {
      setError(getErrorMessage(err, "Failed to create admin user."));
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card className="p-6">
      <div className="mb-4">
        <h2 className="text-lg font-semibold text-slate-900 dark:text-white">
          Create admin user
        </h2>
        <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
          Only existing admins can create new admin accounts.
        </p>
      </div>

      <form onSubmit={handleSubmit} className="grid gap-4 md:grid-cols-2">
        <Input
          label="Full name"
          value={form.name}
          onChange={(e) => setForm({ ...form, name: e.target.value })}
          required
        />
        <Input
          label="Email"
          type="email"
          value={form.email}
          onChange={(e) => setForm({ ...form, email: e.target.value })}
          required
        />
        <Input
          label="Phone number"
          maxLength={10}
          value={form.phoneNumber}
          onChange={(e) =>
            setForm({ ...form, phoneNumber: e.target.value.replace(/\D/g, "") })
          }
          required
        />
        <Input
          label="Password"
          type="password"
          minLength={8}
          value={form.password}
          onChange={(e) => setForm({ ...form, password: e.target.value })}
          required
        />
        <div className="md:col-span-2 flex flex-col gap-3">
          {error && (
            <div className="rounded-xl bg-red-50 px-4 py-3 text-sm text-red-600 dark:bg-red-900/20 dark:text-red-400">
              {error}
            </div>
          )}
          {message && (
            <div className="rounded-xl bg-emerald-50 px-4 py-3 text-sm text-emerald-700 dark:bg-emerald-900/20 dark:text-emerald-300">
              {message}
            </div>
          )}
          <Button
            type="submit"
            loading={loading}
            icon={<HiUserPlus className="h-4 w-4" />}
            className="w-fit"
          >
            Create admin
          </Button>
        </div>
      </form>
    </Card>
  );
}
