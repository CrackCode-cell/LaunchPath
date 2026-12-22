import { useCallback, useEffect, useState } from 'react'
import './App.css'
import AdminDashboard from './components/AdminDashboard'
import AuthControls from './components/AuthControls'
import StudentIdentity from './components/StudentIdentity'
import StudentProfilePanel from './components/StudentProfilePanel'
import StudentDashboard from './components/StudentDashboard'
import SaveOpportunityButton from './components/SaveOpportunityButton'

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

const classYears = [
  'ALL',
  'FRESHMAN',
  'SOPHOMORE',
  'JUNIOR',
  'SENIOR',
]

const PAGE_SIZE = 9
const clerkEnabled = Boolean(import.meta.env.VITE_CLERK_PUBLISHABLE_KEY)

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

function isPastDeadline(deadline) {
  if (!deadline) return false

  const today = new Date()
  today.setHours(0, 0, 0, 0)

  const parsedDeadline = new Date(`${deadline}T00:00:00`)
  return parsedDeadline < today
}

function EligibilityStatus({ status }) {
  const label = formatLabel(status || 'UNKNOWN')

  return (
    <span className={`eligibility-status ${(status || 'UNKNOWN').toLowerCase()}`}>
      {label}
    </span>
  )
}

function App() {
  const [showAdmin, setShowAdmin] = useState(false)
  const [search, setSearch] = useState('')
  const [submittedSearch, setSubmittedSearch] = useState('')

  const [selectedType, setSelectedType] = useState('ALL')
  const [selectedWorkMode, setSelectedWorkMode] = useState('ALL')
  const [selectedAvailability, setSelectedAvailability] = useState('ALL')
  const [selectedClassYear, setSelectedClassYear] = useState('ALL')
  const [major, setMajor] = useState('')
  const [submittedMajor, setSubmittedMajor] = useState('')

  const [sortBy, setSortBy] = useState('title')
  const [direction, setDirection] = useState('asc')
  const [currentPage, setCurrentPage] = useState(0)

  const [opportunities, setOpportunities] = useState([])
  const [totalElements, setTotalElements] = useState(0)
  const [totalPages, setTotalPages] = useState(0)

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const [selectedOpportunity, setSelectedOpportunity] = useState(null)
  const [savedOpportunities, setSavedOpportunities] = useState([])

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
          opportunityType: selectedType === 'ALL' ? undefined : selectedType,
          workMode: selectedWorkMode === 'ALL' ? undefined : selectedWorkMode,
          availabilityStatus:
            selectedAvailability === 'ALL'
              ? undefined
              : selectedAvailability,
          classYear:
            selectedClassYear === 'ALL' ? undefined : selectedClassYear,
          major: submittedMajor,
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
        if (!ignore) setError(err.message)
      } finally {
        if (!ignore) setLoading(false)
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
    selectedClassYear,
    submittedMajor,
    submittedSearch,
    sortBy,
    direction,
    currentPage,
  ])

  function resetPage() {
    setCurrentPage(0)
  }

  function handleSearch(event) {
    event.preventDefault()
    resetPage()
    setSubmittedSearch(search.trim())
  }

  function handleClearSearch() {
    setSearch('')
    setSubmittedSearch('')
    resetPage()
  }

  function handleMajorSearch(event) {
    event.preventDefault()
    resetPage()
    setSubmittedMajor(major.trim())
  }

  function handleClearFilters() {
    setSearch('')
    setSubmittedSearch('')
    setSelectedType('ALL')
    setSelectedWorkMode('ALL')
    setSelectedAvailability('ALL')
    setSelectedClassYear('ALL')
    setMajor('')
    setSubmittedMajor('')
    setSortBy('title')
    setDirection('asc')
    resetPage()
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

  const handleSavedOpportunitiesChange = useCallback((updatedList) => {
    setSavedOpportunities(updatedList)
  }, [])

  const handleSavedOpportunityChange = useCallback((opportunity, isSaved) => {
    setSavedOpportunities((current) => {
      if (isSaved) {
        if (current.some((item) => item.id === opportunity.id)) {
          return current
        }
        return [opportunity, ...current]
      }

      return current.filter((item) => item.id !== opportunity.id)
    })
  }, [])

  function handleDashboardExplore(type) {
    setSelectedType(type)
    setCurrentPage(0)

    document.getElementById('opportunities')?.scrollIntoView({
      behavior: 'smooth',
      block: 'start',
    })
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

  if (showAdmin) {
    return <AdminDashboard onBack={() => setShowAdmin(false)} />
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
          {clerkEnabled && (
            <>
              <AuthControls />
              <StudentIdentity />
              <StudentProfilePanel />
            </>
          )}
          <button
            className="sign-in-button"
            type="button"
            onClick={() => setShowAdmin(true)}
          >
            Admin
          </button>
        </div>
      </nav>

      <main>
        <section className="hero">
          <span className="eyebrow">OPPORTUNITIES BUILT FOR STUDENTS</span>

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
              aria-label="Search opportunities and organizations"
              placeholder="Search opportunities or organizations..."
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

        {clerkEnabled && (
          <StudentDashboard
            onExplore={handleDashboardExplore}
            savedOpportunities={savedOpportunities}
            onSavedOpportunitiesChange={handleSavedOpportunitiesChange}
          />
        )}

      <section className="opportunities-section" id="opportunities">
          <div className="section-heading">
            <div>
              <span className="eyebrow">EXPLORE YOUR OPTIONS</span>
              <h2>Featured opportunities</h2>
            </div>

            <span className="results-count" aria-live="polite">
              {loading ? 'Loading...' : `${opportunities.length} shown`}
            </span>
          </div>

          <div className="filters">
            {opportunityTypes.map((type) => (
              <button
                key={type}
                className={selectedType === type ? 'filter active' : 'filter'}
                onClick={() => {
                  setSelectedType(type)
                  resetPage()
                }}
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
                onChange={(event) => {
                  setSelectedWorkMode(event.target.value)
                  resetPage()
                }}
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
                onChange={(event) => {
                  setSelectedAvailability(event.target.value)
                  resetPage()
                }}
              >
                {availabilityStatuses.map((status) => (
                  <option key={status} value={status}>
                    {formatLabel(status)}
                  </option>
                ))}
              </select>
            </label>

            <label className="filter-select">
              <span>Class Year</span>
              <select
                value={selectedClassYear}
                onChange={(event) => {
                  setSelectedClassYear(event.target.value)
                  resetPage()
                }}
              >
                {classYears.map((year) => (
                  <option key={year} value={year}>
                    {formatLabel(year)}
                  </option>
                ))}
              </select>
            </label>

            <form className="major-filter" onSubmit={handleMajorSearch}>
              <label htmlFor="major-filter-input">Major</label>
              <div className="major-filter-controls">
                <input
                  id="major-filter-input"
                  value={major}
                  onChange={(event) => setMajor(event.target.value)}
                  placeholder="e.g. Computer Science"
                />
                <button type="submit">Apply</button>
              </div>
            </form>

            <label className="filter-select">
              <span>Sort By</span>
              <select
                value={sortBy}
                onChange={(event) => {
                  setSortBy(event.target.value)
                  resetPage()
                }}
              >
                <option value="title">Title</option>
                <option value="deadline">Deadline</option>
              </select>
            </label>

            <label className="filter-select">
              <span>Order</span>
              <select
                value={direction}
                onChange={(event) => {
                  setDirection(event.target.value)
                  resetPage()
                }}
              >
                <option value="asc">Ascending</option>
                <option value="desc">Descending</option>
              </select>
            </label>

            <button
              className="clear-filters-button"
              type="button"
              onClick={handleClearFilters}
            >
              Clear Filters
            </button>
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
                <article className="opportunity-card" key={opportunity.id}>
                  {clerkEnabled && (
                    <SaveOpportunityButton
                      opportunity={opportunity}
                      isSaved={savedOpportunities.some(
                        (saved) => saved.id === opportunity.id
                      )}
                      onSavedChange={handleSavedOpportunityChange}
                    />
                  )}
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

                  <div className="card-eligibility">
                    <EligibilityStatus status={opportunity.eligibilityStatus} />

                    <p>
                      Class years:{' '}
                      {opportunity.eligibleClassYears?.length
                        ? opportunity.eligibleClassYears.map(formatLabel).join(', ')
                        : 'Not specified'}
                    </p>

                    {opportunity.minimumGpa != null && (
                      <p>Minimum GPA: {opportunity.minimumGpa}</p>
                    )}
                  </div>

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
                  </div>

                  {opportunity.applicationUrl && (
                    <a
                      className="details-button card-apply-link"
                      href={opportunity.applicationUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                    >
                      Application Page →
                    </a>
                  )}
                </article>
              ))
            ) : (
              <p className="empty-state">
                No opportunities match your filters. Try changing your class
                year or major, or clear your filters.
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
                  {selectedOpportunity.organizationName || 'Organization not listed'}
                </p>

                <div className="modal-metadata">
                  <span>
                    Type: {formatLabel(selectedOpportunity.opportunityType)}
                  </span>
                  <span>
                    Work Mode: {formatLabel(selectedOpportunity.workMode)}
                  </span>
                  <span>
                    Availability: {formatLabel(selectedOpportunity.availabilityStatus)}
                  </span>
                  <span>
                    Deadline: {formatDate(selectedOpportunity.deadline)}
                  </span>
                  <span>
                    Minimum GPA: {selectedOpportunity.minimumGpa ?? 'Not specified'}
                  </span>
                  <span>
                    Eligibility: {formatLabel(selectedOpportunity.eligibilityStatus)}
                  </span>
                </div>

                <h3>Who can apply?</h3>

                <p className="modal-description">
                  Class years:{' '}
                  {selectedOpportunity.eligibleClassYears?.length
                    ? selectedOpportunity.eligibleClassYears.map(formatLabel).join(', ')
                    : 'Not specified'}
                </p>

                <p className="modal-description">
                  Eligible majors:{' '}
                  {selectedOpportunity.eligibleMajors?.length
                    ? selectedOpportunity.eligibleMajors.join(', ')
                    : 'Not specified'}
                </p>

                <p className="modal-description">
                  Last verified:{' '}
                  {formatDate(selectedOpportunity.lastVerifiedDate)}
                </p>

                {selectedOpportunity.eligibilityStatus !== 'VERIFIED' && (
                  <p className="eligibility-notice">
                    Eligibility has not been confirmed as verified. Check the
                    official source before applying.
                  </p>
                )}

                <h3>About this opportunity</h3>

                <p className="modal-description">
                  {selectedOpportunity.description || 'No description provided.'}
                </p>

                {selectedOpportunity.sourceUrl && (
                  <a
                    className="details-button modal-apply-button"
                    href={selectedOpportunity.sourceUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                  >
                    View Official Source →
                  </a>
                )}

                {selectedOpportunity.applicationUrl && (
                  <a
                    className="details-button modal-apply-button"
                    href={selectedOpportunity.applicationUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                  >
                    Visit Application Page →
                  </a>
                )}

                {isPastDeadline(selectedOpportunity.deadline) && (
                  <p className="eligibility-notice">
                    The listed deadline has passed. Check the official source
                    for updated application information.
                  </p>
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
