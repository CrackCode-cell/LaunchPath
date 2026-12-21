import { describe, expect, it } from 'vitest'

import { validateStudentProfile } from './studentProfileValidation'

describe('validateStudentProfile', () => {
  it('accepts a valid student profile', () => {
    expect(
      validateStudentProfile({
        displayName: 'Alex Student',
        school: 'Example University',
        classYear: 'FRESHMAN',
        major: 'Computer Engineering',
      }),
    ).toBe('')
  })

  it('rejects a blank display name', () => {
    expect(
      validateStudentProfile({
        displayName: '   ',
        school: '',
        major: '',
      }),
    ).toBe('Display name is required.')
  })

  it('rejects a display name over 100 characters', () => {
    expect(
      validateStudentProfile({
        displayName: 'A'.repeat(101),
      }),
    ).toBe('Display name must be 100 characters or fewer.')
  })

  it('rejects a school over 180 characters', () => {
    expect(
      validateStudentProfile({
        displayName: 'Alex',
        school: 'S'.repeat(181),
      }),
    ).toBe('School must be 180 characters or fewer.')
  })

  it('rejects a major over 100 characters', () => {
    expect(
      validateStudentProfile({
        displayName: 'Alex',
        major: 'M'.repeat(101),
      }),
    ).toBe('Major must be 100 characters or fewer.')
  })

  it('accepts optional empty school and major fields', () => {
    expect(
      validateStudentProfile({
        displayName: 'Alex',
        school: '',
        major: '',
      }),
    ).toBe('')
  })
})
