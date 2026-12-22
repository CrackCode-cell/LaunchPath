import { afterEach, describe, expect, it, vi } from 'vitest'
import {
  approveOpportunity,
  fetchAdminSummary,
  fetchModerationHistory,
  fetchPendingOpportunities,
  rejectOpportunity,
} from './adminApi'

function mockResponse(status, data = {}) {
  return {
    ok: status >= 200 && status < 300,
    status,
    json: vi.fn().mockResolvedValue(data),
  }
}

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('adminApi', () => {
  it('fetches pending opportunities with admin authentication', async () => {
    const data = {
      content: [{ id: '123', title: 'Software Engineering Intern' }],
      totalPages: 1,
      totalElements: 1,
    }

    const fetchMock = vi.fn().mockResolvedValue(mockResponse(200, data))
    vi.stubGlobal('fetch', fetchMock)

    const result = await fetchPendingOpportunities('admin', 'secret', 0, 10)

    const [url, options] = fetchMock.mock.calls[0]

    expect(url).toContain('/api/v1/admin/opportunities/pending')
    expect(url).toContain('page=0')
    expect(url).toContain('size=10')
    expect(options.headers.Authorization).toBe(
      `Basic ${btoa('admin:secret')}`,
    )
    expect(result).toEqual(data)
  })

  it('sends a PATCH request to approve an opportunity', async () => {
    const fetchMock = vi.fn().mockResolvedValue(mockResponse(200, { id: '123' }))
    vi.stubGlobal('fetch', fetchMock)

    await approveOpportunity('123', 'admin', 'secret')

    const [url, options] = fetchMock.mock.calls[0]

    expect(url).toContain('/admin/opportunities/123/approve')
    expect(options.method).toBe('PATCH')
  })

  it('sends a PATCH request to reject an opportunity', async () => {
    const fetchMock = vi.fn().mockResolvedValue(mockResponse(200, { id: '123' }))
    vi.stubGlobal('fetch', fetchMock)

    await rejectOpportunity('123', 'admin', 'secret')

    const [url, options] = fetchMock.mock.calls[0]

    expect(url).toContain('/admin/opportunities/123/reject')
    expect(options.method).toBe('PATCH')
  })

  it('fetches the moderation summary', async () => {
    const data = {
      pending: 5,
      approved: 12,
      rejected: 3,
    }

    const fetchMock = vi.fn().mockResolvedValue(mockResponse(200, data))
    vi.stubGlobal('fetch', fetchMock)

    const result = await fetchAdminSummary('admin', 'secret')

    const [url, options] = fetchMock.mock.calls[0]

    expect(url).toContain('/admin/opportunities/summary')
    expect(options.headers.Authorization).toBe(
      `Basic ${btoa('admin:secret')}`,
    )
    expect(result).toEqual(data)
  })

  it('fetches global moderation history with pagination', async () => {
    const data = {
      content: [{ reviewedBy: 'admin-one', newStatus: 'APPROVED' }],
      totalElements: 1,
      totalPages: 1,
    }

    const fetchMock = vi.fn().mockResolvedValue(mockResponse(200, data))
    vi.stubGlobal('fetch', fetchMock)

    const result = await fetchModerationHistory('admin', 'secret', 1, 20)

    const [url] = fetchMock.mock.calls[0]
    const parsedUrl = new URL(url, 'http://localhost')

    expect(parsedUrl.pathname).toContain('/admin/opportunities/history')
    expect(parsedUrl.searchParams.get('page')).toBe('1')
    expect(parsedUrl.searchParams.get('size')).toBe('20')
    expect(result).toEqual(data)
  })

  it('filters moderation history by reviewer and decision', async () => {
    const fetchMock = vi.fn().mockResolvedValue(
      mockResponse(200, { content: [], totalElements: 0 }),
    )
    vi.stubGlobal('fetch', fetchMock)

    await fetchModerationHistory(
      'admin',
      'secret',
      0,
      10,
      ' admin-one ',
      'APPROVED',
    )

    const [url] = fetchMock.mock.calls[0]
    const parsedUrl = new URL(url, 'http://localhost')

    expect(parsedUrl.searchParams.get('reviewedBy')).toBe('admin-one')
    expect(parsedUrl.searchParams.get('decision')).toBe('APPROVED')
  })

  it('omits empty moderation history filters', async () => {
    const fetchMock = vi.fn().mockResolvedValue(mockResponse(200, {}))
    vi.stubGlobal('fetch', fetchMock)

    await fetchModerationHistory('admin', 'secret', 0, 10, '   ', '')

    const [url] = fetchMock.mock.calls[0]
    const parsedUrl = new URL(url, 'http://localhost')

    expect(parsedUrl.searchParams.has('reviewedBy')).toBe(false)
    expect(parsedUrl.searchParams.has('decision')).toBe(false)
  })

  it('handles invalid admin credentials', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(mockResponse(401)))

    await expect(
      fetchPendingOpportunities('admin', 'wrong-password'),
    ).rejects.toThrow('Invalid admin username or password.')
  })

  it('handles insufficient admin permissions', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(mockResponse(403)))

    await expect(
      fetchPendingOpportunities('user', 'secret'),
    ).rejects.toThrow(
      'Access denied. This account does not have admin permission.',
    )
  })

  it('handles server errors when loading moderation history', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(mockResponse(500)))

    await expect(
      fetchModerationHistory('admin', 'secret'),
    ).rejects.toThrow('Loading moderation history failed with status 500.')
  })
})
