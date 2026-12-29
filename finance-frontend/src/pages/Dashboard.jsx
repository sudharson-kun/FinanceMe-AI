
import { useEffect, useState } from "react";

import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
  PieChart,
  Pie,
  Cell,
} from "recharts";

import {
  FaWallet,
  FaArrowDown,
  FaArrowUp,
  FaPiggyBank,
} from "react-icons/fa";

import {
  getMonthlySummary,
  getMonthlyAnalytics,
  getCategoryAnalytics,
  getMonthlyTransactions,
  getAiInsights,
  getFinancialRecommendations,
} from "../services/api";

const COLORS = [
  "#35D399",
  "#60A5FA",
  "#FBBF24",
  "#A78BFA",
  "#F87171",
  "#22D3EE",
  "#FB923C",
];

const currency = (value) =>
  `₹${Number(value || 0).toLocaleString("en-IN", {
    maximumFractionDigits: 2,
  })}`;

const SummaryCard = ({ title, value, icon, color }) => (
  <div className="col-12 col-sm-6 col-xl-3">
    <div className="fm-card h-100">
      <div className="d-flex justify-content-between align-items-center">
        <div>
          <p className="fm-muted mb-2">{title}</p>
          <h4 className="fw-bold mb-0">{value}</h4>
        </div>

        <div
          className="fm-icon"
          style={{ background: `${color}18`, color }}
        >
          {icon}
        </div>
      </div>
    </div>
  </div>
);

