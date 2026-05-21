import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";

import LoanTable from "../components/LoanTable.jsx";
import api from "../services/api.js";

export default function Dashboard() {
  const [loans, setLoans] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadLoans() {
      try {
        const response = await api.get("/api/loans/my");
        setLoans(response.data);
      } catch (err) {
        setError("Could not load your loan applications.");
      } finally {
        setLoading(false);
      }
    }

    loadLoans();
  }, []);

  const stats = useMemo(() => {
    return {
      total: loans.length,
      underReview: loans.filter((loan) => loan.status === "UNDER_REVIEW").length,
      approved: loans.filter((loan) => loan.status === "APPROVED").length,
      avgRisk: calculateAverageRisk(loans),
    };
  }, [loans]);

  return (
    <section className="page-stack">
      <div className="section-header">
        <div>
          <span className="eyebrow">Borrower workspace</span>
          <h2>Your applications</h2>
        </div>
        <Link className="primary-button compact" to="/apply-loan">
          New application
        </Link>
      </div>

      <div className="metrics-grid">
        <Metric label="Total" value={stats.total} />
        <Metric label="Under review" value={stats.underReview} />
        <Metric label="Approved" value={stats.approved} />
        <Metric label="Average risk" value={stats.avgRisk} />
      </div>

      {error && <div className="error-box">{error}</div>}
      {loading ? <div className="empty-state">Loading applications...</div> : <LoanTable loans={loans} />}
    </section>
  );
}

function calculateAverageRisk(loans) {
  const scoredLoans = loans.filter((loan) => loan.riskScore != null);

  if (!scoredLoans.length) {
    return "N/A";
  }

  const totalRisk = scoredLoans.reduce((sum, loan) => sum + Number(loan.riskScore), 0);
  return Math.round(totalRisk / scoredLoans.length);
}

function Metric({ label, value }) {
  return (
    <div className="metric">
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}
