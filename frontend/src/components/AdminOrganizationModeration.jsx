import { useCallback, useEffect, useState } from 'react'
import {
  approveOrganization,
  fetchPendingOrganizations,
  rejectOrganization,
} from '../api/adminApi'
import './AdminOrganizationModeration.css'

export default function AdminOrganizationModeration({ credentials }) {
  const [organizations, setOrganizations] = useState([])
  const [loading, setLoading] = useState(true)
  const [busyId, setBusyId] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [refreshKey, setRefreshKey] = useState(0)

  useEffect(() => {
    let active = true

    async function loadOrganizations() {
      try {
        const data = await fetchPendingOrganizations(
          credentials.username,
          credentials.password,
        )

        if (active) {
          setOrganizations(Array.isArray(data) ? data : [])
          setError('')
        }
      } catch (err) {
        if (active) {
          setError(err.message || 'Unable to load pending organizations.')
        }
      } finally {
        if (active) setLoading(false)
      }
    }

    loadOrganizations()

    return () => {
      active = false
    }
  }, [credentials, refreshKey])

  const refresh = useCallback(() => {
    setLoading(true)
    setRefreshKey((current) => current + 1)
  }, [])

  async function moderate(organization, action) {
    if (!credentials || busyId !== null) return

    const actionLabel = action === 'approve' ? 'approve' : 'reject'
    const confirmed = window.confirm(
      `Are you sure you want to ${actionLabel} "${organization.name}"?`,
    )

    if (!confirmed) return

    setBusyId(organization.id)
    setError('')
    setNotice('')

    try {
      if (action === 'approve') {
        await approveOrganization(
          organization.id,
          credentials.username,
          credentials.password,
        )
      } else {
        await rejectOrganization(
          organization.id,
          credentials.username,
          credentials.password,
        )
      }

      setOrganizations((current) =>
        current.filter((item) => item.id !== organization.id),
      )
      setNotice(
        `"${organization.name}" was ${
          action === 'approve' ? 'approved' : 'rejected'
        }.`,
      )
    } catch (err) {
      setError(err.message || 'The moderation action could not be completed.')
    } finally {
      setBusyId(null)
    }
  }

  return (
    <section className="admin-org-moderation">
      <header className="admin-org-header">
        <div>
          <p className="admin-org-eyebrow">ADMINISTRATION</p>
          <h2>Organization verification</h2>
          <p>
            Review organizations before allowing them to publish opportunities.
          </p>
        </div>
        <button type="button" onClick={refresh} disabled={loading}>
          {loading ? 'Loading...' : 'Refresh queue'}
        </button>
      </header>

      {error && (
        <div className="admin-org-message error" role="alert">
          {error}
        </div>
      )}
      {notice && (
        <div className="admin-org-message success" role="status">
          {notice}
        </div>
      )}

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

                <p>{organization.description || 'No description provided.'}</p>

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
                  onClick={() => moderate(organization, 'approve')}
                >
                  {busyId === organization.id ? 'Processing...' : 'Approve'}
                </button>
                <button
                  type="button"
                  className="reject"
                  disabled={busyId !== null}
                  onClick={() => moderate(organization, 'reject')}
                >
                  {busyId === organization.id ? 'Processing...' : 'Reject'}
                </button>
              </div>
            </article>
          ))}
        </div>
      )}
    </section>
  )
}