const Dashboard = () => {
  const today = new Date();

  const [summary, setSummary] = useState(null);
  const [monthlyData, setMonthlyData] = useState([]);
  const [categoryData, setCategoryData] = useState([]);
  const [transactions, setTransactions] = useState([]);

  const [aiInsights, setAiInsights] = useState(null);
  const [recommendations, setRecommendations] = useState(null);

  const [loading, setLoading] = useState(true);
  const [aiLoading, setAiLoading] = useState(false);
  const [error, setError] = useState("");

  const [year, setYear] = useState(today.getFullYear());
  const [month, setMonth] = useState(today.getMonth() + 1);

  const getMonthName = (selectedMonth, selectedYear) =>
    new Date(selectedYear, selectedMonth - 1).toLocaleDateString(
      "en-IN",
      {
        month: "long",
        year: "numeric",
      }
    );

  useEffect(() => {
    let cancelled = false;

    const fetchDashboardData = async () => {
      setLoading(true);
      setAiLoading(false);
      setError("");

      setAiInsights(null);
      setRecommendations(null);

      try {
        // STEP 1: Load essential financial data
        const [
          summaryResponse,
          monthlyResponse,
          categoryResponse,
          transactionResponse,
        ] = await Promise.all([
          getMonthlySummary(year, month),
          getMonthlyAnalytics(),
          getCategoryAnalytics(year, month),
          getMonthlyTransactions(year, month),
        ]);

        if (cancelled) return;

        setSummary(summaryResponse.data);
        setMonthlyData(
          Array.isArray(monthlyResponse.data)
            ? monthlyResponse.data
            : []
        );

        setCategoryData(
          Array.isArray(categoryResponse.data)
            ? categoryResponse.data
            : []
        );

        setTransactions(
          Array.isArray(transactionResponse.data)
            ? transactionResponse.data
            : []
        );

        // STEP 2: Display dashboard immediately
        setLoading(false);

        // STEP 3: Load AI features separately
        setAiLoading(true);

        const aiResults = await Promise.allSettled([
          getAiInsights(year, month),
          getFinancialRecommendations(year, month),
        ]);

        if (cancelled) return;

        // AI Insights
        if (aiResults[0].status === "fulfilled") {
          setAiInsights(aiResults[0].value.data || null);
        } else {
          console.error(
            "AI Insights API failed:",
            aiResults[0].reason
          );
        }

        // Financial Recommendations
        if (aiResults[1].status === "fulfilled") {
          setRecommendations(
            aiResults[1].value.data || null
          );
        } else {
          console.error(
            "AI Recommendations API failed:",
            aiResults[1].reason
          );
        }

      } catch (err) {
        console.error("Dashboard API error:", err);

        if (!cancelled) {
          setError(
            err.response?.data?.message ||
            "Unable to load dashboard data. Please check your backend."
          );
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
          setAiLoading(false);
        }
      }
    };

    fetchDashboardData();

    return () => {
      cancelled = true;
    };
  }, [year, month]);

  const totalExpenses = Number(
    aiInsights?.totalExpenses || 0
  );

  return (
    <div className="fm-dashboard">
      <main className="w-100">

        {/* HEADER */}
        <div className="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-3">
          <div>
            <h2 className="fw-bold mb-1">Dashboard</h2>
            <p className="fm-muted mb-0">
              Your financial overview at a glance.
            </p>
          </div>

          <div className="d-flex gap-2 align-items-center">
            <select
              className="fm-date"
              value={month}
              onChange={(e) =>
                setMonth(Number(e.target.value))
              }
              aria-label="Select month"
            >
              {Array.from({ length: 12 }, (_, index) => (
                <option key={index + 1} value={index + 1}>
                  {new Date(2000, index).toLocaleDateString(
                    "en-IN",
                    { month: "long" }
                  )}
                </option>
              ))}
            </select>

            <select
              className="fm-date"
              value={year}
              onChange={(e) =>
                setYear(Number(e.target.value))
              }
              aria-label="Select year"
            >
              {Array.from({ length: 5 }, (_, index) => {
                const selectedYear =
                  today.getFullYear() - index;

                return (
                  <option
                    key={selectedYear}
                    value={selectedYear}
                  >
                    {selectedYear}
                  </option>
                );
              })}
            </select>
          </div>
        </div>

        {/* MAIN LOADING */}
        {loading && (
          <div className="text-center py-5">
            <div
              className="spinner-border"
              style={{ color: "#35D399" }}
            />
            <p className="fm-muted mt-3">
              Loading your financial data...
            </p>
          </div>
        )}

        {/* ERROR */}
        {!loading && error && (
          <div className="alert alert-danger" role="alert">
            {error}
          </div>
        )}

        {/* DASHBOARD CONTENT */}
        {!loading && !error && summary && (
          <>

            <h5 className="fm-muted mb-3">
              Overview - {getMonthName(month, year)}
            </h5>

            {/* SUMMARY CARDS */}
            <div className="row g-3 mb-4">
              <SummaryCard
                title="Monthly Savings"
                value={currency(summary.savings)}
                icon={<FaWallet />}
                color="#35D399"
              />

              <SummaryCard
                title="Total Income"
                value={currency(summary.totalIncome)}
                icon={<FaArrowUp />}
                color="#35D399"
              />

              <SummaryCard
                title="Total Expenses"
                value={currency(summary.totalExpenses)}
                icon={<FaArrowDown />}
                color="#F87171"
              />

              <SummaryCard
                title="Savings Rate"
                value={`${Number(
                  summary.savingsRate || 0
                ).toFixed(1)}%`}
                icon={<FaPiggyBank />}
                color="#35D399"
              />
            </div>

            {/* AI INSIGHTS */}
            <section className="mb-4">

              <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
                <div>
                  <h5 className="fw-bold mb-1">
                    AI Financial Insights
                  </h5>

                  <p className="fm-muted small mb-0">
                    Automated analysis for{" "}
                    {aiInsights?.period || "the selected month"}.
                  </p>
                </div>

                <span
                  className="badge rounded-pill px-3 py-2"
                  style={{
                    background: "#35D39918",
                    color: "#35D399",
                  }}
                >
                  ✦ AI powered
                </span>
              </div>

              {aiLoading && !aiInsights && (
                <div className="fm-card mb-3">
                  <div className="d-flex align-items-center gap-2">
                    <div
                      className="spinner-border spinner-border-sm"
                      style={{ color: "#35D399" }}
                    />
                    <span className="fm-muted">
                      Generating AI insights...
                    </span>
                  </div>
                </div>
              )}

              {aiInsights && (
                <>
                  {/* AI SUMMARY */}
                  <div className="row g-3 mb-4">
                    <SummaryCard
                      title="AI Income"
                      value={currency(aiInsights.totalIncome)}
                      icon={<FaArrowUp />}
                      color="#35D399"
                    />

                    <SummaryCard
                      title="AI Expenses"
                      value={currency(aiInsights.totalExpenses)}
                      icon={<FaArrowDown />}
                      color="#F87171"
                    />

                    <SummaryCard
                      title="AI Savings"
                      value={currency(aiInsights.savings)}
                      icon={<FaWallet />}
                      color={
                        Number(aiInsights.savings) >= 0
                          ? "#35D399"
                          : "#F87171"
                      }
                    />
                  </div>

                  <div className="row g-3 mb-4">

                    {/* TOP CATEGORIES */}
                    <div className="col-lg-6">
                      <div className="fm-card h-100">
                        <h5 className="fm-card-title mb-1">
                          Top 3 Spending Categories
                        </h5>

                        <p className="fm-muted small mb-3">
                          Where your money is going
                        </p>

                        {aiInsights.topCategories?.length > 0 ? (
                          aiInsights.topCategories.map(
                            (item, index) => {
                              const amount = Number(
                                item.amount || 0
                              );

                              const percentage =
                                totalExpenses > 0
                                  ? Math.min(
                                      (amount / totalExpenses) *
                                        100,
                                      100
                                    )
                                  : 0;

                              const color =
                                COLORS[index % COLORS.length];

                              return (
                                <div
                                  key={item.category}
                                  className="mb-3"
                                >
                                  <div className="d-flex justify-content-between align-items-center mb-2">
                                    <span className="fw-semibold">
                                      {index + 1}.{" "}
                                      {item.category}
                                    </span>

                                    <div className="text-end">
                                      <strong>
                                        {currency(amount)}
                                      </strong>
                                      <div className="fm-muted small">
                                        {percentage.toFixed(1)}%
                                      </div>
                                    </div>
                                  </div>

                                  <div
                                    className="progress"
                                    style={{
                                      height: 7,
                                      background: "#252D35",
                                    }}
                                  >
                                    <div
                                      className="progress-bar"
                                      style={{
                                        width: `${percentage}%`,
                                        background: color,
                                      }}
                                    />
                                  </div>
                                </div>
                              );
                            }
                          )
                        ) : (
                          <p className="fm-muted">
                            No category spending available.
                          </p>
                        )}
                      </div>
                    </div>

                    {/* MONTHLY COMPARISON */}
                    <div className="col-lg-6">
                      <div className="fm-card h-100">
                        <h5 className="fm-card-title mb-1">
                          Monthly Expense Comparison
                        </h5>

                        <p className="fm-muted small mb-3">
                          Compared with the previous month
                        </p>

                        {aiInsights.monthlyComparison ? (
                          (() => {
                            const comparison =
                              aiInsights.monthlyComparison;

                            const previous = Number(
                              comparison.previousMonthExpenses || 0
                            );

                            const current = Number(
                              comparison.currentMonthExpenses || 0
                            );

                            const maxAmount = Math.max(
                              previous,
                              current,
                              1
                            );

                            const difference = current - previous;

                            const percentage =
                              previous > 0
                                ? (Math.abs(difference) /
                                    previous) *
                                  100
                                : current > 0
                                  ? 100
                                  : 0;

                            const increased =
                              comparison.status === "INCREASED";

                            const statusColor = increased
                              ? "#F87171"
                              : "#35D399";

                            return (
                              <>
                                {[
                                  {
                                    label: "Previous month",
                                    amount: previous,
                                    color: "#60A5FA",
                                  },
                                  {
                                    label: "Current month",
                                    amount: current,
                                    color: statusColor,
                                  },
                                ].map((item) => (
                                  <div
                                    className="mb-3"
                                    key={item.label}
                                  >
                                    <div className="d-flex justify-content-between mb-2">
                                      <span className="fm-muted">
                                        {item.label}
                                      </span>
                                      <strong>
                                        {currency(item.amount)}
                                      </strong>
                                    </div>

                                    <div
                                      className="progress"
                                      style={{
                                        height: 9,
                                        background: "#252D35",
                                      }}
                                    >
                                      <div
                                        className="progress-bar"
                                        style={{
                                          width: `${
                                            (item.amount /
                                              maxAmount) *
                                            100
                                          }%`,
                                          background: item.color,
                                        }}
                                      />
                                    </div>
                                  </div>
                                ))}

                                <div className="border-top pt-3 mt-3">
                                  <div className="d-flex justify-content-between">
                                    <span className="fm-muted">
                                      Expense difference
                                    </span>

                                    <strong
                                      style={{
                                        color: statusColor,
                                      }}
                                    >
                                      {difference > 0 ? "+" : ""}
                                      {currency(difference)}
                                    </strong>
                                  </div>

                                  <div
                                    className="mt-2"
                                    style={{
                                      color: statusColor,
                                    }}
                                  >
                                    <strong>
                                      {percentage.toFixed(2)}%
                                    </strong>

                                    <span className="small ms-2">
                                      {increased
                                        ? "Expenses increased"
                                        : difference < 0
                                          ? "Expenses decreased"
                                          : "Expenses remained the same"}
                                    </span>
                                  </div>
                                </div>
                              </>
                            );
                          })()
                        ) : (
                          <p className="fm-muted">
                            No monthly comparison available.
                          </p>
                        )}
                      </div>
                    </div>
                  </div>

                  {/* UNUSUAL SPENDING */}
                  <div className="fm-card mb-4">
                    <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
                      <div>
                        <h5 className="fm-card-title mb-1">
                          Unusual Spending Alerts
                        </h5>

                        <p className="fm-muted small mb-0">
                          Categories that need your attention
                        </p>
                      </div>

                      <span
                        className="badge rounded-pill px-3 py-2"
                        style={{
                          background:
                            aiInsights.unusualSpending?.length > 0
                              ? "#F8717118"
                              : "#35D39918",
                          color:
                            aiInsights.unusualSpending?.length > 0
                              ? "#F87171"
                              : "#35D399",
                        }}
                      >
                        {aiInsights.unusualSpending?.length || 0} alerts
                      </span>
                    </div>

                    {aiInsights.unusualSpending?.length > 0 ? (
                      <div className="row g-3">
                        {aiInsights.unusualSpending.map(
                          (alert) => {
                            const isNew =
                              alert.status === "NEW SPENDING";

                            const alertColor = isNew
                              ? "#FBBF24"
                              : "#F87171";

                            return (
                              <div
                                className="col-12 col-md-6"
                                key={alert.category}
                              >
                                <div
                                  className="h-100 p-3 rounded-3"
                                  style={{
                                    background: `${alertColor}0D`,
                                    border: `1px solid ${alertColor}35`,
                                  }}
                                >
                                  <div className="d-flex justify-content-between mb-3">
                                    <div>
                                      <h6 className="fw-bold mb-1">
                                        {alert.category}
                                      </h6>

                                      <span
                                        className="badge rounded-pill"
                                        style={{
                                          background: `${alertColor}20`,
                                          color: alertColor,
                                        }}
                                      >
                                        {alert.status}
                                      </span>
                                    </div>

                                    <span
                                      style={{
                                        color: alertColor,
                                        fontSize: 20,
                                      }}
                                    >
                                      {isNew ? "✦" : "⚠"}
                                    </span>
                                  </div>

                                  <h5
                                    className="fw-bold mb-1"
                                    style={{
                                      color: alertColor,
                                    }}
                                  >
                                    +{currency(alert.increase)}
                                  </h5>

                                  {alert.percentageIncrease != null ? (
                                    <p className="small mb-3">
                                      {Number(
                                        alert.percentageIncrease
                                      ).toFixed(2)}
                                      % increase compared with previous month
                                    </p>
                                  ) : (
                                    <p className="small fm-muted mb-3">
                                      First recorded spending in this category.
                                    </p>
                                  )}

                                  <div className="d-flex justify-content-between border-top pt-2">
                                    <div>
                                      <p className="fm-muted small mb-1">
                                        Previous
                                      </p>
                                      <strong>
                                        {currency(
                                          alert.previousAmount
                                        )}
                                      </strong>
                                    </div>

                                    <div className="text-end">
                                      <p className="fm-muted small mb-1">
                                        Current
                                      </p>
                                      <strong>
                                        {currency(
                                          alert.currentAmount
                                        )}
                                      </strong>
                                    </div>
                                  </div>
                                </div>
                              </div>
                            );
                          }
                        )}
                      </div>
                    ) : (
                      <p className="fm-muted mb-0">
                        No unusual spending detected.
                        Your spending looks stable.
                      </p>
                    )}
                  </div>
                </>
              )}

              {!aiLoading && !aiInsights && (
                <div className="fm-card mb-4">
                  <p className="fm-muted mb-0">
                    AI insights are currently unavailable.
                    Your financial dashboard is still working.
                  </p>
                </div>
              )}
            </section>

            {/* AI FINANCIAL RECOMMENDATIONS */}
            <section className="fm-card mb-4">
              <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
                <div>
                  <h5 className="fm-card-title mb-1">
                    ✦ AI Financial Recommendations
                  </h5>

                  <p className="fm-muted small mb-0">
                    Personalized suggestions based on your actual financial activity.
                  </p>
                </div>

                <span
                  className="badge rounded-pill px-3 py-2"
                  style={{
                    background: "#35D39918",
                    color: "#35D399",
                  }}
                >
                  AI powered
                </span>
              </div>

              {aiLoading && !recommendations && (
                <p className="fm-muted">
                  Generating financial recommendations...
                </p>
              )}

              {recommendations?.recommendations?.length > 0 ? (
                <>
                  <div className="row g-3 mb-4">
                    {[
                      {
                        title: "Monthly Income",
                        amount: recommendations.totalIncome,
                        color: "#35D399",
                      },
                      {
                        title: "Monthly Expenses",
                        amount: recommendations.totalExpenses,
                        color: "#F87171",
                      },
                      {
                        title: "Monthly Savings",
                        amount: recommendations.savings,
                        color:
                          Number(recommendations.savings) >= 0
                            ? "#35D399"
                            : "#F87171",
                      },
                    ].map((item) => (
                      <div
                        className="col-12 col-md-4"
                        key={item.title}
                      >
                        <div
                          className="p-3 rounded-3 h-100"
                          style={{
                            background: "#252D3545",
                          }}
                        >
                          <p className="fm-muted small mb-1">
                            {item.title}
                          </p>

                          <h5
                            className="fw-bold mb-0"
                            style={{ color: item.color }}
                          >
                            {currency(item.amount)}
                          </h5>
                        </div>
                      </div>
                    ))}
                  </div>

                  <h6 className="fw-bold mb-3">
                    Suggestions for {recommendations.period}
                  </h6>

                  <div className="d-flex flex-column gap-3">
                    {recommendations.recommendations.map(
                      (recommendation, index) => (
                        <div
                          key={index}
                          className="d-flex align-items-start gap-3 p-3 rounded-3"
                          style={{
                            background: "#252D3545",
                            border: "1px solid #252D35",
                          }}
                        >
                          <div
                            className="d-flex align-items-center justify-content-center rounded-circle flex-shrink-0"
                            style={{
                              width: 32,
                              height: 32,
                              background: "#35D39918",
                              color: "#35D399",
                              fontWeight: 700,
                            }}
                          >
                            {index + 1}
                          </div>

                          <p
                            className="mb-0"
                            style={{ lineHeight: 1.7 }}
                          >
                            {recommendation}
                          </p>
                        </div>
                      )
                    )}
                  </div>
                </>
              ) : (
                !aiLoading && (
                  <p className="fm-muted mb-0">
                    No financial recommendations available.
                  </p>
                )
              )}
            </section>

            {/* CHARTS */}
            <div className="row g-3 mb-4">

              {/* INCOME VS EXPENSES */}
              <div className="col-lg-8">
                <div className="fm-card">
                  <h5 className="fm-card-title mb-4">
                    Income vs Expenses
                  </h5>

                  {monthlyData.length > 0 ? (
                    <div
                      style={{
                        width: "100%",
                        height: 300,
                      }}
                    >
                      <ResponsiveContainer>
                        <BarChart data={monthlyData}>
                          <CartesianGrid
                            strokeDasharray="3 3"
                            vertical={false}
                            stroke="#252D35"
                          />

                          <XAxis
                            dataKey="month"
                            tick={{ fill: "#89939F" }}
                          />

                          <YAxis
                            tick={{ fill: "#89939F" }}
                          />

                          <Tooltip
                            contentStyle={{
                              background: "#151B21",
                              border: "1px solid #252D35",
                              borderRadius: 8,
                              color: "#F5F7FA",
                            }}
                            formatter={(value) =>
                              currency(value)
                            }
                          />

                          <Bar
                            dataKey="income"
                            name="Income"
                            fill="#35D399"
                            radius={[5, 5, 0, 0]}
                          />

                          <Bar
                            dataKey="expenses"
                            name="Expenses"
                            fill="#F87171"
                            radius={[5, 5, 0, 0]}
                          />
                        </BarChart>
                      </ResponsiveContainer>
                    </div>
                  ) : (
                    <p className="fm-muted py-5 text-center">
                      No monthly analytics available yet.
                    </p>
                  )}
                </div>
              </div>

              {/* EXPENSE CATEGORIES */}
              <div className="col-lg-4">
                <div className="fm-card">
                  <h5 className="fm-card-title mb-3">
                    Expense Categories
                  </h5>

                  {categoryData.length > 0 ? (
                    <>
                      <div
                        style={{
                          width: "100%",
                          height: 230,
                        }}
                      >
                        <ResponsiveContainer>
                          <PieChart>
                            <Pie
                              data={categoryData}
                              dataKey="totalAmount"
                              nameKey="category"
                              innerRadius={55}
                              outerRadius={85}
                              paddingAngle={4}
                            >
                              {categoryData.map(
                                (item, index) => (
                                  <Cell
                                    key={item.category}
                                    fill={
                                      COLORS[
                                        index % COLORS.length
                                      ]
                                    }
                                  />
                                )
                              )}
                            </Pie>

                            <Tooltip
                              contentStyle={{
                                background: "#151B21",
                                border: "1px solid #252D35",
                                borderRadius: 8,
                                color: "#F5F7FA",
                              }}
                              formatter={(value) =>
                                currency(value)
                              }
                            />
                          </PieChart>
                        </ResponsiveContainer>
                      </div>

                      {categoryData.map(
                        (item, index) => (
                          <div
                            key={item.category}
                            className="d-flex justify-content-between small mb-3"
                          >
                            <span className="fm-muted">
                              <span
                                className="me-2 d-inline-block rounded-circle"
                                style={{
                                  width: 9,
                                  height: 9,
                                  background:
                                    COLORS[
                                      index % COLORS.length
                                    ],
                                }}
                              />
                              {item.category}
                            </span>

                            <strong>
                              {currency(item.totalAmount)}
                            </strong>
                          </div>
                        )
                      )}
                    </>
                  ) : (
                    <p className="fm-muted py-4 text-center">
                      No expense data available for this month.
                    </p>
                  )}
                </div>
              </div>
            </div>

            {/* RECENT TRANSACTIONS */}
            <div className="fm-card">
              <div className="d-flex justify-content-between align-items-center mb-3">
                <h5 className="fm-card-title mb-0">
                  Recent Transactions
                </h5>

                <span className="fm-muted small">
                  {transactions.length} transactions
                </span>
              </div>

              <div className="table-responsive">
                <table className="table fm-table align-middle">
                  <thead>
                    <tr>
                      <th>Description</th>
                      <th>Category</th>
                      <th>Date</th>
                      <th className="text-end">Amount</th>
                    </tr>
                  </thead>

                  <tbody>
                    {transactions.length > 0 ? (
                      transactions
                        .slice(0, 5)
                        .map((transaction) => {
                          const isIncome =
                            transaction.type?.toUpperCase() ===
                            "INCOME";

                          const amount =
                            transaction.amount ??
                            transaction.credit ??
                            transaction.debit ??
                            0;

                          return (
                            <tr key={transaction.id}>
                              <td>
                                {transaction.description}
                              </td>

                              <td className="fm-muted">
                                {transaction.category || "OTHER"}
                              </td>

                              <td className="fm-muted">
                                {transaction.transactionDate}
                              </td>

                              <td
                                className={`text-end fw-bold ${
                                  isIncome
                                    ? "fm-positive"
                                    : "fm-danger"
                                }`}
                              >
                                {isIncome ? "+" : "-"}
                                {currency(amount)}
                              </td>
                            </tr>
                          );
                        })
                    ) : (
                      <tr>
                        <td
                          colSpan="4"
                          className="text-center fm-muted py-4"
                        >
                          No transactions found for this month.
                        </td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>

          </>
        )}

        {/* EMPTY DASHBOARD */}
        {!loading && !error && !summary && (
          <div className="fm-card text-center py-5">
            <h5>No dashboard data available</h5>

            <p className="fm-muted mb-0">
              Upload and confirm a bank statement to get started.
            </p>
          </div>
        )}

      </main>
    </div>
  );
};

export default Dashboard;
