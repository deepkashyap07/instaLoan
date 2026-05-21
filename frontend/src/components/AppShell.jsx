import { Bell, CreditCard, LayoutDashboard, LogOut, ShieldCheck } from "lucide-react";
import { useEffect, useState } from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";

import api from "../services/api.js";
import { getCurrentUser, logout } from "../services/auth.js";

export default function AppShell() {
  const navigate = useNavigate();
  const user = getCurrentUser();
  const [unreadCount, setUnreadCount] = useState(0);

  useEffect(() => {
    async function loadSummary() {
      try {
        const response = await api.get("/api/notifications/summary");
        setUnreadCount(response.data.unreadCount || 0);
      } catch (err) {
        setUnreadCount(0);
      }
    }

    loadSummary();
  }, []);

  function handleLogout() {
    logout();
    navigate("/login");
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">IL</div>
          <div>
            <strong>InstaLoan</strong>
            <span>Smart approvals</span>
          </div>
        </div>

        <nav className="nav-list">
          <NavLink to="/dashboard">
            <LayoutDashboard size={18} />
            Dashboard
          </NavLink>
          {user?.role !== "ADMIN" && (
            <NavLink to="/apply-loan">
              <CreditCard size={18} />
              Apply Loan
            </NavLink>
          )}
          <NavLink to="/notifications">
            <Bell size={18} />
            Notifications
            {unreadCount > 0 && <span className="nav-badge">{unreadCount}</span>}
          </NavLink>
          {user?.role === "ADMIN" && (
            <NavLink to="/admin">
              <ShieldCheck size={18} />
              Admin
            </NavLink>
          )}
        </nav>

        <button className="ghost-button logout" type="button" onClick={handleLogout}>
          <LogOut size={18} />
          Logout
        </button>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <div>
            <span className="eyebrow">Signed in as</span>
            <h1>{user?.name || "User"}</h1>
          </div>
          <span className="role-pill">{user?.role || "USER"}</span>
        </header>
        <Outlet />
      </main>
    </div>
  );
}
