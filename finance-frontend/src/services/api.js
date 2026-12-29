
import axios from "axios";

const API = axios.create({
  baseURL: "http://localhost:8081/api",
  // Stop waiting after 15 seconds
  headers: {
    "Content-Type": "application/json",
  },
});

// Attach JWT token automatically
API.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("token");

    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }

    console.log("API Request:", config.method?.toUpperCase(), config.url);

    return config;
  },
  (error) => Promise.reject(error)
);

// Log API responses and errors
API.interceptors.response.use(
  (response) => {
    console.log("API Success:", response.config.url, response.status);
    return response;
  },
  (error) => {
    console.error(
      "API Failed:",
      error.config?.url,
      error.response?.status || error.code,
      error.response?.data || error.message
    );

    return Promise.reject(error);
  }
);

// TRANSACTIONS
export const getAllTransactions = () =>
  API.get("/transactions");

export const getMonthlyTransactions = (year, month) =>
  API.get("/transactions/monthly", {
    params: { year, month },
  });

export const getMonthlySummary = (year, month) =>
  API.get("/transactions/summary/monthly", {
    params: { year, month },
  });

export const getMonthlyAnalytics = () =>
  API.get("/transactions/analytics/monthly");

export const getCategoryAnalytics = (year, month) =>
  API.get("/transactions/analytics/categories", {
    params: { year, month },
  });

export const deleteTransaction = (id) =>
  API.delete(`/transactions/${id}`);

// AI FEATURES
export const getAiInsights = (year, month) =>
  API.get("/ai/insights", {
    params: { year, month },
  });

export const getFinancialRecommendations = (year, month) =>
  API.get("/ai/recommendations", {
    params: { year, month },
  });

// BANK STATEMENT UPLOAD
export const uploadStatement = (file) => {
  const formData = new FormData();
  formData.append("file", file);

  return API.post("/statements/upload", formData, {
    headers: {
      "Content-Type": "multipart/form-data",
    },
  });
};

// CONFIRM TRANSACTIONS
export const confirmTransactions = (transactions) => {
  const token = localStorage.getItem("token");

  const payload =
    typeof transactions === "string"
      ? JSON.parse(transactions)
      : transactions;

  if (!Array.isArray(payload)) {
    throw new Error("Transactions must be a JSON array.");
  }

  if (!token) {
    throw new Error("JWT token not found. Please log in again.");
  }

  return API.post("/transactions/confirm", payload);
};

// BUDGET MANAGEMENT
export const createBudget = (budgetData) =>
  API.post("/budgets", budgetData);

export const getBudgets = (year, month) =>
  API.get("/budgets", {
    params: { year, month },
  });

export const deleteBudget = (id) =>
  API.delete(`/budgets/${id}`);

// FINANCIAL GOALS
export const createGoal = (goalData) =>
  API.post("/goals", goalData);

export const getGoals = () =>
  API.get("/goals");

export const addGoalSavings = (id, amount) =>
  API.post(`/goals/${id}/savings`, null, {
    params: { amount },
  });

export const deleteGoal = (id) =>
  API.delete(`/goals/${id}`);

// RECURRING EXPENSES
export const createRecurringExpense = (expenseData) =>
  API.post("/recurring-expenses", expenseData);

export const getRecurringExpenses = () =>
  API.get("/recurring-expenses");

export const deleteRecurringExpense = (id) =>
  API.delete(`/recurring-expenses/${id}`);

export const getRecurringPaymentHistory = (id) =>
  API.get(`/recurring-expenses/${id}/payments`);

export default API;
