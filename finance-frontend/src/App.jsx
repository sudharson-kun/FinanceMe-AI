import { useState } from "react";

import Dashboard from "./pages/Dashboard";
import StatementUpload from "./pages/StatementUpload";
import Transactions from "./pages/Transactions";
import AiAssistant from "./pages/AIAssistant";
import Budget from "./pages/Budget";
import FinancialGoals from "./pages/FinancialGoal";
import RecurringExpenses from "./pages/RecurringExpense";

import Login from "./pages/Login";
import Register from "./pages/Register";
import Sidebar from "./components/sidebar";

import "./App.css";

import { FaBars } from "react-icons/fa";

const App = () => {
  const [token, setToken] = useState(
    () => localStorage.getItem("token")
  );

  const [authPage, setAuthPage] = useState("login");
  const [activePage, setActivePage] = useState("dashboard");

  const [collapsed, setCollapsed] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);

  const handleLogin = () => {
    setToken(localStorage.getItem("token"));
  };

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("userName");
    localStorage.removeItem("userEmail");

    setToken(null);
    setAuthPage("login");
    setActivePage("dashboard");
    setMobileOpen(false);
  };

  if (!token) {
    return authPage === "login" ? (
      <Login
        onLogin={handleLogin}
        onRegister={() => setAuthPage("register")}
      />
    ) : (
      <Register
        onRegister={handleLogin}
        onLogin={() => setAuthPage("login")}
      />
    );
  }

  return (
    <div className="fm-dashboard d-flex">

      <Sidebar
        activePage={activePage}
        setActivePage={setActivePage}
        collapsed={collapsed}
        mobileOpen={mobileOpen}
        onToggleCollapse={() => setCollapsed(!collapsed)}
        onClose={() => setMobileOpen(false)}
      />

      <main
        className={`fm-main flex-grow-1 ${
          collapsed ? "sidebar-collapsed" : ""
        }`}
      >

        <header className="fm-topbar d-flex align-items-center justify-content-between p-3">

          <button
            className="fm-mobile-menu-btn"
            onClick={() => setMobileOpen(true)}
            aria-label="Open navigation menu"
          >
            <FaBars />
          </button>

          <div className="ms-auto d-flex align-items-center gap-3">

            <span className="text-secondary">
              {localStorage.getItem("userName")}
            </span>

            <button
              className="btn btn-outline-danger btn-sm"
              onClick={handleLogout}
            >
              Logout
            </button>

          </div>
        </header>

        {/* PAGE CONTENT */}

        {activePage === "dashboard" && <Dashboard />}

        {activePage === "upload" && <StatementUpload />}

        {activePage === "transactions" && <Transactions />}

        {activePage === "budgets" && <Budget />}

        {activePage === "goals" && <FinancialGoals />}

        {activePage === "recurring" && <RecurringExpenses />}

        {activePage === "ai" && <AiAssistant />}

        {activePage === "analytics" && (
          <div className="container-fluid p-4 text-light">
            <h3>Analytics</h3>
            <p className="text-secondary">
              Analytics page is coming soon.
            </p>
          </div>
        )}

        {activePage === "settings" && (
          <div className="container-fluid p-4 text-light">
            <h3>Settings</h3>
            <p className="text-secondary">
              Settings page is coming soon.
            </p>
          </div>
        )}

      </main>
    </div>
  );
};

export default App;
