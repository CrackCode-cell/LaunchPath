import { useEffect, useState } from 'react'
import { useAuth } from '@clerk/react'

import { fetchCurrentStudent } from '../api/studentApi'
import {
  dashboardCategories,
  getProfileCompletion,
  getStudentGreeting,
} from '../api/studentDashboard'

function StudentDashboard({ onExplore }) {
  const { isLoaded, isSignedIn, getToken } = useAuth()

  const [profile, setProfile] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!isLoaded || !isSignedIn) return

    let ignore = false

    async function loadStudent() {
      try {
        const token = await getToken()
        const student = await fetchCurrentStudent(token)

        if (!ignore) {
          setProfile(student)
          setError('')
        }
      } catch (err) {
        if (!ignore) setError(err.message)
      } finally {
        if (!ignore) setLoading(false)
      }
    }

    loadStudent()

    return () => {
      ignore = true
    }
  }, [isLoaded, isSignedIn, getToken])

  if (!isLoaded || !isSignedIn) return null

  const completion = getProfileCompletion(profile || {})

  return (
    <section className="student-dashboard" aria-labelledby="dashboard-title">
      <div className="dashboard-welcome">
        <span className="eyebrow">YOUR STUDENT DASHBOARD</span>

        <h2 id="dashboard-title">
          {loading
            ? 'Welcome to LaunchPath!'
            : getStudentGreeting(profile)}
        </h2>

        <p>
          Discover opportunities, explore new experiences, and take your
          next step forward.
        </p>
      </div>

      <div className="dashboard-profile-card">
        <div className="dashboard-profile-heading">
          <div>
            <span className="dashboard-card-label">YOUR PROFILE</span>
            <h3>Profile completion</h3>
          </div>

          <strong>{completion.percentage}%</strong>
        </div>

        <div
          className="dashboard-progress-track"
          role="progressbar"
          aria-label="Profile completion"
          aria-valuenow={completion.percentage}
          aria-valuemin={0}
          aria-valuemax={100}
        >
          <div
            className="dashboard-progress-fill"
            style={{ width: `${completion.percentage}%` }}
          />
        </div>

        <p>
          {loading
            ? 'Loading your student profile...'
            : `${completion.completed} of ${completion.total} profile fields completed`}
        </p>

        {error && (
          <p className="dashboard-error" role="status">
            Profile information is temporarily unavailable. You can still
            explore opportunities.
          </p>
        )}
      </div>

      <div className="dashboard-explore">
        <div>
          <span className="dashboard-card-label">GET STARTED</span>
          <h3>Explore opportunities</h3>
          <p>Choose an area to find opportunities that interest you.</p>
        </div>

        <div className="dashboard-category-grid">
          {dashboardCategories.map((category) => (
            <button
              className="dashboard-category-button"
              type="button"
              key={category.value}
              onClick={() => onExplore(category.value)}
            >
              {category.label}
              <span aria-hidden="true">→</span>
            </button>
          ))}
        </div>
      </div>
    </section>
  )
}

export default StudentDashboard
