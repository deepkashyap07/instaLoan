import { useEffect, useMemo, useState } from "react";

import LoanTable from "../components/LoanTable.jsx";
import api from "../services/api.js";

export default function AdminDashboard() {
  const [loans, setLoans] = useState([]);
  const [filters, setFilters] = useState({
    query: "",
    status: "ALL",
    risk: "ALL",
  });
  const [pageInfo, setPageInfo] = useState({
    page: 0,
    size: 10,
    totalElements: 0,
    totalPages: 0,
    first: true,
    last: true,
  });
  const [error, setError] = useState("");

  async function loadLoans(page = pageInfo.page, size = pageInfo.size) {
    try {
      const response = await api.get("/api/admin/loans", { params: { page, size } });
      setLoans(response.data.content);
      setPageInfo({
        page: response.data.page,
        size: response.data.size,
        totalElements: response.data.totalElements,
        totalPages: response.data.totalPages,
        first: response.data.first,
        last: response.data.last,
      });
    } catch (err) {
      setError("Admin loans could not be loaded. Your account may not have ADMIN role.");
    }
  }

  useEffect(() => {
    loadLoans(0, pageInfo.size);
  }, []);

  async function decide(id, action) {
    const reason = window.prompt(`Reason to ${action} this loan?`) || "";
    await api.patch(`/api/admin/loans/${id}/${action}`, { reason });
    loadLoans();
  }

  const filteredLoans = useMemo(() => {
    const query = filters.query.trim().toLowerCase();

    return loans.filter((loan) => {
      const matchesQuery =
        !query ||
        loan.purpose?.toLowerCase().includes(query) ||
        loan.panNumber?.toLowerCase().includes(query) ||
        loan.phoneNumber?.includes(query) ||
        loan.id?.toLowerCase().includes(query);
      const matchesStatus = filters.status === "ALL" || loan.status === filters.status;
      const matchesRisk = filters.risk === "ALL" || loan.riskLevel === filters.risk;

      return matchesQuery && matchesStatus && matchesRisk;
    });
  }, [loans, filters]);

  function updateFilter(event) {
    setFilters({ ...filters, [event.target.name]: event.target.value });
  }

  function resetFilters() {
    setFilters({ query: "", status: "ALL", risk: "ALL" });
  }

  function changePage(nextPage) {
    loadLoans(nextPage, pageInfo.size);
  }

  function changePageSize(event) {
    loadLoans(0, Number(event.target.value));
  }

  return (
    <section className="page-stack">
      <div className="section-header">
        <div>
          <span className="eyebrow">Admin review</span>
          <h2>All applications</h2>
        </div>
      </div>

      <div className="filter-bar surface">
        <label>
          Search
          <input
            name="query"
            placeholder="Purpose, PAN, phone, loan ID"
            value={filters.query}
            onChange={updateFilter}
          />
        </label>
        <label>
          Status
          <select name="status" value={filters.status} onChange={updateFilter}>
            <option value="ALL">All statuses</option>
            <option value="UNDER_REVIEW">Under review</option>
            <option value="APPROVED">Approved</option>
            <option value="REJECTED">Rejected</option>
          </select>
        </label>
        <label>
          Risk
          <select name="risk" value={filters.risk} onChange={updateFilter}>
            <option value="ALL">All risks</option>
            <option value="LOW">Low</option>
            <option value="MEDIUM">Medium</option>
            <option value="HIGH">High</option>
          </select>
        </label>
        <label>
          Page size
          <select value={pageInfo.size} onChange={changePageSize}>
            <option value="5">5 rows</option>
            <option value="10">10 rows</option>
            <option value="20">20 rows</option>
            <option value="50">50 rows</option>
          </select>
        </label>
        <button className="ghost-link" type="button" onClick={resetFilters}>
          Reset
        </button>
      </div>

      <div className="metrics-grid">
        <Metric label="Total" value={pageInfo.totalElements} />
        <Metric label="Showing" value={filteredLoans.length} />
        <Metric label="Review" value={loans.filter((loan) => loan.status === "UNDER_REVIEW").length} />
        <Metric label="High risk" value={loans.filter((loan) => loan.riskLevel === "HIGH").length} />
      </div>

      {error && <div className="error-box">{error}</div>}
      <LoanTable loans={filteredLoans} onApprove={(id) => decide(id, "approve")} onReject={(id) => decide(id, "reject")} />
      <div className="pagination-bar surface">
        <span>
          Page {pageInfo.totalPages === 0 ? 0 : pageInfo.page + 1} of {pageInfo.totalPages}
        </span>
        <div>
          <button className="ghost-link" type="button" disabled={pageInfo.first} onClick={() => changePage(pageInfo.page - 1)}>
            Previous
          </button>
          <button className="ghost-link" type="button" disabled={pageInfo.last} onClick={() => changePage(pageInfo.page + 1)}>
            Next
          </button>
        </div>
      </div>
    </section>
  );
}

function Metric({ label, value }) {
  return (
    <div className="metric">
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}
