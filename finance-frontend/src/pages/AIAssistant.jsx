
import { useState } from "react";
import API from "../services/api";
import {
  FaRobot,
  FaPaperPlane,
  FaChartLine,
  FaTrophy,
  FaCalendarAlt,
  FaExclamationTriangle,
  FaSpinner,
  FaUser,
} from "react-icons/fa";

const quickActions = [
  {
    title: "Spending Analysis",
    description: "Analyze my spending this month",
    question: "Analyze my spending this month",
    icon: FaChartLine,
  },
  {
    title: "Top 3 Categories",
    description: "Show my top 3 spending categories",
    question: "Show my top 3 spending categories this month",
    icon: FaTrophy,
  },
  {
    title: "Monthly Comparison",
    description: "Compare this month with last month",
    question: "Compare my spending this month with last month",
    icon: FaCalendarAlt,
  },
  {
    title: "Unusual Spending",
    description: "Find unusual spending increases",
    question: "Identify my unusual spending this month",
    icon: FaExclamationTriangle,
  },
  {
    title: "Highest Spending",
    description: "Find my highest spending category",
    question: "What is my highest spending category this month?",
    icon: FaChartLine,
  },
];

const formatMessage = (content) => {
  return content.split("\n").map((line, index) => {
    const trimmed = line.trim();

    if (!trimmed) {
      return <div key={index} className="ai-line-space" />;
    }

    const isHeading =
      trimmed.includes("SUMMARY") ||
      trimmed.includes("ANALYSIS") ||
      trimmed.includes("COMPARISON") ||
      trimmed.includes("INSIGHTS");

    const isBullet =
      trimmed.startsWith("* ") ||
      trimmed.startsWith("- ");

    return (
      <div
        key={index}
        className={`ai-formatted-line ${
          isHeading ? "ai-response-heading" : ""
        } ${isBullet ? "ai-response-bullet" : ""}`}
      >
        {isBullet ? trimmed.slice(2) : trimmed}
      </div>
    );
  });
};

const AiAssistant = () => {
  const [messages, setMessages] = useState([
    {
      role: "assistant",
      content:
        "Hello! I'm your FinanceMe AI assistant. I can analyze your expenses, compare monthly spending, identify unusual transactions, and answer questions about your finances.",
    },
  ]);

  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const sendMessage = async (question) => {
    const message = question.trim();

    if (!message || loading) return;

    setInput("");
    setError("");

    setMessages((previous) => [
      ...previous,
      { role: "user", content: message },
    ]);

    setLoading(true);

    try {
      const response = await API.post("/ai/chat", {
        message,
      });

      const reply = response.data?.reply;

      setMessages((previous) => [
        ...previous,
        {
          role: "assistant",
          content:
            reply || "I couldn't generate a response. Please try again.",
        },
      ]);
    } catch (err) {
      console.error("AI Assistant error:", err);

      setError(
        err.response?.data?.message ||
          err.response?.data?.error ||
          "Unable to connect to AI. Please check your backend and try again."
      );
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = (event) => {
    event.preventDefault();
    sendMessage(input);
  };

  return (
    <div className="ai-page container-fluid p-4">
      <div className="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-3">
        <div>
          <h3 className="text-white fw-bold mb-1">
            AI Financial Assistant
          </h3>
          <p className="text-secondary mb-0">
            Understand your finances with intelligent insights.
          </p>
        </div>

        <div className="ai-status">
          <span className="ai-status-dot"></span>
          AI Assistant
        </div>
      </div>

      <div className="mb-4">
        <h5 className="text-white mb-3">Quick Analysis</h5>

        <div className="row g-3">
          {quickActions.map((action) => {
            const Icon = action.icon;

            return (
              <div className="col-12 col-sm-6 col-xl-4" key={action.title}>
                <button
                  className="ai-action-card w-100 text-start"
                  onClick={() => sendMessage(action.question)}
                  disabled={loading}
                >
                  <div className="ai-action-icon">
                    <Icon />
                  </div>

                  <div>
                    <h6 className="text-white mb-1">
                      {action.title}
                    </h6>
                    <small className="text-secondary">
                      {action.description}
                    </small>
                  </div>
                </button>
              </div>
            );
          })}
        </div>
      </div>

      <div className="ai-chat-card">
        <div className="ai-chat-header">
          <div className="d-flex align-items-center gap-3">
            <div className="ai-avatar">
              <FaRobot />
            </div>

            <div>
              <h5 className="text-white mb-0">
                FinanceMe AI
              </h5>
              <small className="text-secondary">
                Your personal financial assistant
              </small>
            </div>
          </div>
        </div>

        <div className="ai-chat-messages">
          {messages.map((message, index) => (
            <div
              key={index}
              className={`ai-message-row ${
                message.role === "user"
                  ? "ai-message-user"
                  : "ai-message-assistant"
              }`}
            >
              <div className="ai-message-avatar">
                {message.role === "user" ? <FaUser /> : <FaRobot />}
              </div>

              <div className="ai-message-content">
                <small className="ai-message-label">
                  {message.role === "user" ? "You" : "FinanceMe AI"}
                </small>

                <div className="ai-message-bubble">
                  {message.role === "assistant"
                    ? formatMessage(message.content)
                    : message.content}
                </div>
              </div>
            </div>
          ))}

          {loading && (
            <div className="ai-message-row ai-message-assistant">
              <div className="ai-message-avatar">
                <FaRobot />
              </div>

              <div className="ai-message-content">
                <small className="ai-message-label">
                  FinanceMe AI
                </small>

                <div className="ai-message-bubble ai-loading">
                  <FaSpinner className="ai-spin me-2" />
                  Analyzing your financial data...
                </div>
              </div>
            </div>
          )}

          {error && (
            <div className="alert alert-danger mt-3 mb-0">
              {error}
            </div>
          )}
        </div>

        <form className="ai-chat-input" onSubmit={handleSubmit}>
          <input
            type="text"
            className="form-control"
            placeholder="Ask something about your finances..."
            value={input}
            onChange={(event) => setInput(event.target.value)}
            disabled={loading}
          />

          <button
            type="submit"
            className="ai-send-btn"
            disabled={loading || !input.trim()}
            aria-label="Send message"
          >
            <FaPaperPlane />
          </button>
        </form>
      </div>
    </div>
  );
};

export default AiAssistant;
