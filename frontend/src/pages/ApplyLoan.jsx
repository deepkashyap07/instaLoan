import { useState } from "react";
import { Navigate, useNavigate } from "react-router-dom";

import api from "../services/api.js";
import { getCurrentUser } from "../services/auth.js";

export default function ApplyLoan() {
  const navigate = useNavigate();
  const user = getCurrentUser();
  const [form, setForm] = useState({
    amount: "",
    purpose: "",
    monthlyIncome: "",
    employmentType: "SALARIED",
    phoneNumber: "",
    panNumber: "",
    aadhaarLast4: "",
    address: "",
    creditScore: "",
  });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  if (user?.role === "ADMIN") {
    return <Navigate to="/admin" replace />;
  }

  function updateField(event) {
    setForm({ ...form, [event.target.name]: event.target.value });
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setLoading(true);

    try {
      await api.post("/api/loans", {
        ...form,
        amount: Number(form.amount),
        monthlyIncome: Number(form.monthlyIncome),
        creditScore: Number(form.creditScore),
        panNumber: form.panNumber.toUpperCase(),
      });
      navigate("/dashboard");
    } catch (err) {
      if (err.response?.status === 403) {
        setError("Loan submission is available only for borrower accounts. Please sign in with a borrower account.");
      } else {
        setError("Loan submission failed. Confirm backend and AI service are running.");
      }
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="page-stack narrow">
      <div className="section-header">
        <div>
          <span className="eyebrow">AI assisted review</span>
          <h2>Apply for a loan</h2>
        </div>
      </div>

      <form className="form surface" onSubmit={handleSubmit}>
        <label>
          Loan amount
          <input name="amount" type="number" min="1" value={form.amount} onChange={updateField} required />
        </label>
        <label>
          Monthly income
          <input name="monthlyIncome" type="number" min="1" value={form.monthlyIncome} onChange={updateField} required />
        </label>
        <label>
          Purpose
          <input name="purpose" value={form.purpose} onChange={updateField} required />
        </label>
        <label>
          Employment type
          <select name="employmentType" value={form.employmentType} onChange={updateField}>
            <option value="SALARIED">Salaried</option>
            <option value="SELF_EMPLOYED">Self employed</option>
            <option value="BUSINESS">Business</option>
            <option value="OTHER">Other</option>
          </select>
        </label>
        <label>
          Phone number
          <input
            name="phoneNumber"
            inputMode="numeric"
            maxLength="10"
            pattern="[0-9]{10}"
            value={form.phoneNumber}
            onChange={updateField}
            required
          />
        </label>
        <label>
          PAN number
          <input
            name="panNumber"
            maxLength="10"
            pattern="[A-Za-z]{5}[0-9]{4}[A-Za-z]"
            value={form.panNumber}
            onChange={updateField}
            required
          />
        </label>
        <label>
          Aadhaar last 4 digits
          <input
            name="aadhaarLast4"
            inputMode="numeric"
            maxLength="4"
            pattern="[0-9]{4}"
            value={form.aadhaarLast4}
            onChange={updateField}
            required
          />
        </label>
        <label>
          Credit score
          <input
            name="creditScore"
            type="number"
            min="300"
            max="900"
            value={form.creditScore}
            onChange={updateField}
            required
          />
        </label>
        <label>
          Current address
          <input name="address" value={form.address} onChange={updateField} required />
        </label>

        {error && <div className="error-box">{error}</div>}

        <button className="primary-button" type="submit" disabled={loading}>
          {loading ? "Submitting..." : "Submit application"}
        </button>
      </form>
    </section>
  );
}
