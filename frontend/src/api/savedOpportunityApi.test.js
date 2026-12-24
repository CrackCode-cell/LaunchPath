import { afterEach, describe, expect, it, vi } from 'vitest'

import {
  fetchSavedOpportunities,
  removeSavedOpportunity,
  saveOpportunity,
} from './savedOpportunityApi'

afterEach(() => {
  vi.restoreAllMocks()
})

describe('saved opportunity API', () => {
  it('fetches saved opportunities using the student token', async () => {
    const saved = [{ id: 'opportunity-1', title: 'Research Program' }]

    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: true,
      status: 200,
      json: vi.fn().mockResolvedValue(saved),
    }))

    await expect(fetchSavedOpportunities('student-token')).resolves.toEqual(saved)

    expect(fetch).toHaveBeenCalledWith(
      expect.stringContaining('/api/v1/student/me/saved-opportunities'),
      expect.objectContaining({
        method: 'GET',
        headers: {
          Authorization: 'Bearer student-token',
        },
      }),
    )
  })

  it('saves an opportunity using PUT', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: true,
      status: 204,
    }))

    await expect(
      saveOpportunity('student-token', 'opportunity-1'),
    ).resolves.toBeNull()

    expect(fetch).toHaveBeenCalledWith(
      expect.stringContaining('/api/v1/student/me/saved-opportunities/opportunity-1'),
      expect.objectContaining({
        method: 'PUT',
      }),
    )
  })

  it('removes an opportunity using DELETE', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: true,
      status: 204,
    }))

    await expect(
      removeSavedOpportunity('student-token', 'opportunity-1'),
    ).resolves.toBeNull()

    expect(fetch).toHaveBeenCalledWith(
      expect.stringContaining('/api/v1/student/me/saved-opportunities/opportunity-1'),
      expect.objectContaining({
        method: 'DELETE',
      }),
    )
  })

  it('rejects requests without a student token', async () => {
    await expect(fetchSavedOpportunities(null)).rejects.toThrow(
      'A valid student session is required.',
    )

    expect(fetch).not.toHaveBeenCalled()
  })

  it('handles unauthorized requests', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: false,
      status: 401,
    }))

    await expect(fetchSavedOpportunities('expired-token')).rejects.toThrow(
      'Your student session is not authorized.',
    )
  })

  it('handles forbidden requests', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: false,
      status: 403,
    }))

    await expect(fetchSavedOpportunities('student-token')).rejects.toThrow(
      'This account does not have student access.',
    )
  })

  it('handles missing opportunities', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: false,
      status: 404,
    }))

    await expect(
      saveOpportunity('student-token', 'missing-id'),
    ).rejects.toThrow('The requested opportunity was not found.')
  })

  it('handles other server errors', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: false,
      status: 500,
    }))

    await expect(fetchSavedOpportunities('student-token')).rejects.toThrow(
      'Saved opportunity request failed: 500.',
    )
  })
})
