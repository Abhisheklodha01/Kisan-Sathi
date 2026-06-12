import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { HiArrowLeft, HiLockClosed } from "react-icons/hi2";
import { GiWheat } from "react-icons/gi";
import { useAuth } from "../context/AuthContext";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";
import { ThemeToggle } from "../components/ThemeToggle";
import { getErrorMessage } from "../utils/errors";

export function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      const user = await login(email, password);
      navigate(user.role?.toUpperCase() === "ADMIN" ? "/admin" : "/dashboard");
    } catch (err) {
      setError(getErrorMessage(err, "Login failed. Please try again."));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex min-h-screen">
      <div className="relative hidden w-1/2 gradient-brand lg:flex lg:flex-col lg:justify-between lg:p-12">
        <div className="flex items-center gap-3">
          <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-white/20 backdrop-blur">
            <GiWheat className="h-7 w-7 text-white" />
          </div>
          <span className="text-2xl font-bold text-white">Kisansathi</span>
        </div>
        <div>
          <h1 className="text-4xl font-bold leading-tight text-white">
            Your smart farming
            <br />
            companion
          </h1>
          <p className="mt-4 max-w-md text-lg text-white/80">
            Get personalized crop advice, soil insights, and AI-powered guidance
            for your farms.
          </p>
        </div>
        <p className="text-sm text-white/60">
          Empowering Indian farmers with technology
        </p>
      </div>

      <div className="relative flex flex-1 flex-col justify-center bg-white px-6 py-12 dark:bg-navy-900 lg:px-16">
        <div className="absolute left-4 top-4">
          <Link
            to="/"
            className="inline-flex items-center gap-2 rounded-xl px-3 py-2 text-sm text-slate-500 transition-colors hover:bg-slate-100 hover:text-slate-700 dark:hover:bg-slate-800 dark:hover:text-slate-200"
          >
            <HiArrowLeft className="h-4 w-4" />
            Back
          </Link>
        </div>
        <div className="absolute right-4 top-4">
          <ThemeToggle />
        </div>

        <div className="mx-auto w-full max-w-md">
          <div className="mb-8 lg:hidden">
            <div className="mb-4 flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl gradient-brand">
                <GiWheat className="h-5 w-5 text-white" />
              </div>
              <span className="text-xl font-bold">Kisansathi</span>
            </div>
          </div>

          <h2 className="text-2xl font-bold text-slate-900 dark:text-white">
            Welcome back
          </h2>
          <p className="mt-1 text-slate-500 dark:text-slate-400">
            Sign in to manage your farms
          </p>

          <form onSubmit={handleSubmit} className="mt-8 space-y-5">
            <Input
              label="Email"
              type="email"
              placeholder="farmer@example.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
            <Input
              label="Password"
              type="password"
              placeholder="••••••••"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />

            {error && (
              <div className="rounded-xl bg-red-50 px-4 py-3 text-sm text-red-600 dark:bg-red-900/20 dark:text-red-400">
                {error}
              </div>
            )}

            <Button
              type="submit"
              loading={loading}
              className="w-full"
              size="lg"
              icon={<HiLockClosed className="h-4 w-4" />}
            >
              Sign in
            </Button>
          </form>

          <p className="mt-6 text-center text-sm text-slate-500">
            Don&apos;t have an account?{" "}
            <Link
              to="/register"
              className="font-medium text-brand-600 hover:text-brand-700 dark:text-brand-400"
            >
              Create one
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
