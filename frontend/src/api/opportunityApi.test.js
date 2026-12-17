import { afterEach, describe, expect, it, vi } from 'vitest'
import {
  fetchOpportunities,
  fetchOpportunityById,
} from './opportunityApi.js'

function getRequestedUrl(fetchMock) {
  return new URL(
    fetchMock.mock.calls[0][0],
    'http://localhost',
  )
}

describe('fetchOpportunities', () => {
  afterEach(() => {
    vi.restoreAllMocks()
    vi.unstubAllGlobals()
  })

  it('defaults invalid page numbers to zero', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ content: [] }),
    })

    vi.stubGlobal('fetch', fetchMock)

    await fetchOpportunities({ page: -5 })

    expect(getRequestedUrl(fetchMock).searchParams.get('page')).toBe('0')
  })

  it('limits page size to a maximum of 50', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ content: [] }),
    })

    vi.stubGlobal('fetch', fetchMock)

    await fetchOpportunities({ size: 100 })

    expect(getRequestedUrl(fetchMock).searchParams.get('size')).toBe('50')
  })

  it('defaults invalid page sizes to 10', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ content: [] }),
    })

    vi.stubGlobal('fetch', fetchMock)

    await fetchOpportunities({ size: Number.NaN })

    expect(getRequestedUrl(fetchMock).searchParams.get('size')).toBe('10')
  })

  it('trims search terms before sending the request', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ content: [] }),
    })

    vi.stubGlobal('fetch', fetchMock)

    await fetchOpportunities({ search: '  software engineer  ' })

    expect(getRequestedUrl(fetchMock).searchParams.get('search'))
      .toBe('software engineer')
  })

  it('sends class year and major eligibility filters', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ content: [] }),
    })

    vi.stubGlobal('fetch', fetchMock)

    await fetchOpportunities({
      classYear: 'FRESHMAN',
      major: 'Computer Science',
    })

    const params = getRequestedUrl(fetchMock).searchParams

    expect(params.get('classYear')).toBe('FRESHMAN')
    expect(params.get('major')).toBe('Computer Science')
  })

  it('throws an error when the API request fails', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: false,
      status: 500,
    })

    vi.stubGlobal('fetch', fetchMock)

    await expect(fetchOpportunities()).rejects.toThrow(
      'Failed to fetch opportunities: 500',
    )
  })
})

describe('fetchOpportunityById', () => {
  afterEach(() => {
    vi.restoreAllMocks()
    vi.unstubAllGlobals()
  })

  it('fetches an opportunity using its ID', async () => {
    const opportunity = {
      id: '123',
      title: 'Software Engineer Intern',
    }

    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => opportunity,
    })

    vi.stubGlobal('fetch', fetchMock)

    const result = await fetchOpportunityById('123')

    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringContaining('/api/v1/opportunities/123'),
    )
    expect(result).toEqual(opportunity)
  })
})
