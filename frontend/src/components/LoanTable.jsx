import { Link } from "react-router-dom";

export default function LoanTable({ loans, onApprove, onReject }) {
  if (!loans.length) {
    return <div className="empty-state">No loan applications yet.</div>;
  }

  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Amount</th>
            <th>Purpose</th>
            <th>Status</th>
            <th>Risk</th>
            <th>Recommendation</th>
            <th>Files</th>
            {(onApprove || onReject) && <th>Decision</th>}
          </tr>
        </thead>
        <tbody>
          {loans.map((loan) => (
            <tr key={loan.id}>
              <td>₹{Number(loan.amount).toLocaleString("en-IN")}</td>
              <td>{loan.purpose}</td>
              <td>
                <span className={`status ${loan.status?.toLowerCase()}`}>{loan.status}</span>
              </td>
              <td>
                {loan.riskScore == null ? (
                  <span className="muted">Pending</span>
                ) : (
                  <span className={`risk risk-${loan.riskLevel?.toLowerCase()}`}>
                    {loan.riskScore} · {loan.riskLevel}
                  </span>
                )}
              </td>
              <td>{loan.aiRecommendation || "Awaiting AI review"}</td>
              <td>
                <Link className="text-link" to={`/loans/${loan.id}/documents`}>
                  Documents
                </Link>
              </td>
              {(onApprove || onReject) && (
                <td className="actions">
                  <button type="button" onClick={() => onApprove(loan.id)}>
                    Approve
                  </button>
                  <button type="button" onClick={() => onReject(loan.id)}>
                    Reject
                  </button>
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
