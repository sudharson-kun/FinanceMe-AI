import {
  FaChartPie,
  FaCloudUploadAlt,
  FaExchangeAlt,
  FaWallet,
  FaBullseye,
  FaSyncAlt,
  FaChartLine,
  FaRobot,
  FaCog,
  FaChevronLeft,
  FaChevronRight,
  FaTimes,
} from "react-icons/fa";

const Sidebar = ({
  activePage,
  setActivePage,
  collapsed,
  mobileOpen,
  onToggleCollapse,
  onClose,
}) => {
  const navItems = [
    { id: "dashboard", label: "Dashboard", icon: FaChartPie },
    { id: "upload", label: "Upload Statement", icon: FaCloudUploadAlt },
    { id: "transactions", label: "Transactions", icon: FaExchangeAlt },
    { id: "budgets", label: "Budgets", icon: FaWallet },
    { id: "goals", label: "Financial Goals", icon: FaBullseye },
    { id: "recurring", label: "Recurring Expenses", icon: FaSyncAlt },
    { id: "analytics", label: "Analytics", icon: FaChartLine },
    { id: "ai", label: "AI Assistant", icon: FaRobot },
    { id: "settings", label: "Settings", icon: FaCog },
  ];

  return (
    <>
      {mobileOpen && (
        <div
          className="fm-sidebar-overlay"
          onClick={onClose}
        />
      )}

      <aside
        className={`fm-sidebar
          ${collapsed ? "collapsed" : ""}
          ${mobileOpen ? "mobile-open" : ""}`}
      >
        <div className="fm-sidebar-header">
          {!collapsed && (
            <h4 className="fm-logo">FinanceMe AI</h4>
          )}

          <button
            className="fm-sidebar-toggle desktop-toggle"
            onClick={onToggleCollapse}
            type="button"
            title={collapsed ? "Expand sidebar" : "Collapse sidebar"}
          >
            {collapsed ? <FaChevronRight /> : <FaChevronLeft />}
          </button>

          <button
            className="fm-sidebar-toggle mobile-close"
            onClick={onClose}
            type="button"
            aria-label="Close sidebar"
          >
            <FaTimes />
          </button>
        </div>

        {collapsed && (
          <div className="fm-collapsed-logo">FM</div>
        )}

        <nav className="d-flex flex-column gap-2">
          {navItems.map((item) => {
            const Icon = item.icon;

            return (
              <button
                key={item.id}
                type="button"
                title={collapsed ? item.label : ""}
                className={`fm-nav-link border-0 w-100 text-start ${
                  activePage === item.id ? "active" : ""
                }`}
                onClick={() => {
                  setActivePage(item.id);
                  onClose();
                }}
              >
                <Icon />
                <span>{item.label}</span>
              </button>
            );
          })}
        </nav>
      </aside>
    </>
  );
};

export default Sidebar;