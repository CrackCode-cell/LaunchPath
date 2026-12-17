const API_BASE_URL = `${(import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '')}/api/v1/opportunities`

function normalizePage(page) {
  const value = Number(page)
  return Number.isInteger(value) && value >= 0 ? value : 0
}

function normalizePageSize(size) {
  const value = Number(size)

  if (!Number.isFinite(value)) {
    return 10
  }

  return Math.min(50, Math.max(1, Math.floor(value)))
}

export async function fetchOpportunities({
  page = 0,
  size = 10,
  opportunityType,
  workMode,
  availabilityStatus,
  search,
  classYear,
  major,
  sortBy = 'title',
  direction = 'asc',
} = {}) {
  const params = new URLSearchParams({
    page: String(normalizePage(page)),
    size: String(normalizePageSize(size)),
    sortBy,
    direction,
  })

  if (opportunityType) params.set('opportunityType', opportunityType)
  if (workMode) params.set('workMode', workMode)
  if (availabilityStatus) params.set('availabilityStatus', availabilityStatus)
  if (search?.trim()) params.set('search', search.trim())
  if (classYear) params.set('classYear', classYear)
  if (major?.trim()) params.set('major', major.trim())

  const response = await fetch(`${API_BASE_URL}?${params.toString()}`)

  if (!response.ok) {
    throw new Error(`Failed to fetch opportunities: ${response.status}`)
  }

  return response.json()
}

export async function fetchOpportunityById(id) {
  const response = await fetch(`${API_BASE_URL}/${id}`)

  if (!response.ok) {
    throw new Error(`Failed to fetch opportunity: ${response.status}`)
  }

  return response.json()
}
