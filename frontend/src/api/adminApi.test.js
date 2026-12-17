import { afterEach, describe, expect, it, vi } from 'vitest'
import {
  approveOpportunity,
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

    expect(fetchMock).toHaveBeenCalledOnce()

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
    expect(options.headers.Authorization).toBe(
      `Basic ${btoa('admin:secret')}`,
    )
  })

  it('sends a PATCH request to reject an opportunity', async () => {
    const fetchMock = vi.fn().mockResolvedValue(mockResponse(200, { id: '123' }))
    vi.stubGlobal('fetch', fetchMock)

    await rejectOpportunity('123', 'admin', 'secret')

    const [url, options] = fetchMock.mock.calls[0]

    expect(url).toContain('/admin/opportunities/123/reject')
    expect(options.method).toBe('PATCH')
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
    ).rejects.toThrow('Access denied. This account does not have admin permission.')
  })
})
