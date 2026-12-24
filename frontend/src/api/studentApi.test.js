import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import {
  fetchCurrentStudent,
  updateStudentProfile,
} from './studentApi'

describe('student API', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('loads the current student using a Bearer token', async () => {
    const student = { userId: 'user_launchpath_test' }

    fetch.mockResolvedValue({
      ok: true,
      json: async () => student,
    })

    const result = await fetchCurrentStudent('test-clerk-token')

    expect(fetch).toHaveBeenCalledWith(expect.stringContaining('/api/v1/student/me'), {
      headers: {
        Authorization: 'Bearer test-clerk-token',
      },
    })

    expect(result).toEqual(student)
  })

  it('updates the student profile using PUT', async () => {
    const profile = {
      displayName: 'LaunchPath Student',
      school: 'University of Washington',
      classYear: 'FRESHMAN',
      major: 'Computer Engineering',
    }

    fetch.mockResolvedValue({
      ok: true,
      json: async () => ({ userId: 'user_test', ...profile }),
    })

    const result = await updateStudentProfile('test-token', profile)

    expect(fetch).toHaveBeenCalledWith(
      expect.stringContaining('/api/v1/student/me/profile'),
      {
        method: 'PUT',
        headers: {
          Authorization: 'Bearer test-token',
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(profile),
      },
    )

    expect(result.displayName).toBe('LaunchPath Student')
  })

  it('rejects a missing token', async () => {
    await expect(fetchCurrentStudent('')).rejects.toThrow(
      'A valid student session is required.',
    )

    expect(fetch).not.toHaveBeenCalled()
  })

  it('handles unauthorized requests', async () => {
    fetch.mockResolvedValue({ ok: false, status: 401 })

    await expect(fetchCurrentStudent('expired-token')).rejects.toThrow(
      'Your student session is not authorized.',
    )
  })

  it('handles accounts without student access', async () => {
    fetch.mockResolvedValue({ ok: false, status: 403 })

    await expect(fetchCurrentStudent('test-token')).rejects.toThrow(
      'This account does not have student access.',
    )
  })

  it('handles other API errors', async () => {
    fetch.mockResolvedValue({ ok: false, status: 500 })

    await expect(fetchCurrentStudent('test-token')).rejects.toThrow(
      'Student request failed: 500.',
    )
  })
})
