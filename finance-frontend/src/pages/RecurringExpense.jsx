
import { useEffect, useState } from "react";

import {
  createRecurringExpense,
  getRecurringExpenses,
  deleteRecurringExpense,
  getRecurringPaymentHistory,
} from "../services/api";

import {
  FaSyncAlt,
  FaTrash,
  FaCalendarAlt,
  FaPlus,
  FaRupeeSign,
  FaHistory,
  FaTimes,
  FaCheckCircle,
  FaClock,
  FaExclamationCircle,
} from "react-icons/fa";

import "./RecurringExpenses.css";

const RecurringExpense = () => {
  const [expenses, setExpenses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [history, setHistory] = useState([]);
  const [historyLoading, setHistoryLoading] = useState(false);
  const [selectedExpense, setSelectedExpense] = useState(null);

  const [form, setForm] = useState({
    title: "",
    amount: "",
    category: "FOOD",
    frequency: "MONTHLY",
    nextDueDate: "",
  });

  const loadExpenses = async () => {
    try {
      setLoading(true);

      const response = await getRecurringExpenses();

      setExpenses(response.data);
      setError("");
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load recurring expenses."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadExpenses();
  }, []);

  const handleChange = (e) => {
    setForm({
      ...form,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      setSaving(true);
      setError("");
      setSuccess("");

      await createRecurringExpense({
        ...form,
        amount: Number(form.amount),
      });

      setSuccess("Recurring expense added successfully!");

      setForm({
        title: "",
        amount: "",
        category: "FOOD",
        frequency: "MONTHLY",
        nextDueDate: "",
      });

      await loadExpenses();
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to create recurring expense."
      );
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Delete this recurring expense?")) {
      return;
    }

    try {
      setError("");
      setSuccess("");

      await deleteRecurringExpense(id);

      setExpenses((previous) =>
        previous.filter((expense) => expense.id !== id)
      );

      setSuccess("Recurring expense deleted successfully!");
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to delete recurring expense."
      );
    }
  };

  const handleHistory = async (expense) => {
    try {
      setSelectedExpense(expense);
      setHistory([]);
      setHistoryLoading(true);
      setError("");

      const response = await getRecurringPaymentHistory(expense.id);

      setHistory(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load payment history."
      );
      setSelectedExpense(null);
    } finally {
      setHistoryLoading(false);
    }
  };

  const closeHistory = () => {
    setSelectedExpense(null);
    setHistory([]);
  };

  const totalMonthly = expenses.reduce((total, expense) => {
    const amount = Number(expense.amount || 0);

    if (expense.frequency === "MONTHLY") return total + amount;
    if (expense.frequency === "WEEKLY") return total + amount * 4.33;
    if (expense.frequency === "DAILY") return total + amount * 30;
    if (expense.frequency === "YEARLY") return total + amount / 12;

    return total;
  }, 0);

  const formatCurrency = (amount) =>
    new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 2,
    }).format(amount);

  const formatDate = (date) => {
    if (!date) return "N/A";

    return new Date(`${date}T00:00:00`).toLocaleDateString("en-IN", {
      day: "numeric",
      month: "short",
      year: "numeric",
    });
  };

  const getStatusIcon = (status) => {
    switch (status) {
      case "PAID":
        return <FaCheckCircle />;

      case "OVERDUE":
        return <FaExclamationCircle />;

      default:
        return <FaClock />;
    }
  };

  return (
    <div className="recurring-page">

      <div className="recurring-header">
        <div>
          <h2>
            <FaSyncAlt /> Recurring Expenses
          </h2>
          <p>Manage your regular payments and upcoming bills.</p>
        </div>
      </div>

      {error && <div className="recurring-alert error">{error}</div>}
      {success && <div className="recurring-alert success">{success}</div>}

      <div className="recurring-summary">

        <div className="recurring-summary-card">
          <span>Total recurring expenses</span>
          <h3>{expenses.length}</h3>
        </div>

        <div className="recurring-summary-card">
          <span>Estimated monthly cost</span>
          <h3>{formatCurrency(totalMonthly)}</h3>
        </div>

      </div>

      <div className="recurring-content">

        <div className="recurring-form-card">

          <h3>
            <FaPlus /> Add recurring expense
          </h3>

          <form onSubmit={handleSubmit}>

            <label>Expense title</label>
            <input
              type="text"
              name="title"
              placeholder="Example: Netflix subscription"
              value={form.title}
              onChange={handleChange}
              required
            />

            <label>Amount (₹)</label>
            <input
              type="number"
              name="amount"
              placeholder="Enter amount"
              min="0.01"
              step="0.01"
              value={form.amount}
              onChange={handleChange}
              required
            />

            <label>Category</label>
            <select
              name="category"
              value={form.category}
              onChange={handleChange}
            >
              <option value="FOOD">Food</option>
              <option value="RENT">Rent</option>
              <option value="TRANSPORT">Transport</option>
              <option value="UTILITIES">Utilities</option>
              <option value="SUBSCRIPTION">Subscription</option>
              <option value="ENTERTAINMENT">Entertainment</option>
              <option value="HEALTH">Health</option>
              <option value="OTHER">Other</option>
            </select>

            <label>Frequency</label>
            <select
              name="frequency"
              value={form.frequency}
              onChange={handleChange}
            >
              <option value="DAILY">Daily</option>
              <option value="WEEKLY">Weekly</option>
              <option value="MONTHLY">Monthly</option>
              <option value="YEARLY">Yearly</option>
            </select>

            <label>Next due date</label>
            <input
              type="date"
              name="nextDueDate"
              value={form.nextDueDate}
              onChange={handleChange}
              required
            />

            <button type="submit" disabled={saving}>
              {saving ? "Saving..." : "Add Expense"}
            </button>

          </form>

        </div>

        <div className="recurring-list-card">

          <h3>
            <FaCalendarAlt /> Your recurring payments
          </h3>

          {loading ? (
            <p className="recurring-empty">Loading expenses...</p>
          ) : expenses.length === 0 ? (
            <p className="recurring-empty">
              No recurring expenses added yet.
            </p>
          ) : (

            <div className="recurring-list">

              {expenses.map((expense) => (

                <div className="recurring-item" key={expense.id}>

                  <div className="recurring-item-icon">
                    <FaRupeeSign />
                  </div>

                  <div className="recurring-item-details">

                    <h4>{expense.title}</h4>

                    <p>
                      {expense.category} · {expense.frequency}
                    </p>

                    <small>
                      Next due: {formatDate(expense.nextDueDate)}
                    </small>

                    {expense.lastPaidDate && (
                      <small>
                        Last paid: {formatDate(expense.lastPaidDate)}
                      </small>
                    )}

                    <div className={`recurring-status ${(expense.status || "UPCOMING").toLowerCase()}`}>
                      {getStatusIcon(expense.status)}
                      <span>{expense.status || "UPCOMING"}</span>
                    </div>

                  </div>

                  <div className="recurring-item-actions">

                    <strong>
                      {formatCurrency(Number(expense.amount))}
                    </strong>

                    <button
                      type="button"
                      className="recurring-history"
                      onClick={() => handleHistory(expense)}
                      title="View payment history"
                    >
                      <FaHistory />
                    </button>

                    <button
                      type="button"
                      className="recurring-delete"
                      onClick={() => handleDelete(expense.id)}
                      title="Delete expense"
                    >
                      <FaTrash />
                    </button>

                  </div>

                </div>

              ))}

            </div>

          )}

        </div>

      </div>

      {selectedExpense && (

        <div className="recurring-modal-overlay">

          <div className="recurring-history-modal">

            <div className="recurring-modal-header">

              <div>
                <h3>
                  <FaHistory /> Payment History
                </h3>

                <p>{selectedExpense.title}</p>
              </div>

              <button
                type="button"
                onClick={closeHistory}
                className="recurring-modal-close"
              >
                <FaTimes />
              </button>

            </div>

            {historyLoading ? (

              <p className="recurring-empty">
                Loading payment history...
              </p>

            ) : history.length === 0 ? (

              <p className="recurring-empty">
                No payments recorded yet.
              </p>

            ) : (

              <div className="recurring-history-list">

                {history.map((payment) => (

                  <div className="recurring-history-item" key={payment.id}>

                    <div>
                      <h4>{payment.title}</h4>

                      <small>
                        Payment date: {formatDate(payment.paymentDate)}
                      </small>

                      <small>
                        Transaction: {payment.transactionDescription || "N/A"}
                      </small>
                    </div>

                    <strong>
                      {formatCurrency(Number(payment.paidAmount))}
                    </strong>

                  </div>

                ))}

              </div>

            )}

          </div>

        </div>

      )}

    </div>
  );
};

export default RecurringExpense;
