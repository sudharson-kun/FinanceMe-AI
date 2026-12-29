
import { useEffect, useState } from "react";
import {
  createGoal,
  getGoals,
  addGoalSavings,
  deleteGoal,
} from "../services/api";

function FinancialGoals() {
  const [goals, setGoals] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [contributions, setContributions] = useState({});

  const [form, setForm] = useState({
    title: "",
    description: "",
    targetAmount: "",
    targetDate: "",
  });

  const formatMoney = (amount) =>
    new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 2,
    }).format(amount || 0);

  const loadGoals = async () => {
    try {
      const response = await getGoals();
      setGoals(response.data);
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load goals.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadGoals();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    setError("");
    setMessage("");
    setSaving(true);

    try {
      await createGoal({
        ...form,
        targetAmount: Number(form.targetAmount),
      });

      setForm({
        title: "",
        description: "",
        targetAmount: "",
        targetDate: "",
      });

      setMessage("Financial goal created successfully!");
      await loadGoals();
    } catch (err) {
      setError(err.response?.data?.message || "Could not create goal.");
    } finally {
      setSaving(false);
    }
  };

  const handleContribution = async (goal) => {
    const amount = Number(contributions[goal.id]);

    if (!amount || amount <= 0) {
      setError("Enter a valid savings amount.");
      return;
    }

    if (amount > Number(goal.remainingAmount)) {
      setError("Savings amount cannot exceed the remaining target.");
      return;
    }

    setError("");
    setMessage("");

    try {
      await addGoalSavings(goal.id, amount);
      setContributions((prev) => ({ ...prev, [goal.id]: "" }));
      setMessage("Savings added successfully!");
      await loadGoals();
    } catch (err) {
      setError(err.response?.data?.message || "Could not add savings.");
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Are you sure you want to delete this goal?")) {
      return;
    }

    try {
      await deleteGoal(id);
      setMessage("Goal deleted successfully!");
      await loadGoals();
    } catch (err) {
      setError(err.response?.data?.message || "Could not delete goal.");
    }
  };

  return (
    <div className="container-fluid py-4 text-light">
      <div className="mb-4">
        <h2 className="fw-bold">Financial Goals</h2>
        <p className="text-secondary">
          Set savings targets and track your financial progress.
        </p>
      </div>

      {message && (
        <div className="alert alert-success">{message}</div>
      )}

      {error && (
        <div className="alert alert-danger">{error}</div>
      )}

      {/* CREATE GOAL */}
      <div className="card bg-dark border-secondary mb-4">
        <div className="card-body p-4">
          <h5 className="fw-bold mb-3">Create New Goal</h5>

          <form onSubmit={handleCreate}>
            <div className="row g-3">
              <div className="col-md-6">
                <label className="form-label">Goal Title</label>
                <input
                  className="form-control"
                  placeholder="Example: Buy a laptop"
                  value={form.title}
                  onChange={(e) =>
                    setForm({ ...form, title: e.target.value })
                  }
                  maxLength={150}
                  required
                />
              </div>

              <div className="col-md-6">
                <label className="form-label">Target Amount (₹)</label>
                <input
                  type="number"
                  min="0.01"
                  step="0.01"
                  className="form-control"
                  placeholder="50000"
                  value={form.targetAmount}
                  onChange={(e) =>
                    setForm({ ...form, targetAmount: e.target.value })
                  }
                  required
                />
              </div>

              <div className="col-md-6">
                <label className="form-label">Description</label>
                <input
                  className="form-control"
                  placeholder="What are you saving for?"
                  value={form.description}
                  onChange={(e) =>
                    setForm({ ...form, description: e.target.value })
                  }
                  maxLength={500}
                />
              </div>

              <div className="col-md-6">
                <label className="form-label">Target Date</label>
                <input
                  type="date"
                  className="form-control"
                  min={new Date(Date.now() + 86400000)
                    .toISOString()
                    .split("T")[0]}
                  value={form.targetDate}
                  onChange={(e) =>
                    setForm({ ...form, targetDate: e.target.value })
                  }
                  required
                />
              </div>
            </div>

            <button
              type="submit"
              className="btn btn-primary mt-4"
              disabled={saving}
            >
              {saving ? "Creating..." : "Create Goal"}
            </button>
          </form>
        </div>
      </div>

      {/* GOAL LIST */}
      <h5 className="fw-bold mb-3">Your Goals</h5>

      {loading ? (
        <p className="text-secondary">Loading goals...</p>
      ) : goals.length === 0 ? (
        <div className="card bg-dark border-secondary">
          <div className="card-body text-center py-5">
            <h5>No financial goals yet</h5>
            <p className="text-secondary mb-0">
              Create your first savings goal above.
            </p>
          </div>
        </div>
      ) : (
        <div className="row g-4">
          {goals.map((goal) => {
            const progress = Math.min(
              Number(goal.progressPercentage || 0),
              100
            );

            return (
              <div className="col-lg-6" key={goal.id}>
                <div className="card bg-dark border-secondary h-100">
                  <div className="card-body p-4">
                    <div className="d-flex justify-content-between align-items-start">
                      <div>
                        <h5 className="fw-bold">{goal.title}</h5>
                        <p className="text-secondary small">
                          {goal.description || "Savings goal"}
                        </p>
                      </div>

                      <span
                        className={`badge ${
                          goal.status === "COMPLETED"
                            ? "bg-success"
                            : "bg-primary"
                        }`}
                      >
                        {goal.status}
                      </span>
                    </div>

                    <div className="d-flex justify-content-between mt-3">
                      <span className="text-secondary">Saved</span>
                      <strong>{formatMoney(goal.savedAmount)}</strong>
                    </div>

                    <div className="d-flex justify-content-between mt-2">
                      <span className="text-secondary">Target</span>
                      <strong>{formatMoney(goal.targetAmount)}</strong>
                    </div>

                    <div className="progress mt-3" style={{ height: "10px" }}>
                      <div
                        className={`progress-bar ${
                          goal.status === "COMPLETED"
                            ? "bg-success"
                            : "bg-info"
                        }`}
                        role="progressbar"
                        style={{ width: `${progress}%` }}
                      />
                    </div>

                    <div className="d-flex justify-content-between mt-2">
                      <small className="text-info">
                        {progress.toFixed(1)}% completed
                      </small>
                      <small className="text-secondary">
                        {formatMoney(goal.remainingAmount)} remaining
                      </small>
                    </div>

                    <p className="text-secondary small mt-3">
                      Target date: {goal.targetDate}
                    </p>

                    {goal.status !== "COMPLETED" && (
                      <div className="input-group mt-3">
                        <input
                          type="number"
                          min="0.01"
                          step="0.01"
                          className="form-control"
                          placeholder="Add savings amount"
                          value={contributions[goal.id] || ""}
                          onChange={(e) =>
                            setContributions((prev) => ({
                              ...prev,
                              [goal.id]: e.target.value,
                            }))
                          }
                        />

                        <button
                          className="btn btn-success"
                          type="button"
                          onClick={() => handleContribution(goal)}
                        >
                          Add Savings
                        </button>
                      </div>
                    )}

                    <button
                      className="btn btn-outline-danger btn-sm mt-3"
                      type="button"
                      onClick={() => handleDelete(goal.id)}
                    >
                      Delete Goal
                    </button>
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

export default FinancialGoals;
