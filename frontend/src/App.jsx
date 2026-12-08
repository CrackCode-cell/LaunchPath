import { useEffect, useState } from 'react'
import './App.css'
import {
  fetchOpportunities,
  fetchOpportunityById,
} from './api/opportunityApi'

const opportunityTypes = [
  'ALL',
  'INTERNSHIP',
  'RESEARCH',
  'FELLOWSHIP',
  'PROGRAM',
  'OTHER',
]

const workModes = ['ALL', 'REMOTE', 'HYBRID', 'ON_SITE', 'UNKNOWN']

const availabilityStatuses = [
  'ALL',
  'OPEN',
  'CLOSED',
  'EXPIRED',
  'UNKNOWN',
]

const PAGE_SIZE = 9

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

function App() {
  const [search, setSearch] = useState('')
  const [submittedSearch, setSubmittedSearch] = useState('')
  const [selectedType, setSelectedType] = useState('ALL')
  const [selectedWorkMode, setSelectedWorkMode] = useState('ALL')
  const [selectedAvailability, setSelectedAvailability] = useState('ALL')
  const [sortBy, setSortBy] = useState('title')
  const [direction, setDirection] = useState('asc')
  const [currentPage, setCurrentPage] = useState(0)

  const [opportunities, setOpportunities] = useState([])
  const [totalElements, setTotalElements] = useState(0)
  const [totalPages, setTotalPages] = useState(0)

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const [selectedOpportunity, setSelectedOpportunity] = useState(null)
  const [detailLoading, setDetailLoading] = useState(false)
  const [detailError, setDetailError] = useState('')

  useEffect(() => {
    let ignore = false

    async function loadOpportunities() {
      setLoading(true)
      setError('')

      try {
        const data = await fetchOpportunities({
          page: currentPage,
          size: PAGE_SIZE,
          opportunityType:
            selectedType === 'ALL' ? undefined : selectedType,
          workMode:
            selectedWorkMode === 'ALL' ? undefined : selectedWorkMode,
          availabilityStatus:
            selectedAvailability === 'ALL'
              ? undefined
              : selectedAvailability,
          search: submittedSearch,
          sortBy,
          direction,
        })

        if (!ignore) {
          setOpportunities(data.content)
          setTotalElements(data.totalElements)
          setTotalPages(data.totalPages)
        }
      } catch (err) {
        if (!ignore) {
          setError(err.message)
        }
      } finally {
        if (!ignore) {
          setLoading(false)
        }
      }
    }

    loadOpportunities()

    return () => {
      ignore = true
    }
  }, [
    selectedType,
    selectedWorkMode,
    selectedAvailability,
    submittedSearch,
    sortBy,
    direction,
    currentPage,
  ])

  function handleClearSearch() {
    setSearch('')
    setSubmittedSearch('')
    setCurrentPage(0)
  }

  function handleSearch(event) {
    event.preventDefault()
    setCurrentPage(0)
    setSubmittedSearch(search.trim())
  }

  function handleTypeChange(type) {
    setSelectedType(type)
    setCurrentPage(0)
  }

  function handleWorkModeChange(workMode) {
    setSelectedWorkMode(workMode)
    setCurrentPage(0)
  }

  function handleAvailabilityChange(availability) {
    setSelectedAvailability(availability)
    setCurrentPage(0)
  }

  function handleSortChange(value) {
    setSortBy(value)
    setCurrentPage(0)
  }

  function handleDirectionChange(value) {
    setDirection(value)
    setCurrentPage(0)
  }

  async function handleViewDetails(opportunityId) {
    setSelectedOpportunity(null)
    setDetailError('')
    setDetailLoading(true)

    try {
      const data = await fetchOpportunityById(opportunityId)
      setSelectedOpportunity(data)
    } catch (err) {
      setDetailError(err.message)
    } finally {
      setDetailLoading(false)
    }
  }

  function closeDetails() {
    setSelectedOpportunity(null)
    setDetailError('')
  }

  function goToPreviousPage() {
    setCurrentPage((page) => Math.max(0, page - 1))
  }

  function goToNextPage() {
    setCurrentPage((page) => Math.min(totalPages - 1, page + 1))
  }

  return (
    <div className="app">
      <nav className="navbar">
        <a className="logo" href="/">
          LaunchPath<span>.</span>
        </a>

        <div className="nav-links">
          <a href="#opportunities">Explore</a>
          <a href="#about">About</a>
          <button className="sign-in-button">Sign in</button>
        </div>
      </nav>

      <main>
        <section className="hero">
          <span className="eyebrow">
            OPPORTUNITIES BUILT FOR STUDENTS
          </span>

          <h1>
            Your next opportunity
            <br />
            starts <span>here.</span>
          </h1>

          <p className="hero-description">
            Discover internships, research positions, and programs
            designed to help you take the next step in your career.
          </p>

          <form className="search-container" onSubmit={handleSearch}>
            <input
              type="text"
              aria-label="Search opportunities and organizations" placeholder="Search opportunities or organizations..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
            />
            <button type="submit">Search</button>
            {search && (
              <button
                type="button"
                className="clear-search-button"
                onClick={handleClearSearch}
              >
                Clear
              </button>
            )}
          </form>
        </section>

        <section className="opportunities-section" id="opportunities">
          <div className="section-heading">
            <div>
              <span className="eyebrow">EXPLORE YOUR OPTIONS</span>
              <h2>Featured opportunities</h2>
            </div>

            <span className="results-count" aria-live="polite">
              {loading
                ? 'Loading...'
                : `${opportunities.length} shown`}
            </span>
          </div>

          <div className="filters">
            {opportunityTypes.map((type) => (
              <button
                key={type}
                className={
                  selectedType === type ? 'filter active' : 'filter'
                }
                onClick={() => handleTypeChange(type)}
              >
                {formatLabel(type)}
              </button>
            ))}
          </div>

          <div className="advanced-filters">
            <label className="filter-select">
              <span>Work Mode</span>
              <select
                value={selectedWorkMode}
                onChange={(event) =>
                  handleWorkModeChange(event.target.value)
                }
              >
                {workModes.map((mode) => (
                  <option key={mode} value={mode}>
                    {formatLabel(mode)}
                  </option>
                ))}
              </select>
            </label>

            <label className="filter-select">
              <span>Availability</span>
              <select
                value={selectedAvailability}
                onChange={(event) =>
                  handleAvailabilityChange(event.target.value)
                }
              >
                {availabilityStatuses.map((status) => (
                  <option key={status} value={status}>
                    {formatLabel(status)}
                  </option>
                ))}
              </select>
            </label>

            <label className="filter-select">
              <span>Sort By</span>
              <select
                value={sortBy}
                onChange={(event) => handleSortChange(event.target.value)}
              >
                <option value="title">Title</option>
                <option value="deadline">Deadline</option>
              </select>
            </label>

            <label className="filter-select">
              <span>Order</span>
              <select
                value={direction}
                onChange={(event) =>
                  handleDirectionChange(event.target.value)
                }
              >
                <option value="asc">Ascending</option>
                <option value="desc">Descending</option>
              </select>
            </label>
          </div>

          <div className="opportunity-grid">
            {loading ? (
              <p className="empty-state">Loading opportunities...</p>
            ) : error ? (
              <p className="empty-state">
                Unable to load opportunities: {error}
              </p>
            ) : opportunities.length > 0 ? (
              opportunities.map((opportunity) => (
                <article
                  className="opportunity-card"
                  key={opportunity.id}
                >
                  <div className="card-top">
                    <span className="type-label">
                      {formatLabel(opportunity.opportunityType)}
                    </span>

                    <span className="work-mode">
                      {formatLabel(opportunity.workMode)}
                    </span>
                  </div>

                  <h3>{opportunity.title}</h3>

                  <p className="organization">
                    {opportunity.organizationName || 'Organization not listed'}
                  </p>

                  <p className="description">
                    {opportunity.description || 'No description provided.'}
                  </p>

                  <div className="card-footer">
                    <span>
                      Deadline: {formatDate(opportunity.deadline)}
                    </span>

                    <button
                      className="view-details-button"
                      onClick={() => handleViewDetails(opportunity.id)}
                    >
                      View Details
                    </button>

                    {opportunity.applicationUrl && (
                      <a
                        className="details-button"
                        href={opportunity.applicationUrl}
                        target="_blank"
                        rel="noreferrer"
                      >
                        Apply →
                      </a>
                    )}
                  </div>
                </article>
              ))
            ) : (
              <p className="empty-state">
                No opportunities match your search and filters. Try a different keyword or clear your search.
              </p>
            )}
          </div>

          {!loading && !error && totalPages > 1 && (
            <div className="pagination">
              <button
                className="pagination-button"
                onClick={goToPreviousPage}
                disabled={currentPage === 0}
              >
                ← Previous
              </button>

              <span className="page-indicator">
                Page {currentPage + 1} of {totalPages}
              </span>

              <button
                className="pagination-button"
                onClick={goToNextPage}
                disabled={currentPage >= totalPages - 1}
              >
                Next →
              </button>
            </div>
          )}

          {!loading && !error && (
            <p className="results-count">
              {totalElements} approved opportunities available in total.
            </p>
          )}
        </section>
      </main>

      <footer id="about">
        <a className="logo" href="/">
          LaunchPath<span>.</span>
        </a>
        <p>Helping students discover their next opportunity.</p>
      </footer>

      {(detailLoading || detailError || selectedOpportunity) && (
        <div className="modal-overlay">
          <section
            className="opportunity-modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="modal-title"
          >
            <button
              className="modal-close"
              onClick={closeDetails}
              aria-label="Close details"
            >
              ×
            </button>

            {detailLoading ? (
              <p className="empty-state">Loading opportunity details...</p>
            ) : detailError ? (
              <p className="empty-state">
                Unable to load details: {detailError}
              </p>
            ) : selectedOpportunity ? (
              <>
                <span className="eyebrow">OPPORTUNITY DETAILS</span>

                <h2 id="modal-title">{selectedOpportunity.title}</h2>

                <p className="organization">
                  {selectedOpportunity.organizationName ||
                    'Organization not listed'}
                </p>

                <div className="modal-metadata">
                  <span>
                    Type: {formatLabel(selectedOpportunity.opportunityType)}
                  </span>
                  <span>
                    Work Mode: {formatLabel(selectedOpportunity.workMode)}
                  </span>
                  <span>
                    Availability:{' '}
                    {formatLabel(selectedOpportunity.availabilityStatus)}
                  </span>
                  <span>
                    Deadline: {formatDate(selectedOpportunity.deadline)}
                  </span>
                </div>

                <h3>About this opportunity</h3>

                <p className="modal-description">
                  {selectedOpportunity.description ||
                    'No description provided.'}
                </p>

                {selectedOpportunity.applicationUrl && (
                  <a
                    className="details-button modal-apply-button"
                    href={selectedOpportunity.applicationUrl}
                    target="_blank"
                    rel="noreferrer"
                  >
                    Visit Application Page →
                  </a>
                )}
              </>
            ) : null}
          </section>
        </div>
      )}
    </div>
  )
}

export default App
