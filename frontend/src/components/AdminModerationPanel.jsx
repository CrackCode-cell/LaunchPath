import { useEffect, useState } from "react"
import {
  fetchAdminSummary,
  fetchModerationHistory,
} from "../api/adminApi"

function escapeCsv(value) {
  const text = String(value ?? "")
  return `"${text.replaceAll('"', '""')}"`
}

function exportModerationHistory(history) {
  if (!history.length) return

  const headers = [
    "Opportunity ID",
    "Opportunity Title",
    "Previous Status",
    "New Status",
    "Reviewed By",
    "Reviewed At",
  ]

  const rows = history.map((item) => [
    item.opportunityId,
    item.opportunityTitle,
    item.previousStatus,
    item.newStatus,
    item.reviewedBy,
    item.reviewedAt,
  ])

  const csv = [
    headers.map(escapeCsv).join(","),
    ...rows.map((row) => row.map(escapeCsv).join(",")),
  ].join("\r\n")

  const blob = new Blob(
    ["\uFEFF", csv],
    { type: "text/csv;charset=utf-8;" },
  )

  const url = URL.createObjectURL(blob)
  const link = document.createElement("a")

  link.href = url
  link.download = `launchpath-moderation-history-${new Date()
    .toISOString()
    .slice(0, 10)}.csv`

  document.body.appendChild(link)
  link.click()
  link.remove()

  URL.revokeObjectURL(url)
}

function AdminModerationPanel({ credentials, refreshKey }) {
  const [summary, setSummary] = useState(null)
  const [history, setHistory] = useState([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState("")

  const [reviewerInput, setReviewerInput] = useState("")
  const [decisionInput, setDecisionInput] = useState("")
  const [reviewer, setReviewer] = useState("")
  const [decision, setDecision] = useState("")

  useEffect(() => {
    if (!credentials) return undefined

    let ignore = false

    async function loadOverview() {
      setLoading(true)
      setError("")

      try {
        const [summaryData, historyData] = await Promise.all([
          fetchAdminSummary(
            credentials.username,
            credentials.password,
          ),
          fetchModerationHistory(
            credentials.username,
            credentials.password,
            page,
            10,
            reviewer,
            decision,
          ),
        ])

        if (!ignore) {
          setSummary(summaryData)
          setHistory(historyData.content)
          setTotalPages(historyData.totalPages)
          setTotalElements(historyData.totalElements)
        }
      } catch (err) {
        if (!ignore) setError(err.message)
      } finally {
        if (!ignore) setLoading(false)
      }
    }

    loadOverview()

    return () => {
      ignore = true
    }
  }, [credentials, refreshKey, page, reviewer, decision])

  function applyFilters() {
    setPage(0)
    setReviewer(reviewerInput.trim())
    setDecision(decisionInput)
  }

  function clearFilters() {
    setReviewerInput("")
    setDecisionInput("")
    setReviewer("")
    setDecision("")
    setPage(0)
  }

  return (
    <section className="admin-overview">
      <div className="admin-stats-grid">
        <article className="admin-stat-card">
          <span>Pending</span>
          <strong>{summary?.pending ?? "—"}</strong>
        </article>

        <article className="admin-stat-card">
          <span>Approved</span>
          <strong>{summary?.approved ?? "—"}</strong>
        </article>

        <article className="admin-stat-card">
          <span>Rejected</span>
          <strong>{summary?.rejected ?? "—"}</strong>
        </article>
      </div>

      <section className="admin-history-section">
        <div className="admin-history-heading">
          <div>
            <h2>Moderation history</h2>
            <p>
              Review administrative decisions across LaunchPath opportunities.
            </p>
          </div>

          <span>{loading ? "Updating..." : "Newest first"}</span>
        </div>

        <div className="admin-history-filters">
          <label>
            Reviewer
            <input
              value={reviewerInput}
              onChange={(event) => setReviewerInput(event.target.value)}
              placeholder="Filter by username"
            />
          </label>

          <label>
            Decision
            <select
              value={decisionInput}
              onChange={(event) => setDecisionInput(event.target.value)}
            >
              <option value="">All decisions</option>
              <option value="APPROVED">Approved</option>
              <option value="REJECTED">Rejected</option>
            </select>
          </label>

          <button
            type="button"
            onClick={applyFilters}
            disabled={loading}
          >
            Apply filters
          </button>

          <button
            type="button"
            className="admin-clear-filters"
            onClick={clearFilters}
            disabled={loading}
          >
            Clear filters
          </button>
        </div>

        <div className="admin-export-toolbar">
          <span>
            {totalElements} matching moderation record(s)
          </span>

          <button
            type="button"
            onClick={() => exportModerationHistory(history)}
            disabled={loading || history.length === 0}
          >
            Export current page CSV
          </button>
        </div>

        {error && (
          <p className="admin-message admin-error" role="alert">
            {error}
          </p>
        )}

        {loading ? (
          <p className="admin-history-empty">
            Loading moderation history...
          </p>
        ) : history.length > 0 ? (
          <div className="admin-history-table-wrap">
            <table className="admin-history-table">
              <thead>
                <tr>
                  <th>Opportunity</th>
                  <th>Decision</th>
                  <th>Previous status</th>
                  <th>Reviewer</th>
                  <th>Reviewed</th>
                </tr>
              </thead>

              <tbody>
                {history.map((item) => (
                  <tr key={item.id}>
                    <td>
                      {item.opportunityTitle || "Untitled opportunity"}
                    </td>

                    <td>
                      <span
                        className={`admin-decision admin-decision-${item.newStatus?.toLowerCase()}`}
                      >
                        {item.newStatus || "Unknown"}
                      </span>
                    </td>

                    <td>{item.previousStatus || "Unknown"}</td>

                    <td>{item.reviewedBy || "System"}</td>

                    <td>
                      {item.reviewedAt
                        ? new Date(item.reviewedAt).toLocaleString()
                        : "Not available"}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <p className="admin-history-empty">
            No moderation history matches these filters.
          </p>
        )}

        {!loading && totalPages > 1 && (
          <div className="admin-pagination">
            <button
              type="button"
              onClick={() => setPage((current) => Math.max(0, current - 1))}
              disabled={page === 0}
            >
              Previous
            </button>

            <span>
              History page {page + 1} of {totalPages}
            </span>

            <button
              type="button"
              onClick={() =>
                setPage((current) => Math.min(totalPages - 1, current + 1))
              }
              disabled={page >= totalPages - 1}
            >
              Next
            </button>
          </div>
        )}
      </section>
    </section>
  )
}

export default AdminModerationPanel
