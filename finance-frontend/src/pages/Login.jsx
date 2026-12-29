
import { useState } from "react";
import API from "../services/api";

const Login = ({ onLogin, onRegister }) => {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleLogin = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const response = await API.post("/auth/login", {
        email,
        password,
      });

      const data = response.data;

      localStorage.setItem("token", data.token);
      localStorage.setItem("userName", data.name);
      localStorage.setItem("userEmail", data.email);

      onLogin();
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.error ||
        "Invalid email or password."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-vh-100 d-flex align-items-center justify-content-center bg-dark p-3">
      <div
        className="card border-secondary p-4"
        style={{
          width: "100%",
          maxWidth: "420px",
          background: "#151B21",
          color: "#F5F7FA",
        }}
      >
        <h2 className="text-center mb-2">FinanceMe AI</h2>
        <p className="text-center text-secondary mb-4">
          Your Personal AI Finance Assistant
        </p>

        <h4 className="mb-3">Welcome Back</h4>

        {error && (
          <div className="alert alert-danger">{error}</div>
        )}

        <form onSubmit={handleLogin}>
          <div className="mb-3">
            <label className="form-label">Email</label>
            <input
              type="email"
              className="form-control"
              placeholder="Enter your email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <div className="mb-3">
            <label className="form-label">Password</label>
            <input
              type="password"
              className="form-control"
              placeholder="Enter your password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>

          <button
            type="submit"
            className="btn btn-success w-100"
            disabled={loading}
          >
            {loading ? "Signing in..." : "Login"}
          </button>
        </form>

        <p className="text-center text-secondary mt-4 mb-0">
          Don't have an account?{" "}
          <button
            className="btn btn-link text-success p-0"
            type="button"
            onClick={onRegister}
          >
            Register
          </button>
        </p>
      </div>
    </div>
  );
};

export default Login;
