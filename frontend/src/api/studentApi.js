const API_ROOT = `${(import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '')}/api/v1`

async function studentRequest(path, token, options = {}) {
  if (!token) {
    throw new Error('A valid student session is required.')
  }

  const response = await fetch(`${API_ROOT}${path}`, {
    ...options,
    headers: {
      Authorization: `Bearer ${token}`,
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...options.headers,
    },
  })

  if (!response.ok) {
    if (response.status === 401) {
      throw new Error('Your student session is not authorized.')
    }

    if (response.status === 403) {
      throw new Error('This account does not have student access.')
    }

    throw new Error(`Student request failed: ${response.status}.`)
  }

  return response.json()
}

export function fetchCurrentStudent(token) {
  return studentRequest('/student/me', token)
}

export function updateStudentProfile(token, profile) {
  return studentRequest('/student/me/profile', token, {
    method: 'PUT',
    body: JSON.stringify(profile),
  })
}
