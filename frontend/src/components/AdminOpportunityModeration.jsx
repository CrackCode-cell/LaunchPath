import { useCallback, useEffect, useState } from "react";
import {
  getPendingOpportunities,
  approveOpportunity,
  rejectOpportunity,
} from "../api/adminModerationApi";
import "./AdminOpportunityModeration.css";

export default function AdminOpportunityModeration() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [busyId, setBusyId] = useState(null);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  const load = useCallback(async () => {
    setLoading(true);
    setError("");

    try {
      const result = await getPendingOpportunities();
      setItems(
        Array.isArray(result)
          ? result
          : Array.isArray(result?.content)
            ? result.content
            : Array.isArray(result?.items)
              ? result.items
              : []
      );
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Unable to load pending opportunities."
      );
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    let active = true;

    getPendingOpportunities()
      .then((result) => {
        if (!active) return;
        setItems(
          Array.isArray(result)
            ? result
            : Array.isArray(result?.content)
              ? result.content
              : Array.isArray(result?.items)
                ? result.items
                : []
        );
      })
      .catch((err) => {
        if (active) {
          setError(
            err.response?.data?.message ||
              "Unable to load pending opportunities."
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
        await approveOpportunity(id);
        setNotice("Opportunity approved successfully.");
      } else {
        await rejectOpportunity(id);
        setNotice("Opportunity rejected.");
      }

      setItems((current) => current.filter((item) => item.id !== id));
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Unable to complete the moderation action."
      );
    } finally {
      setBusyId(null);
    }
  }

  return (
    <section className="admin-opportunities">
      <header className="admin-opportunities-header">
        <div>
          <p className="admin-opportunities-eyebrow">CONTENT MODERATION</p>
          <h2>Opportunity review queue</h2>
          <p>Review submissions before they appear to students.</p>
        </div>
        <button type="button" onClick={load} disabled={loading}>
          Refresh
        </button>
      </header>

      {error && <div className="admin-opportunity-alert error">{error}</div>}
      {notice && <div className="admin-opportunity-alert success">{notice}</div>}

      <div className="admin-opportunity-count">
        <strong>{items.length}</strong>
        <span>Pending opportunities</span>
      </div>

      {loading ? (
        <p className="admin-opportunity-muted">Loading submissions...</p>
      ) : items.length === 0 ? (
        <div className="admin-opportunity-empty">
          <h3>Queue is clear</h3>
          <p>There are no opportunities awaiting review.</p>
        </div>
      ) : (
        <div className="admin-opportunity-list">
          {items.map((item) => (
            <article className="admin-opportunity-card" key={item.id}>
              <div className="admin-opportunity-details">
                <div className="admin-opportunity-title">
                  <h3>{item.title}</h3>
                  <span>PENDING</span>
                </div>

                <p>{item.description || "No description provided."}</p>

                <dl>
                  <div>
                    <dt>Organization</dt>
                    <dd>{item.organizationName || "Not specified"}</dd>
                  </div>
                  <div>
                    <dt>Type</dt>
                    <dd>{item.opportunityType || "Not specified"}</dd>
                  </div>
                  <div>
                    <dt>Work mode</dt>
                    <dd>{item.workMode || "Not specified"}</dd>
                  </div>
                  <div>
                    <dt>Field</dt>
                    <dd>{item.field || "Not specified"}</dd>
                  </div>
                </dl>

                {item.applicationUrl && (
                  <a href={item.applicationUrl} target="_blank" rel="noreferrer">
                    Review application link
                  </a>
                )}
              </div>

              <div className="admin-opportunity-actions">
                <button
                  type="button"
                  className="approve"
                  disabled={busyId !== null}
                  onClick={() => moderate(item.id, "approve")}
                >
                  {busyId === item.id ? "Processing..." : "Approve"}
                </button>
                <button
                  type="button"
                  className="reject"
                  disabled={busyId !== null}
                  onClick={() => moderate(item.id, "reject")}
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
