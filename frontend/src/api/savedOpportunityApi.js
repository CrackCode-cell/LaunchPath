const API_ROOT = `${(import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '')}/api/v1`

const SAVED_PATH = '/student/me/saved-opportunities'

async function savedOpportunityRequest(path, token, method = 'GET') {
  if (!token) {
    throw new Error('A valid student session is required.')
  }

  const response = await fetch(`${API_ROOT}${SAVED_PATH}${path}`, {
    method,
    headers: {
      Authorization: `Bearer ${token}`,
    },
  })

  if (!response.ok) {
    if (response.status === 401) {
      throw new Error('Your student session is not authorized.')
    }

    if (response.status === 403) {
      throw new Error('This account does not have student access.')
    }

    if (response.status === 404) {
      throw new Error('The requested opportunity was not found.')
    }

    throw new Error(`Saved opportunity request failed: ${response.status}.`)
  }

  if (response.status === 204) {
    return null
  }

  return response.json()
}

export function fetchSavedOpportunities(token) {
  return savedOpportunityRequest('', token)
}

export function saveOpportunity(token, opportunityId) {
  return savedOpportunityRequest(`/${opportunityId}`, token, 'PUT')
}

export function removeSavedOpportunity(token, opportunityId) {
  return savedOpportunityRequest(`/${opportunityId}`, token, 'DELETE')
}
