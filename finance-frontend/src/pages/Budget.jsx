
import { useEffect, useState } from "react";
import {
  createBudget,
  getBudgets,
  deleteBudget,
} from "../services/api";

const categories = [
  "FOOD",
  "SHOPPING",
  "TRANSPORT",
  "HEALTH",
  "ENTERTAINMENT",
  "BILLS",
  "EDUCATION",
  "OTHER",
];

function Budget() {
  const today = new Date();

  const [month, setMonth] = useState(today.getMonth() + 1);
  const [year, setYear] = useState(today.getFullYear());

  const [budgets, setBudgets] = useState([]);
  const [category, setCategory] = useState("FOOD");
  const [amount, setAmount] = useState("");

  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const monthNames = [
    "January", "February", "March", "April",
    "May", "June", "July", "August",
    "September", "October", "November", "December",
  ];

  const loadBudgets = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await getBudgets(year, month);
      setBudgets(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message || "Unable to load budgets."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadBudgets();
  }, [year, month]);

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!amount || Number(amount) <= 0) {
      setError("Enter a valid budget amount.");
      return;
    }

    try {
      setSaving(true);
      setError("");
      setSuccess("");

      await createBudget({
        category,
        amount: Number(amount),
        month,
        year,
      });

      setAmount("");
      setSuccess("Budget saved successfully!");

      await loadBudgets();
    } catch (err) {
      setError(
        err.response?.data?.message || "Failed to save budget."
      );
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Are you sure you want to delete this budget?")) {
      return;
    }

    try {
      await deleteBudget(id);
      setSuccess("Budget deleted successfully!");
      await loadBudgets();
    } catch (err) {
      setError(
        err.response?.data?.message || "Failed to delete budget."
      );
    }
  };

  const totalBudget = budgets.reduce(
    (sum, item) => sum + Number(item.budgetAmount || 0),
    0
  );

  const totalSpent = budgets.reduce(
    (sum, item) => sum + Number(item.spentAmount || 0),
    0
  );

  const totalRemaining = totalBudget - totalSpent;

  const formatMoney = (value) =>
    new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 2,
    }).format(value);

  const getStatusColor = (status) => {
    if (status === "EXCEEDED") return "#F87171";
    if (status === "WARNING") return "#FBBF24";
    return "#35D399";
  };

  return (
    <div className="container-fluid p-3 p-md-4 text-light">

      {/* HEADER */}
      <div className="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
        <div>
          <h2 className="fw-bold mb-1">Budget Management</h2>
          <p className="text-secondary mb-0">
            Plan your spending and control your expenses.
          </p>
        </div>

        <div className="d-flex gap-2">
          <select
            className="form-select bg-dark text-light border-secondary"
            value={month}
            onChange={(e) => setMonth(Number(e.target.value))}
          >
            {monthNames.map((name, index) => (
              <option key={name} value={index + 1}>
                {name}
              </option>
            ))}
          </select>

          <input
            type="number"
            className="form-control bg-dark text-light border-secondary"
            style={{ width: "100px" }}
            value={year}
            onChange={(e) => setYear(Number(e.target.value))}
          />
        </div>
      </div>

      {/* MESSAGES */}
      {error && (
        <div className="alert alert-danger">{error}</div>
      )}

      {success && (
        <div className="alert alert-success">{success}</div>
      )}

      {/* SUMMARY CARDS */}
      <div className="row g-3 mb-4">

        <div className="col-md-4">
          <div className="card bg-dark border-secondary h-100">
            <div className="card-body">
              <p className="text-secondary mb-2">Total Budget</p>
              <h3 className="fw-bold text-info">
                {formatMoney(totalBudget)}
              </h3>
            </div>
          </div>
        </div>

        <div className="col-md-4">
          <div className="card bg-dark border-secondary h-100">
            <div className="card-body">
              <p className="text-secondary mb-2">Total Spent</p>
              <h3 className="fw-bold text-danger">
                {formatMoney(totalSpent)}
              </h3>
            </div>
          </div>
        </div>

        <div className="col-md-4">
          <div className="card bg-dark border-secondary h-100">
            <div className="card-body">
              <p className="text-secondary mb-2">Remaining Budget</p>
              <h3 className={`fw-bold ${totalRemaining < 0 ? "text-danger" : "text-success"}`}>
                {formatMoney(totalRemaining)}
              </h3>
            </div>
          </div>
        </div>

      </div>

      {/* CREATE BUDGET */}
      <div className="card bg-dark border-secondary mb-4">
        <div className="card-body p-4">

          <h5 className="fw-bold mb-3">Create Monthly Budget</h5>

          <form onSubmit={handleSubmit}>
            <div className="row g-3">

              <div className="col-md-4">
                <label className="form-label text-secondary">
                  Category
                </label>

                <select
                  className="form-select bg-dark text-light border-secondary"
                  value={category}
                  onChange={(e) => setCategory(e.target.value)}
                >
                  {categories.map((item) => (
                    <option key={item} value={item}>
                      {item}
                    </option>
                  ))}
                </select>
              </div>

              <div className="col-md-4">
                <label className="form-label text-secondary">
                  Monthly Limit (₹)
                </label>

                <input
                  type="number"
                  min="0.01"
                  step="0.01"
                  className="form-control bg-dark text-light border-secondary"
                  placeholder="Enter amount"
                  value={amount}
                  onChange={(e) => setAmount(e.target.value)}
                  required
                />
              </div>

              <div className="col-md-4 d-flex align-items-end">
                <button
                  type="submit"
                  className="btn btn-success w-100"
                  disabled={saving}
                >
                  {saving ? "Saving..." : "Save Budget"}
                </button>
              </div>

            </div>
          </form>
        </div>
      </div>

      {/* BUDGET LIST */}
      <div className="mb-3">
        <h5 className="fw-bold">
          Category Budgets - {monthNames[month - 1]} {year}
        </h5>
      </div>

      {loading ? (
        <div className="text-center py-5">
          <div className="spinner-border text-success" />
          <p className="text-secondary mt-2">Loading budgets...</p>
        </div>
      ) : budgets.length === 0 ? (
        <div className="card bg-dark border-secondary">
          <div className="card-body text-center py-5">
            <h5>No budgets found</h5>
            <p className="text-secondary mb-0">
              Create your first monthly budget above.
            </p>
          </div>
        </div>
      ) : (
        <div className="row g-3">

          {budgets.map((item) => {
            const percentage = Number(item.usagePercentage || 0);
            const progress = Math.min(percentage, 100);
            const statusColor = getStatusColor(item.status);

            return (
              <div className="col-md-6 col-xl-4" key={item.id}>
                <div className="card bg-dark border-secondary h-100">

                  <div className="card-body p-4">

                    <div className="d-flex justify-content-between align-items-center mb-3">
                      <h5 className="fw-bold mb-0">
                        {item.category}
                      </h5>

                      <span
                        className="badge"
                        style={{
                          backgroundColor: `${statusColor}22`,
                          color: statusColor,
                        }}
                      >
                        {item.status}
                      </span>
                    </div>

                    <div className="d-flex justify-content-between mb-2">
                      <span className="text-secondary">
                        Spent
                      </span>
                      <strong>{formatMoney(Number(item.spentAmount))}</strong>
                    </div>

                    <div className="progress mb-3" style={{ height: "9px", background: "#303943" }}>
                      <div
                        className="progress-bar"
                        role="progressbar"
                        style={{
                          width: `${progress}%`,
                          backgroundColor: statusColor,
                        }}
                      />
                    </div>

                    <div className="d-flex justify-content-between mb-3">
                      <span className="text-secondary">
                        {percentage.toFixed(2)}% used
                      </span>
                      <span className="text-secondary">
                        Limit: {formatMoney(Number(item.budgetAmount))}
                      </span>
                    </div>

                    <div className="d-flex justify-content-between align-items-center">
                      <div>
                        <small className="text-secondary">
                          Remaining
                        </small>
                        <h5
                          className="fw-bold mb-0"
                          style={{
                            color: Number(item.remainingAmount) < 0
                              ? "#F87171"
                              : "#35D399",
                          }}
                        >
                          {formatMoney(Number(item.remainingAmount))}
                        </h5>
                      </div>

                      <button
                        className="btn btn-sm btn-outline-danger"
                        onClick={() => handleDelete(item.id)}
                      >
                        Delete
                      </button>
                    </div>

                  </div>
                </div>
              </div>
            );
          })}

        </div>
      )}

    </div>
  );
}

export default Budget;
