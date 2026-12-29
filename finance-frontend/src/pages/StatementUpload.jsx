
import { useRef, useState } from "react";

import {
  FaCloudUploadAlt,
  FaFilePdf,
  FaFileCsv,
  FaCheckCircle,
} from "react-icons/fa";

import {
  uploadStatement,
  confirmTransactions,
} from "../services/api";

const StatementUpload = () => {
  const fileInputRef = useRef(null);

  const [file, setFile] = useState(null);
  const [statement, setStatement] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const formatCurrency = (value) =>
    Number(value || 0).toLocaleString("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 2,
    });

  // Select and validate file
  const handleFileChange = (event) => {
    const selectedFile = event.target.files?.[0];

    setError("");
    setSuccess("");
    setStatement(null);

    if (!selectedFile) {
      setFile(null);
      return;
    }

    const extension = selectedFile.name
      .split(".")
      .pop()
      .toLowerCase();

    if (!["pdf", "csv"].includes(extension)) {
      setError("Only PDF and CSV files are supported.");
      setFile(null);
      event.target.value = "";
      return;
    }

    if (selectedFile.size > 10 * 1024 * 1024) {
      setError("File size must be less than 10MB.");
      setFile(null);
      event.target.value = "";
      return;
    }

    setFile(selectedFile);
  };

  // Upload, extract and automatically save transactions
  const handleUpload = async () => {
    if (!file) {
      setError("Please select a bank statement first.");
      return;
    }

    try {
      setLoading(true);
      setError("");
      setSuccess("");
      setStatement(null);

      // STEP 1: Upload PDF/CSV and extract transactions
      const uploadResponse = await uploadStatement(file);

      const extractedTransactions =
        uploadResponse.data.transactions;

      console.log("Extracted transactions:", extractedTransactions);

      if (
        !Array.isArray(extractedTransactions) ||
        extractedTransactions.length === 0
      ) {
        setError("No transactions were extracted.");
        return;
      }

      // Show extracted statement in preview
      setStatement(uploadResponse.data);

      // STEP 2: Send extracted transactions to save API
      const saveResponse = await confirmTransactions(
        extractedTransactions
      );

      const savedTransactions = saveResponse.data;

      if (!Array.isArray(savedTransactions)) {
        throw new Error("Invalid response received from save API.");
      }

      if (savedTransactions.length !== extractedTransactions.length) {
        throw new Error(
          `Only ${savedTransactions.length} of ${extractedTransactions.length} transactions were saved.`
        );
      }

      // STEP 3: Show successful database save
      setSuccess(
        `${savedTransactions.length} transactions extracted and saved successfully!`
      );

      console.log("Saved database records:", savedTransactions);

      // Clear selected file after successful save
      setFile(null);

      if (fileInputRef.current) {
        fileInputRef.current.value = "";
      }

    } catch (err) {
      console.error("Statement processing failed:", err);
      console.error("Backend response:", err.response?.data);

      setError(
        err.response?.data?.message ||
          err.response?.data?.error ||
          err.message ||
          "Statement processing failed."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      {/* Page Header */}
      <div className="mb-4">
        <h2 className="fw-bold">Bank Statement Upload</h2>
        <p className="fm-muted">
          Upload your bank statement and automatically save transactions.
        </p>
      </div>

      {/* Upload Section */}
      <div className="fm-card mb-4">
        <div
          className="text-center p-5"
          style={{
            border: "2px dashed #35434A",
            borderRadius: "12px",
          }}
        >
          <FaCloudUploadAlt
            size={55}
            className="fm-accent mb-3"
          />

          <h5>Upload your bank statement</h5>

          <p className="fm-muted">
            PDF or CSV · Maximum file size 10MB
          </p>

          <input
            ref={fileInputRef}
            type="file"
            accept=".pdf,.csv,application/pdf,text/csv"
            hidden
            onChange={handleFileChange}
          />

          <button
            type="button"
            className="btn btn-outline-success mt-3"
            onClick={() => fileInputRef.current?.click()}
            disabled={loading}
          >
            Choose File
          </button>

          {file && (
            <div className="mt-4">
              <div className="d-flex align-items-center justify-content-center gap-2">
                {file.name.toLowerCase().endsWith(".pdf") ? (
                  <FaFilePdf className="text-danger" />
                ) : (
                  <FaFileCsv className="fm-accent" />
                )}

                <span>{file.name}</span>
              </div>

              <button
                type="button"
                className="btn btn-success mt-3 px-4"
                onClick={handleUpload}
                disabled={loading || !file}
              >
                {loading
                  ? "Extracting & Saving..."
                  : "Upload & Save Statement"}
              </button>
            </div>
          )}
        </div>

        {/* Error Message */}
        {error && (
          <div className="alert alert-danger mt-3 mb-0">
            {error}
          </div>
        )}

        {/* Success Message */}
        {success && (
          <div className="alert alert-success mt-3 mb-0">
            {success}
          </div>
        )}
      </div>

      {/* Statement Results */}
      {statement && (
        <>
          {/* Summary */}
          <div className="fm-card mb-4">
            <div className="d-flex align-items-center gap-2 mb-3">
              <FaCheckCircle className="fm-accent" />
              <h5 className="mb-0">Statement Summary</h5>
            </div>

            <p className="fm-muted">
              File: {statement.fileName}
            </p>

            <div className="row g-3">
              <div className="col-md-4">
                <div className="fm-card">
                  <p className="fm-muted">Transactions</p>
                  <h4>{statement.totalTransactions}</h4>
                </div>
              </div>

              <div className="col-md-4">
                <div className="fm-card">
                  <p className="fm-muted">Income</p>
                  <h4 className="fm-accent">
                    {formatCurrency(statement.totalIncome)}
                  </h4>
                </div>
              </div>

              <div className="col-md-4">
                <div className="fm-card">
                  <p className="fm-muted">Expenses</p>
                  <h4 className="fm-danger">
                    {formatCurrency(statement.totalExpenses)}
                  </h4>
                </div>
              </div>
            </div>
          </div>

          {/* Category Breakdown */}
          <div className="fm-card mb-4">
            <h5 className="mb-3">Category Breakdown</h5>

            {Object.entries(statement.categoryExpenses || {}).map(
              ([category, amount]) => (
                <div
                  key={category}
                  className="d-flex justify-content-between border-bottom py-2"
                  style={{ borderColor: "#252D35" }}
                >
                  <span>{category}</span>
                  <span>{formatCurrency(amount)}</span>
                </div>
              )
            )}
          </div>

          {/* Transaction Review */}
          <div className="fm-card">
            <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
              <div>
                <h5 className="mb-1">Extracted Transactions</h5>
                <p className="fm-muted mb-0">
                  Transactions extracted from your statement.
                </p>
              </div>

              <span className="badge bg-success">
                {statement.transactions?.length || 0} Found
              </span>
            </div>

            <div className="table-responsive">
              <table className="table fm-table align-middle">
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Description</th>
                    <th>Category</th>
                    <th>Type</th>
                    <th className="text-end">Amount</th>
                  </tr>
                </thead>

                <tbody>
                  {statement.transactions?.map((transaction, index) => {
                    const isIncome =
                      transaction.type?.toUpperCase() === "INCOME" ||
                      Number(transaction.credit || 0) > 0;

                    const amount =
                      transaction.amount ??
                      (isIncome
                        ? transaction.credit
                        : transaction.debit) ??
                      transaction.credit ??
                      transaction.debit ??
                      0;

                    return (
                      <tr key={index}>
                        <td>{transaction.transactionDate || "-"}</td>

                        <td>{transaction.description || "-"}</td>

                        <td>{transaction.category || "OTHER"}</td>

                        <td>
                          <span
                            className={
                              isIncome
                                ? "fm-positive"
                                : "fm-negative"
                            }
                          >
                            {transaction.type ||
                              (isIncome ? "INCOME" : "EXPENSE")}
                          </span>
                        </td>

                        <td
                          className={`text-end ${
                            isIncome ? "fm-positive" : "fm-negative"
                          }`}
                        >
                          {formatCurrency(amount)}
                        </td>
                      </tr>
                    );
                  })}

                  {!statement.transactions?.length && (
                    <tr>
                      <td
                        colSpan="5"
                        className="text-center fm-muted py-4"
                      >
                        No transactions were extracted.
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </>
      )}
    </>
  );
};

export default StatementUpload;
