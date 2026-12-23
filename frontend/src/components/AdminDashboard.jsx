import { useEffect, useState } from 'react'
import {
  approveOpportunity,
  fetchPendingOpportunities,
  rejectOpportunity,
} from '../api/adminApi'
import AdminModerationPanel from './AdminModerationPanel'
import AdminOrganizationModeration from './AdminOrganizationModeration'
import './AdminDashboard.css'

function formatLabel(value) {
  if (!value) return 'Not specified'

  return value
    .toLowerCase()
    .replaceAll('_', ' ')
    .replace(/\b\w/g, (letter) => letter.toUpperCase())
}

function formatDate(value) {
  if (!value) return 'Not specified'

  const [year, month, day] = value.split('-')

  return new Date(
    Number(year),
    Number(month) - 1,
    Number(day),
  ).toLocaleDateString('en-US', {
    month: 'long',
    day: 'numeric',
    year: 'numeric',
  })
}

function AdminDashboard({ onBack }) {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [credentials, setCredentials] = useState(null)

  const [opportunities, setOpportunities] = useState([])
  const [page, setPage] = useState(0)
  const [refreshKey, setRefreshKey] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)

  const [loading, setLoading] = useState(false)
  const [actionLoadingId, setActionLoadingId] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    if (!credentials) return undefined

    let ignore = false

    async function loadPendingOpportunities() {
      setLoading(true)
      setError('')
      setSuccess('')

      try {
        const data = await fetchPendingOpportunities(
          credentials.username,
          credentials.password,
          page,
        )

        if (!ignore) {
          setOpportunities(data.content)
          setTotalPages(data.totalPages)
          setTotalElements(data.totalElements)
        }
      } catch (err) {
        if (!ignore) {
          setError(err.message)

          if (err.message.includes('Invalid admin username or password.')) {
            setCredentials(null)
            setOpportunities([])
          }
        }
      } finally {
        if (!ignore) setLoading(false)
      }
    }

    loadPendingOpportunities()

    return () => {
      ignore = true
    }
  }, [credentials, page, refreshKey])

  function handleLogin(event) {
    event.preventDefault()

    if (!username.trim() || !password) {
      setError('Enter both your admin username and password.')
      return
    }

    setError('')
    setSuccess('')
    setPage(0)

    setCredentials({
      username: username.trim(),
      password,
    })
  }

  function handleLogout() {
    setCredentials(null)
    setUsername('')
    setPassword('')
    setOpportunities([])
    setError('')
    setSuccess('')
    setPage(0)
  }

  async function handleModeration(id, action) {
    const opportunity = opportunities.find((item) => item.id === id)
    if (!opportunity || !credentials) return

    const actionLabel = action === 'approve' ? 'approve' : 'reject'

    const confirmed = window.confirm(
      `Are you sure you want to ${actionLabel} "${opportunity.title}"?`,
    )

    if (!confirmed) return

    setActionLoadingId(id)
    setError('')
    setSuccess('')

    try {
      if (action === 'approve') {
        await approveOpportunity(id, credentials.username, credentials.password)
      } else {
        await rejectOpportunity(id, credentials.username, credentials.password)
      }

      const actionLabel = action === 'approve' ? 'approved' : 'rejected'
      setSuccess(`"${opportunity.title}" was ${actionLabel}.`)
      setTotalElements((count) => Math.max(0, count - 1))

      if (opportunities.length === 1 && page > 0) {
        setPage((currentPage) => currentPage - 1)
      } else {
        const data = await fetchPendingOpportunities(
          credentials.username,
          credentials.password,
          page,
        )

        setOpportunities(data.content)
        setTotalPages(data.totalPages)
        setTotalElements(data.totalElements)
      }
    } catch (err) {
      setError(err.message)
    } finally {
      setActionLoadingId(null)
    }
  }

  return (
    <div className="admin-page">
      <header className="admin-navbar">
        <a className="admin-logo" href="/" onClick={(event) => {
          event.preventDefault()
          onBack()
        }}>
          LaunchPath<span>.</span>
        </a>

        <div className="admin-nav-actions">
          <button className="admin-back-button" onClick={onBack}>
            Back to Explorer
          </button>

          {credentials && (
            <button className="admin-logout-button" onClick={handleLogout}>
              Log out
            </button>
          )}
        </div>
      </header>

      <main className="admin-main">
        <section className="admin-heading">
          <span className="admin-eyebrow">LAUNCHPATH ADMINISTRATION</span>
          <h1>Opportunity <span>Review</span></h1>
          <p>
            Review submitted opportunities before they become visible
            in the public explorer.
          </p>
        </section>

        {!credentials ? (
          <section className="admin-login-card">
            <h2>Admin sign in</h2>
            <p>Use your configured LaunchPath administrator credentials.</p>

            <form onSubmit={handleLogin}>
              <label htmlFor="admin-username">Username</label>
              <input
                id="admin-username"
                value={username}
                onChange={(event) => setUsername(event.target.value)}
                autoComplete="username"
                required
              />

              <label htmlFor="admin-password">Password</label>
              <input
                id="admin-password"
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                autoComplete="current-password"
                required
              />

              <button type="submit" disabled={loading}>
                {loading ? 'Signing in...' : 'Sign in'}
              </button>
            </form>
          </section>
        ) : (
          <>
            <AdminOrganizationModeration credentials={credentials} />

            <AdminModerationPanel
              credentials={credentials}
              refreshKey={refreshKey}
            />

            <section className="admin-review-section">
            <div className="admin-summary">
              <div>
                <h2>Pending submissions</h2>
                <p>Review each listing before approving or rejecting it.</p>
              </div>

              <div className="admin-count">
                <strong>{totalElements}</strong>
                <span>Awaiting review</span>
              </div>
            </div>

            <div className="admin-toolbar">
              <span>Page {page + 1} of {Math.max(totalPages, 1)}</span>

              <button
                type="button"
                onClick={() => setRefreshKey((current) => current + 1)}
                disabled={loading}
              >
                Refresh
              </button>
            </div>

            {loading ? (
              <p className="admin-empty-state">Loading pending submissions...</p>
            ) : opportunities.length > 0 ? (
              <div className="admin-opportunity-list">
                {opportunities.map((opportunity) => (
                  <article className="admin-opportunity-card" key={opportunity.id}>
                    <div className="admin-card-heading">
                      <div>
                        <span className="admin-pending-label">Pending review</span>
                        <h3>{opportunity.title}</h3>
                        <p className="admin-organization">
                          {opportunity.organizationName || 'Organization not listed'}
                        </p>
                      </div>

                      <span className="admin-type-label">
                        {formatLabel(opportunity.opportunityType)}
                      </span>
                    </div>

                    <p className="admin-description">
                      {opportunity.description || 'No description provided.'}
                    </p>

                    <div className="admin-metadata">
                      <span>
                        <strong>Work mode</strong>
                        {formatLabel(opportunity.workMode)}
                      </span>
                      <span>
                        <strong>Deadline</strong>
                        {formatDate(opportunity.deadline)}
                      </span>
                      <span>
                        <strong>Class years</strong>
                        {opportunity.eligibleClassYears?.length
                          ? opportunity.eligibleClassYears.map(formatLabel).join(', ')
                          : 'Not specified'}
                      </span>
                      <span>
                        <strong>Eligibility</strong>
                        {formatLabel(opportunity.eligibilityStatus)}
                      </span>
                    </div>

                    <div className="admin-links">
                      {opportunity.sourceUrl && (
                        <a href={opportunity.sourceUrl} target="_blank" rel="noreferrer">
                          Official source ↗
                        </a>
                      )}

                      {opportunity.applicationUrl && (
                        <a href={opportunity.applicationUrl} target="_blank" rel="noreferrer">
                          Application page ↗
                        </a>
                      )}
                    </div>

                    <div className="admin-review-actions">
                      <button
                        className="admin-reject-button"
                        onClick={() => handleModeration(opportunity.id, 'reject')}
                        disabled={actionLoadingId !== null}
                      >
                        {actionLoadingId === opportunity.id ? 'Processing...' : 'Reject'}
                      </button>

                      <button
                        className="admin-approve-button"
                        onClick={() => handleModeration(opportunity.id, 'approve')}
                        disabled={actionLoadingId !== null}
                      >
                        {actionLoadingId === opportunity.id ? 'Processing...' : 'Approve'}
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            ) : (
              <div className="admin-empty-state">
                <h3>No pending submissions</h3>
                <p>There are currently no opportunities waiting for review.</p>
              </div>
            )}

            {!loading && totalPages > 1 && (
              <div className="admin-pagination">
                <button
                  onClick={() => setPage((current) => Math.max(0, current - 1))}
                  disabled={page === 0}
                >
                  Previous
                </button>

                <span>Page {page + 1} of {totalPages}</span>

                <button
                  onClick={() => setPage((current) => Math.min(totalPages - 1, current + 1))}
                  disabled={page >= totalPages - 1}
                >
                  Next
                </button>
              </div>
            )}
          </section>
          </>
        )}

        {error && <p className="admin-message admin-error" role="alert">{error}</p>}
        {success && <p className="admin-message admin-success" role="status">{success}</p>}
      </main>
    </div>
  )
}

export default AdminDashboard
