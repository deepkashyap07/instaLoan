import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";

import api from "../services/api.js";
import { getCurrentUser } from "../services/auth.js";

export default function LoanDocuments() {
  const { loanId } = useParams();
  const user = getCurrentUser();
  const isAdmin = user?.role === "ADMIN";
  const [loan, setLoan] = useState(null);
  const [documents, setDocuments] = useState([]);
  const [form, setForm] = useState({ documentType: "IDENTITY_PROOF", file: null });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function loadDocuments() {
    try {
      const [loanResponse, documentResponse] = await Promise.all([
        api.get(`/api/loans/${loanId}`),
        api.get(`/api/loans/${loanId}/documents`),
      ]);
      setLoan(loanResponse.data);
      setDocuments(documentResponse.data);
    } catch (err) {
      setError("Could not load this loan.");
    }
  }

  useEffect(() => {
    loadDocuments();
  }, [loanId]);

  function updateFile(event) {
    setForm({ ...form, file: event.target.files?.[0] || null });
  }

  async function handleUpload(event) {
    event.preventDefault();
    setError("");
    setMessage("");

    if (!form.file) {
      setError("Choose a file to upload.");
      return;
    }

    const payload = new FormData();
    payload.append("documentType", form.documentType);
    payload.append("file", form.file);
    setLoading(true);

    try {
      await api.post(`/api/loans/${loanId}/documents`, payload);
      setMessage("Document uploaded.");
      setForm({ ...form, file: null });
      event.target.reset();
      loadDocuments();
    } catch (err) {
      setError("Upload failed. Check file size and try again.");
    } finally {
      setLoading(false);
    }
  }

  async function downloadDocument(document) {
    const response = await api.get(`/api/loans/${loanId}/documents/${document.id}/download`, {
      responseType: "blob",
    });
    const url = URL.createObjectURL(response.data);
    const link = window.document.createElement("a");
    link.href = url;
    link.download = document.originalFileName;
    link.click();
    URL.revokeObjectURL(url);
  }

  return (
    <section className="page-stack narrow">
      <div className="section-header">
        <div>
          <span className="eyebrow">Supporting files</span>
          <h2>Loan documents</h2>
        </div>
        <Link className="ghost-link" to={isAdmin ? "/admin" : "/dashboard"}>
          {isAdmin ? "Back to admin" : "Back to dashboard"}
        </Link>
      </div>

      {loan && (
        <div className="surface loan-summary">
          <div>
            <span className="eyebrow">Amount</span>
            <strong>₹{Number(loan.amount).toLocaleString("en-IN")}</strong>
          </div>
          <div>
            <span className="eyebrow">Status</span>
            <span className={`status ${loan.status?.toLowerCase()}`}>{loan.status}</span>
          </div>
          <div>
            <span className="eyebrow">Risk</span>
            <strong>{loan.riskScore == null ? "Pending" : `${loan.riskScore} · ${loan.riskLevel}`}</strong>
          </div>
        </div>
      )}

      {loan && (
        <div className="surface kyc-grid">
          <div>
            <span className="eyebrow">Phone</span>
            <strong>{loan.phoneNumber || "Not provided"}</strong>
          </div>
          <div>
            <span className="eyebrow">PAN</span>
            <strong>{loan.panNumber || "Not provided"}</strong>
          </div>
          <div>
            <span className="eyebrow">Aadhaar</span>
            <strong>{loan.aadhaarLast4 ? `**** ${loan.aadhaarLast4}` : "Not provided"}</strong>
          </div>
          <div>
            <span className="eyebrow">Credit score</span>
            <strong>{loan.creditScore || "Not provided"}</strong>
          </div>
          <div className="wide">
            <span className="eyebrow">Address</span>
            <strong>{loan.address || "Not provided"}</strong>
          </div>
        </div>
      )}

      {loan && (
        <div className="surface ai-assessment">
          <div className="section-header compact">
            <div>
              <span className="eyebrow">AI assessment</span>
              <h2>Risk explanation</h2>
            </div>
          </div>
          <p>{loan.aiRecommendation || "AI recommendation is not available yet."}</p>
          <ul>
            {(loan.riskFactors || []).map((factor) => (
              <li key={factor}>{factor}</li>
            ))}
            {!loan.riskFactors?.length && <li>No detailed risk factors available for this application.</li>}
          </ul>
        </div>
      )}

      {isAdmin ? (
        <div className="surface muted">Review documents before making an approval decision.</div>
      ) : (
        <form className="form surface" onSubmit={handleUpload}>
          <label>
            Document type
            <select
              value={form.documentType}
              onChange={(event) => setForm({ ...form, documentType: event.target.value })}
            >
              <option value="IDENTITY_PROOF">Identity proof</option>
              <option value="ADDRESS_PROOF">Address proof</option>
              <option value="INCOME_PROOF">Income proof</option>
              <option value="BANK_STATEMENT">Bank statement</option>
              <option value="OTHER">Other</option>
            </select>
          </label>
          <label>
            File
            <input type="file" onChange={updateFile} required />
          </label>

          {message && <div className="success-box">{message}</div>}
          {error && <div className="error-box">{error}</div>}

          <button className="primary-button" type="submit" disabled={loading}>
            {loading ? "Uploading..." : "Upload document"}
          </button>
        </form>
      )}

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Type</th>
              <th>File</th>
              <th>Size</th>
              <th>Uploaded</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {documents.map((document) => (
              <tr key={document.id}>
                <td>{document.documentType}</td>
                <td>{document.originalFileName}</td>
                <td>{formatBytes(document.size)}</td>
                <td>{new Date(document.uploadedAt).toLocaleString()}</td>
                <td>
                  <button className="text-button" type="button" onClick={() => downloadDocument(document)}>
                    Download
                  </button>
                </td>
              </tr>
            ))}
            {!documents.length && (
              <tr>
                <td colSpan="5">No documents uploaded yet.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      <div className="surface">
        <div className="section-header compact">
          <div>
            <span className="eyebrow">Progress</span>
            <h2>Status history</h2>
          </div>
        </div>
        <div className="timeline">
          {(loan?.timeline || []).map((event, index) => (
            <div className="timeline-item" key={`${event.status}-${event.createdAt}-${index}`}>
              <span className={`timeline-dot status-${event.status?.toLowerCase()}`} />
              <div>
                <strong>{event.status}</strong>
                <p>{event.message}</p>
                <span className="muted">
                  {event.actorRole} · {event.createdAt ? new Date(event.createdAt).toLocaleString() : "Now"}
                </span>
              </div>
            </div>
          ))}
          {!loan?.timeline?.length && <div className="empty-state">No status history yet.</div>}
        </div>
      </div>
    </section>
  );
}

function formatBytes(bytes = 0) {
  if (!bytes) {
    return "0 B";
  }

  if (bytes < 1024) {
    return `${bytes} B`;
  }

  if (bytes < 1024 * 1024) {
    return `${Math.round(bytes / 1024)} KB`;
  }

  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}
