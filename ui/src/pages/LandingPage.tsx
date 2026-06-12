import { Link } from "react-router-dom";
import {
  HiArrowRight,
  HiChartBar,
  HiChatBubbleLeftRight,
  HiCloud,
  HiSparkles,
} from "react-icons/hi2";
import { GiPlantRoots, GiWheat } from "react-icons/gi";
import { useAuth } from "../context/AuthContext";
import { Button } from "../components/ui/Button";
import { ThemeToggle } from "../components/ThemeToggle";

const features = [
  {
    icon: GiWheat,
    title: "Farm Management",
    description:
      "Register your farms, track crops by season, and manage soil profiles in one place.",
  },
  {
    icon: HiChatBubbleLeftRight,
    title: "AI Farming Advisor",
    description:
      "Ask Kisansathi AI about fertilizers, irrigation, pests, and crop choices in Hindi or English.",
  },
  {
    icon: GiPlantRoots,
    title: "Soil Intelligence",
    description:
      "Get advice tailored to your soil type, water source, and current crop on each farm.",
  },
  {
    icon: HiCloud,
    title: "Smart Insights",
    description:
      "Personalized recommendations based on your village, season, and farm data.",
  },
];

const stats = [
  { value: "3", label: "Seasons covered" },
  { value: "24/7", label: "AI support" },
  { value: "100%", label: "Farmer focused" },
];

