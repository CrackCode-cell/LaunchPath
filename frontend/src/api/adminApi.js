const API_ROOT = `${(import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '')}/api/v1`

function createAuthHeaders(username, password) {
  const credentials = new TextEncoder().encode(`${username}:${password}`)
  const binary = Array.from(credentials, (byte) =>
    String.fromCharCode(byte),
  ).join('')

  return {
    Authorization: `Basic ${btoa(binary)}`,
    'Content-Type': 'application/json',
  }
}

async function handleResponse(response, action) {
  if (!response.ok) {
    if (response.status === 401) {
      throw new Error('Invalid admin username or password.')
    }

    if (response.status === 403) {
      throw new Error('Access denied. This account does not have admin permission.')
    }

    if (response.status === 404) {
      throw new Error('This opportunity is no longer pending review.')
    }

    throw new Error(`${action} failed with status ${response.status}.`)
  }

  return response.json()
}

export async function fetchPendingOpportunities(
  username,
  password,
  page = 0,
  size = 10,
) {
  const headers = createAuthHeaders(username, password)

  const response = await fetch(
    `${API_ROOT}/admin/opportunities/pending?page=${page}&size=${size}`,
    { headers },
  )

  return handleResponse(response, 'Loading pending opportunities')
}

async function updateReviewStatus(id, username, password, action) {
  const headers = createAuthHeaders(username, password)

  const response = await fetch(
    `${API_ROOT}/admin/opportunities/${id}/${action}`,
    {
      method: 'PATCH',
      headers,
    },
  )

  return handleResponse(response, action === 'approve' ? 'Approval' : 'Rejection')
}

export function approveOpportunity(id, username, password) {
  return updateReviewStatus(id, username, password, 'approve')
}

export function rejectOpportunity(id, username, password) {
  return updateReviewStatus(id, username, password, 'reject')
}


export async function fetchAdminSummary(username, password) {
  const headers = createAuthHeaders(username, password)

  const response = await fetch(
    `${API_ROOT}/admin/opportunities/summary`,
    { headers },
  )

  return handleResponse(response, 'Loading moderation summary')
}

export async function fetchModerationHistory(
  username,
  password,
  page = 0,
  size = 10,
  reviewedBy = '',
  decision = '',
) {
  const headers = createAuthHeaders(username, password)
  const params = new URLSearchParams({ page, size })

  if (reviewedBy.trim()) params.set('reviewedBy', reviewedBy.trim())
  if (decision) params.set('decision', decision)

  const response = await fetch(
    `${API_ROOT}/admin/opportunities/history?${params.toString()}`,
    { headers },
  )

  return handleResponse(response, 'Loading moderation history')
}

export async function fetchPendingOrganizations(username, password) {
  const headers = createAuthHeaders(username, password)
  const response = await fetch(`${API_ROOT}/admin/organizations/pending`, {
    headers,
  })
  return handleResponse(response, 'Loading pending organizations')
}

async function updateOrganizationStatus(id, username, password, action) {
  const headers = createAuthHeaders(username, password)
  const response = await fetch(
    `${API_ROOT}/admin/organizations/${id}/${action}`,
    {
      method: 'PATCH',
      headers,
    },
  )
  return handleResponse(response, `Organization ${action}`)
}

export function approveOrganization(id, username, password) {
  return updateOrganizationStatus(id, username, password, 'approve')
}

export function rejectOrganization(id, username, password) {
  return updateOrganizationStatus(id, username, password, 'reject')
}
