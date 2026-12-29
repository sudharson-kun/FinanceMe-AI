
import { useEffect, useMemo, useState } from "react";
import { FaSearch, FaTrashAlt, FaExchangeAlt } from "react-icons/fa";
import {
  getAllTransactions,
  deleteTransaction,
} from "../services/api";

const currency = (value) =>
  `₹${Number(value || 0).toLocaleString("en-IN", {
    maximumFractionDigits: 2,
  })}`;

const Transactions = () => {
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");
  const [filter, setFilter] = useState("ALL");
  const [deletingId, setDeletingId] = useState(null);

  const fetchTransactions = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await getAllTransactions();
      setTransactions(response.data || []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Unable to load transactions. Check your backend."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchTransactions();
  }, []);

  const handleDelete = async (id) => {
    const confirmed = window.confirm(
      "Are you sure you want to delete this transaction?"
    );

    if (!confirmed) return;

    try {
      setDeletingId(id);
      setError("");

      await deleteTransaction(id);

      setTransactions((previous) =>
        previous.filter((transaction) => transaction.id !== id)
      );
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Unable to delete transaction."
      );
    } finally {
      setDeletingId(null);
    }
  };

  const filteredTransactions = useMemo(() => {
    return transactions.filter((transaction) => {
      const type = transaction.type?.toUpperCase();

      const matchesFilter =
        filter === "ALL" || type === filter;

      const searchText = search.toLowerCase();

      const matchesSearch =
        transaction.description?.toLowerCase().includes(searchText) ||
        transaction.category?.toLowerCase().includes(searchText);

      return matchesFilter && matchesSearch;
    });
  }, [transactions, filter, search]);

  const totalIncome = transactions
    .filter((item) => item.type?.toUpperCase() === "INCOME")
    .reduce((sum, item) => sum + Number(item.amount || item.credit || 0), 0);

  const totalExpenses = transactions
    .filter((item) => item.type?.toUpperCase() !== "INCOME")
    .reduce((sum, item) => sum + Number(item.amount || item.debit || 0), 0);

  return (
    <>
      <div className="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
        <div>
          <h2 className="fw-bold mb-1">Transactions</h2>
          <p className="fm-muted mb-0">
            Track and manage your income and expenses.
          </p>
        </div>

        <div className="fm-icon" style={{ color: "#35D399", background: "#35D39918" }}>
          <FaExchangeAlt />
        </div>
      </div>

      {error && (
        <div className="alert alert-danger">{error}</div>
      )}

      <div className="row g-3 mb-4">
        <div className="col-md-6">
          <div className="fm-card">
            <p className="fm-muted mb-2">Total Income</p>
            <h4 className="fm-positive fw-bold">
              {currency(totalIncome)}
            </h4>
          </div>
        </div>

        <div className="col-md-6">
          <div className="fm-card">
            <p className="fm-muted mb-2">Total Expenses</p>
            <h4 className="fm-danger fw-bold">
              {currency(totalExpenses)}
            </h4>
          </div>
        </div>
      </div>

      <div className="fm-card">
        <div className="row g-3 mb-4">
          <div className="col-lg-6">
            <div className="input-group">
              <span className="input-group-text bg-transparent text-secondary border-secondary">
                <FaSearch />
              </span>

              <input
                type="text"
                className="form-control bg-transparent text-light border-secondary"
                placeholder="Search description or category..."
                value={search}
                onChange={(event) => setSearch(event.target.value)}
              />
            </div>
          </div>

          <div className="col-lg-6">
            <select
              className="form-select fm-date"
              value={filter}
              onChange={(event) => setFilter(event.target.value)}
            >
              <option value="ALL">All Transactions</option>
              <option value="INCOME">Income</option>
              <option value="EXPENSE">Expenses</option>
            </select>
          </div>
        </div>

        {loading ? (
          <div className="text-center py-5">
            <div
              className="spinner-border"
              style={{ color: "#35D399" }}
            />
            <p className="fm-muted mt-3">Loading transactions...</p>
          </div>
        ) : (
          <div className="table-responsive">
            <table className="table fm-table align-middle">
              <thead>
                <tr>
                  <th>Date</th>
                  <th>Description</th>
                  <th>Category</th>
                  <th>Type</th>
                  <th className="text-end">Amount</th>
                  <th className="text-center">Action</th>
                </tr>
              </thead>

              <tbody>
                {filteredTransactions.length > 0 ? (
                  filteredTransactions.map((transaction) => {
                    const isIncome =
                      transaction.type?.toUpperCase() === "INCOME";

                    const amount =
                      transaction.amount ??
                      transaction.credit ??
                      transaction.debit ??
                      0;

                    return (
                      <tr key={transaction.id}>
                        <td>{transaction.transactionDate || "-"}</td>

                        <td>{transaction.description || "-"}</td>

                        <td>{transaction.category || "OTHER"}</td>

                        <td>
                          <span
                            className={
                              isIncome ? "fm-positive" : "fm-danger"
                            }
                          >
                            {transaction.type || "EXPENSE"}
                          </span>
                        </td>

                        <td
                          className={`text-end fw-bold ${
                            isIncome ? "fm-positive" : "fm-danger"
                          }`}
                        >
                          {isIncome ? "+" : "-"}
                          {currency(amount)}
                        </td>

                        <td className="text-center">
                          <button
                            className="btn btn-sm btn-outline-danger"
                            onClick={() => handleDelete(transaction.id)}
                            disabled={deletingId === transaction.id}
                            title="Delete transaction"
                          >
                            <FaTrashAlt />
                          </button>
                        </td>
                      </tr>
                    );
                  })
                ) : (
                  <tr>
                    <td
                      colSpan="6"
                      className="text-center fm-muted py-5"
                    >
                      No matching transactions found.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}

        <p className="fm-muted small mb-0 mt-3">
          Showing {filteredTransactions.length} of {transactions.length} transactions
        </p>
      </div>
    </>
  );
};

export default Transactions;
