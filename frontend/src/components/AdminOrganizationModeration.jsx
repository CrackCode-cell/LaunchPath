import { useCallback, useEffect, useState } from "react";
import {
  getPendingOrganizations,
  approveOrganization,
  rejectOrganization,
} from "../api/organizationApi";
import "./AdminOrganizationModeration.css";

export default function AdminOrganizationModeration() {
  const [organizations, setOrganizations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [busyId, setBusyId] = useState(null);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  const refresh = useCallback(() => {
    setLoading(true);
    setError("");

    getPendingOrganizations()
      .then((data) => {
        setOrganizations(Array.isArray(data) ? data : []);
      })
      .catch((err) => {
        setError(
          err.response?.data?.message ||
          "Unable to load pending organizations."
        );
      })
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    let active = true;

    getPendingOrganizations()
      .then((data) => {
        if (active) {
          setOrganizations(Array.isArray(data) ? data : []);
        }
      })
      .catch((err) => {
        if (active) {
          setError(
            err.response?.data?.message ||
            "Unable to load pending organizations."
          );
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  async function moderate(id, action) {
    setBusyId(id);
    setError("");
    setNotice("");

    try {
      if (action === "approve") {
        await approveOrganization(id);
        setNotice("Organization approved successfully.");
      } else {
        await rejectOrganization(id);
        setNotice("Organization rejected.");
      }

      setOrganizations((current) =>
        current.filter((organization) => organization.id !== id)
      );
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "The moderation action could not be completed."
      );
    } finally {
      setBusyId(null);
    }
  }

  return (
    <section className="admin-org-moderation">
      <header className="admin-org-header">
        <div>
          <p className="admin-org-eyebrow">ADMINISTRATION</p>
          <h2>Organization verification</h2>
          <p>Review organizations before allowing them to publish opportunities.</p>
        </div>
        <button type="button" onClick={refresh} disabled={loading}>
          Refresh queue
        </button>
      </header>

      {error && <div className="admin-org-message error">{error}</div>}
      {notice && <div className="admin-org-message success">{notice}</div>}

      <div className="admin-org-count">
        <strong>{organizations.length}</strong>
        <span>Pending organizations</span>
      </div>

      {loading ? (
        <p className="admin-org-muted">Loading moderation queue...</p>
      ) : organizations.length === 0 ? (
        <div className="admin-org-empty">
          <h3>All caught up!</h3>
          <p>No organizations are currently waiting for review.</p>
        </div>
      ) : (
        <div className="admin-org-list">
          {organizations.map((organization) => (
            <article className="admin-org-card" key={organization.id}>
              <div className="admin-org-details">
                <div className="admin-org-card-heading">
                  <h3>{organization.name}</h3>
                  <span className="admin-org-pending">PENDING</span>
                </div>

                <p>{organization.description || "No description provided."}</p>

                {organization.website && (
                  <a
                    href={organization.website}
                    target="_blank"
                    rel="noreferrer"
                  >
                    Visit organization website
                  </a>
                )}

                <small>ID: {organization.id}</small>
              </div>

              <div className="admin-org-actions">
                <button
                  type="button"
                  className="approve"
                  disabled={busyId !== null}
                  onClick={() => moderate(organization.id, "approve")}
                >
                  {busyId === organization.id ? "Processing..." : "Approve"}
                </button>
                <button
                  type="button"
                  className="reject"
                  disabled={busyId !== null}
                  onClick={() => moderate(organization.id, "reject")}
                >
                  Reject
                </button>
              </div>
            </article>
          ))}
        </div>
      )}
    </section>
  );
}
