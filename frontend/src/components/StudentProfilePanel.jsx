import { useEffect, useState } from 'react'
import { useAuth } from '@clerk/react'
import {
  fetchCurrentStudent,
  updateStudentProfile,
} from '../api/studentApi'
import { validateStudentProfile } from '../api/studentProfileValidation'

const emptyProfile = {
  displayName: '',
  school: '',
  classYear: '',
  major: '',
}

const classYearOptions = [
  'HIGH_SCHOOL_SENIOR',
  'FRESHMAN',
  'SOPHOMORE',
  'JUNIOR',
  'SENIOR',
]

function formatClassYear(value) {
  if (value === 'HIGH_SCHOOL_SENIOR') return 'High School Senior'

  return value.charAt(0) + value.slice(1).toLowerCase()
}

function StudentProfilePanel() {
  const { isLoaded, isSignedIn, getToken } = useAuth()

  const [open, setOpen] = useState(false)
  const [profile, setProfile] = useState(emptyProfile)
  const [loading, setLoading] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    if (!open || !isLoaded || !isSignedIn) return

    let ignore = false

    async function loadProfile() {
      setLoading(true)
      setError('')
      setSuccess('')

      try {
        const token = await getToken()
        const student = await fetchCurrentStudent(token)

        if (!ignore) {
          setProfile({
            displayName: student.displayName || '',
            school: student.school || '',
            classYear: student.classYear || '',
            major: student.major || '',
          })
        }
      } catch (err) {
        if (!ignore) setError(err.message)
      } finally {
        if (!ignore) setLoading(false)
      }
    }

    loadProfile()

    return () => {
      ignore = true
    }
  }, [open, isLoaded, isSignedIn, getToken])

  function handleChange(event) {
    const { name, value } = event.target

    setProfile((current) => ({
      ...current,
      [name]: value,
    }))

    setSuccess('')
  }

  async function handleSubmit(event) {
    event.preventDefault()

    const validationError = validateStudentProfile(profile)
    if (validationError) {
      setError(validationError)
      setSuccess('')
      return
    }

    setSaving(true)
    setError('')
    setSuccess('')

    try {
      const token = await getToken()

      const saved = await updateStudentProfile(token, {
        displayName: profile.displayName.trim(),
        school: profile.school.trim(),
        classYear: profile.classYear,
        major: profile.major.trim(),
      })

      setProfile({
        displayName: saved.displayName || '',
        school: saved.school || '',
        classYear: saved.classYear || '',
        major: saved.major || '',
      })

      setSuccess('Your profile has been saved successfully.')
    } catch (err) {
      setError(err.message)
    } finally {
      setSaving(false)
    }
  }

  if (!isLoaded || !isSignedIn) return null

  return (
    <>
      <button
        className="profile-nav-button"
        type="button"
        onClick={() => setOpen(true)}
      >
        My Profile
      </button>

      {open && (
        <div
          className="profile-overlay"
          onMouseDown={(event) => {
            if (event.target === event.currentTarget) {
              setOpen(false)
            }
          }}
        >
          <section
            className="profile-panel"
            role="dialog"
            aria-modal="true"
            aria-labelledby="profile-title"
          >
            <button
              className="profile-close"
              type="button"
              onClick={() => setOpen(false)}
              aria-label="Close profile"
            >
              ×
            </button>

            <span className="eyebrow">YOUR LAUNCHPATH ACCOUNT</span>
            <h2 id="profile-title">Student Profile</h2>
            <p className="profile-intro">
              Keep your academic information updated to help organize
              your opportunity discovery experience.
            </p>

            {loading ? (
              <p className="profile-message">Loading your profile...</p>
            ) : (
              <form className="profile-form" onSubmit={handleSubmit}>
                <label>
                  Display Name
                  <input
                    name="displayName"
                    value={profile.displayName}
                    onChange={handleChange}
                    maxLength={100}
                    required
                    placeholder="Your name"
                  />
                </label>

                <label>
                  School
                  <input
                    name="school"
                    value={profile.school}
                    onChange={handleChange}
                    maxLength={180}
                    placeholder="Your school or university"
                  />
                </label>

                <label>
                  Class Year
                  <select
                    name="classYear"
                    value={profile.classYear}
                    onChange={handleChange}
                  >
                    <option value="">Select class year</option>
                    {classYearOptions.map((year) => (
                      <option key={year} value={year}>
                        {formatClassYear(year)}
                      </option>
                    ))}
                  </select>
                </label>

                <label>
                  Major or Intended Field
                  <input
                    name="major"
                    value={profile.major}
                    onChange={handleChange}
                    maxLength={100}
                    placeholder="e.g. Computer Engineering"
                  />
                </label>

                {error && (
                  <p className="profile-error" role="alert">
                    {error}
                  </p>
                )}

                {success && (
                  <p className="profile-success" role="status">
                    {success}
                  </p>
                )}

                <button
                  className="profile-save-button"
                  type="submit"
                  disabled={saving || !profile.displayName.trim()}
                >
                  {saving ? 'Saving...' : 'Save Profile'}
                </button>
              </form>
            )}

            {error && loading && (
              <p className="profile-error" role="alert">{error}</p>
            )}
          </section>
        </div>
      )}
    </>
  )
}

export default StudentProfilePanel
