import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import AppShell from "./shell/AppShell";
import Login from "../pages/Login";
import Dashboard from "../pages/Dashboard";
import USLP08 from "../pages/USLP08";
import USLP09 from "../pages/USLP09";
import USLP10 from "../pages/USLP10";

export default function AppRoutes() {
  const isAuthed = true;

  return (
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />

          <Route path="/" element={isAuthed ? <AppShell /> : <Navigate to="/login" replace />}>
            <Route index element={<Dashboard />} />
            <Route path="uslp08" element={<USLP08 />} />
            <Route path="uslp09" element={<USLP09 />} />
            <Route path="uslp10" element={<USLP10 />} />
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
  );
}
