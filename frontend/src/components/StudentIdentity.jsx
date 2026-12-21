import { useAuth } from '@clerk/react'
import { useEffect, useState } from 'react'
import { fetchCurrentStudent } from '../api/studentApi'

function StudentIdentity() {
  const { isLoaded, isSignedIn, getToken } = useAuth()
  const [status, setStatus] = useState('loading')

  useEffect(() => {
    let ignore = false

    async function loadStudent() {
      if (!isLoaded) return

      if (!isSignedIn) {
        setStatus('signed-out')
        return
      }

      setStatus('loading')

      try {
        const token = await getToken()

        if (!token) {
          throw new Error('No student session token was returned.')
        }

        await fetchCurrentStudent(token)

        if (!ignore) {
          setStatus('connected')
        }
      } catch {
        if (!ignore) {
          setStatus('unavailable')
        }
      }
    }

    loadStudent()

    return () => {
      ignore = true
    }
  }, [isLoaded, isSignedIn, getToken])

  if (!isLoaded || status === 'loading') {
    return <span className="student-identity">Loading account...</span>
  }

  if (!isSignedIn) {
    return null
  }

  return (
    <span className="student-identity" aria-live="polite">
      {status === 'connected'
        ? 'Student account connected'
        : 'Student account unavailable'}
    </span>
  )
}

export default StudentIdentity