export function LandingPage() {
  const { isAuthenticated, isReady } = useAuth();

  return (
    <div className="min-h-screen">
      {/* Navbar */}
      <header className="sticky top-0 z-50 border-b border-border-light bg-white/90 backdrop-blur-xl dark:border-border-dark dark:bg-navy-900/90">
        <div className="mx-auto flex h-14 max-w-6xl items-center justify-between gap-2 px-3 sm:gap-3 sm:px-4 lg:px-8">
          <Link to="/" className="flex min-w-0 shrink-0 items-center gap-2 sm:gap-3">
            <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl gradient-brand shadow-lg shadow-brand-600/30 sm:h-10 sm:w-10">
              <GiWheat className="h-4 w-4 text-white sm:h-5 sm:w-5" />
            </div>
            <span className="truncate text-lg font-bold text-slate-900 dark:text-white sm:text-xl">
              Kisansathi
            </span>
          </Link>

          <div className="flex min-w-0 items-center gap-1.5 sm:gap-2">
            <Link
              to="/insights"
              className="hidden rounded-xl p-2 text-slate-600 hover:bg-slate-100 sm:inline-flex dark:text-slate-300 dark:hover:bg-slate-800"
              title="Market insights"
            >
              <HiChartBar className="h-5 w-5" />
            </Link>
            <Link to="/insights" className="hidden md:block">
              <Button variant="ghost" size="sm">
                Market insights
              </Button>
            </Link>
            <ThemeToggle />
            {isReady && isAuthenticated ? (
              <Link to="/dashboard">
                <Button size="sm" icon={<HiArrowRight className="h-4 w-4" />}>
                  Get started
                </Button>
              </Link>
            ) : (
              <>
                <Link to="/login" className="hidden sm:block">
                  <Button variant="ghost" size="sm">
                    Sign in
                  </Button>
                </Link>
                <Link
                  to="/login"
                  className="rounded-lg px-2 py-1.5 text-sm font-medium text-slate-600 hover:text-brand-600 sm:hidden dark:text-slate-300"
                >
                  Sign in
                </Link>
                <Link to="/register">
                  <Button size="sm">Get started</Button>
                </Link>
              </>
            )}
          </div>
        </div>
      </header>

      {/* Hero */}
      <section className="relative overflow-hidden gradient-mesh">
        <div className="absolute inset-0 hidden dark:block bg-gradient-to-br from-navy-950 via-navy-900 to-[#1a3a5c] opacity-95" />
        <div className="relative mx-auto max-w-6xl px-4 py-20 lg:px-8 lg:py-32">
          <div className="mx-auto max-w-3xl text-center">
            <div className="mb-6 inline-flex items-center gap-2 rounded-full border border-brand-200 bg-brand-50 px-4 py-1.5 text-sm font-medium text-brand-700 dark:border-brand-800 dark:bg-brand-900/30 dark:text-brand-300">
              <HiSparkles className="h-4 w-4" />
              AI-powered farming companion
            </div>

            <h1 className="text-4xl font-bold leading-tight tracking-tight text-slate-900 dark:text-white sm:text-5xl lg:text-6xl">
              Grow smarter with{" "}
              <span className="bg-gradient-to-r from-brand-600 to-brand-400 bg-clip-text text-transparent">
                Kisansathi
              </span>
            </h1>

            <p className="mx-auto mt-6 max-w-2xl text-lg text-slate-600 dark:text-slate-300">
              Your digital farming companion for Indian farmers. Manage farms,
              track crops and soil, and get personalized AI advice — in your
              language.
            </p>

            <div className="mt-10 flex flex-col items-center justify-center gap-3 sm:flex-row sm:gap-4">
              {isReady && isAuthenticated ? (
                <Link to="/dashboard">
                  <Button size="lg" icon={<HiArrowRight className="h-5 w-5" />}>
                    Get started
                  </Button>
                </Link>
              ) : (
                <>
                  <Link to="/register">
                    <Button size="lg" icon={<HiArrowRight className="h-5 w-5" />}>
                      Get started
                    </Button>
                  </Link>
                  <Link to="/login">
                    <Button variant="secondary" size="lg">
                      Sign in
                    </Button>
                  </Link>
                </>
              )}
              <Link to="/insights">
                <Button variant="secondary" size="lg">
                  View market insights
                </Button>
              </Link>
            </div>
          </div>

          {/* Stats */}
          <div className="mx-auto mt-20 grid max-w-2xl grid-cols-3 gap-6">
            {stats.map((stat) => (
              <div
                key={stat.label}
                className="rounded-2xl border border-border-light bg-white/60 p-4 text-center backdrop-blur dark:border-border-dark dark:bg-card-dark/60"
              >
                <p className="text-2xl font-bold text-brand-600 dark:text-brand-400">
                  {stat.value}
                </p>
                <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">
                  {stat.label}
                </p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Features */}
      <section className="bg-white py-20 dark:bg-navy-900">
        <div className="mx-auto max-w-6xl px-4 lg:px-8">
          <div className="mb-12 text-center">
            <h2 className="text-3xl font-bold text-slate-900 dark:text-white">
              Everything a farmer needs
            </h2>
            <p className="mt-3 text-slate-500 dark:text-slate-400">
              Built for smallholder farmers across India
            </p>
          </div>

          <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {features.map(({ icon: Icon, title, description }) => (
              <div
                key={title}
                className="rounded-2xl border border-border-light bg-muted-light p-6 transition-all hover:-translate-y-1 hover:border-brand-300 hover:shadow-lg dark:border-border-dark dark:bg-card-dark dark:hover:border-brand-700"
              >
                <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-xl bg-brand-100 dark:bg-brand-900/40">
                  <Icon className="h-6 w-6 text-brand-600 dark:text-brand-400" />
                </div>
                <h3 className="font-semibold text-slate-800 dark:text-slate-100">
                  {title}
                </h3>
                <p className="mt-2 text-sm leading-relaxed text-slate-500 dark:text-slate-400">
                  {description}
                </p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="gradient-brand py-16">
        <div className="mx-auto max-w-3xl px-4 text-center lg:px-8">
          <h2 className="text-3xl font-bold text-white">
            Ready to transform your farming?
          </h2>
          <p className="mt-3 text-white/80">
            Join Kisansathi and get AI-powered advice for your fields today.
          </p>
          <Link
            to={isAuthenticated ? "/dashboard" : "/register"}
            className="mt-8 inline-block"
          >
            <Button
              variant="secondary"
              size="lg"
              className="bg-white text-brand-700 hover:bg-white/90"
            >
              {isAuthenticated ? "Get started" : "Create free account"}
            </Button>
          </Link>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t border-border-light bg-muted-light py-8 dark:border-border-dark dark:bg-navy-950">
        <div className="mx-auto flex max-w-6xl flex-col items-center justify-between gap-4 px-4 sm:flex-row lg:px-8">
          <div className="flex items-center gap-2">
            <GiWheat className="h-5 w-5 text-brand-600" />
            <span className="font-semibold text-slate-700 dark:text-slate-300">
              Kisansathi
            </span>
          </div>
          <p className="text-sm text-slate-500">
            Empowering Indian farmers with technology
          </p>
        </div>
      </footer>
    </div>
  );
}
