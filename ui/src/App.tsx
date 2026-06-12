import { BrowserRouter, Navigate, Outlet, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";
import { ThemeProvider } from "./context/ThemeContext";
import { ProtectedRoute } from "./components/ProtectedRoute";
import { GuestRoute } from "./components/GuestRoute";
import { AppLayout } from "./components/layout/AppLayout";
import { LandingPage } from "./pages/LandingPage";
import { LoginPage } from "./pages/LoginPage";
import { RegisterPage } from "./pages/RegisterPage";
import { DashboardPage } from "./pages/DashboardPage";
import { CreateFarmPage } from "./pages/CreateFarmPage";
import { FarmDetailPage } from "./pages/FarmDetailPage";
import { ChatPage } from "./pages/ChatPage";
import { PublicInsightsPage } from "./pages/PublicInsightsPage";
import { AdminRoute } from "./components/AdminRoute";
import { AdminDashboardPage } from "./pages/AdminDashboardPage";
import { AdminListPage } from "./pages/admin/AdminListPage";
import { WeatherForecastPage } from "./pages/WeatherForecastPage";

export default function App() {
  return (
    <ThemeProvider>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/" element={<LandingPage />} />
            <Route path="/insights" element={<PublicInsightsPage />} />

            <Route
              path="/login"
              element={
                <GuestRoute>
                  <LoginPage />
                </GuestRoute>
              }
            />
            <Route
              path="/register"
              element={
                <GuestRoute>
                  <RegisterPage />
                </GuestRoute>
              }
            />

            <Route
              element={
                <ProtectedRoute>
                  <AppLayout />
                </ProtectedRoute>
              }
            >
              <Route path="/dashboard" element={<DashboardPage />} />
              <Route path="/weather" element={<WeatherForecastPage />} />
              <Route
                path="/admin"
                element={
                  <AdminRoute>
                    <Outlet />
                  </AdminRoute>
                }
              >
                <Route index element={<AdminDashboardPage />} />
                <Route path=":resource" element={<AdminListPage />} />
              </Route>
              <Route path="/farms/new" element={<CreateFarmPage />} />
              <Route path="/farms/:id" element={<FarmDetailPage />} />
              <Route path="/chat" element={<ChatPage />} />
            </Route>

            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </ThemeProvider>
  );
}
