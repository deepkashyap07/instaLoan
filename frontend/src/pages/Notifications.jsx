import { useEffect, useState } from "react";
import { Link } from "react-router-dom";

import api from "../services/api.js";

export default function Notifications() {
  const [notifications, setNotifications] = useState([]);
  const [error, setError] = useState("");

  async function loadNotifications() {
    try {
      const response = await api.get("/api/notifications");
      setNotifications(response.data);
    } catch (err) {
      setError("Could not load notifications.");
    }
  }

  useEffect(() => {
    loadNotifications();
  }, []);

  async function markRead(id) {
    await api.patch(`/api/notifications/${id}/read`);
    loadNotifications();
  }

  async function markAllRead() {
    await api.patch("/api/notifications/read-all");
    loadNotifications();
  }

  return (
    <section className="page-stack">
      <div className="section-header">
        <div>
          <span className="eyebrow">Updates</span>
          <h2>Notifications</h2>
        </div>
        <button className="ghost-link" type="button" onClick={markAllRead}>
          Mark all read
        </button>
      </div>

      {error && <div className="error-box">{error}</div>}

      <div className="notification-list">
        {notifications.map((notification) => (
          <article className={`notification-item ${notification.read ? "read" : "unread"}`} key={notification.id}>
            <div>
              <strong>{notification.title}</strong>
              <p>{notification.message}</p>
              <span className="muted">{new Date(notification.createdAt).toLocaleString()}</span>
            </div>
            <div className="notification-actions">
              {notification.loanApplicationId && (
                <Link className="text-link" to={`/loans/${notification.loanApplicationId}/documents`}>
                  Open loan
                </Link>
              )}
              {!notification.read && (
                <button className="text-button" type="button" onClick={() => markRead(notification.id)}>
                  Mark read
                </button>
              )}
            </div>
          </article>
        ))}
        {!notifications.length && <div className="empty-state">No notifications yet.</div>}
      </div>
    </section>
  );
}
