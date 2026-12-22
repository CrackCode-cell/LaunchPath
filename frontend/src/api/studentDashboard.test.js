import { describe, expect, it } from 'vitest'

import {
  dashboardCategories,
  getProfileCompletion,
  getStudentGreeting,
} from './studentDashboard'

describe('getProfileCompletion', () => {
  it('returns zero for an empty profile', () => {
    expect(getProfileCompletion()).toEqual({
      completed: 0,
      total: 4,
      percentage: 0,
    })
  })

  it('counts completed profile fields', () => {
    expect(
      getProfileCompletion({
        displayName: 'Alex',
        school: 'Example University',
        classYear: '',
        major: 'Computer Science',
      }),
    ).toEqual({
      completed: 3,
      total: 4,
      percentage: 75,
    })
  })

  it('recognizes a fully completed profile', () => {
    expect(
      getProfileCompletion({
        displayName: 'Alex',
        school: 'Example University',
        classYear: 'FRESHMAN',
        major: 'Computer Science',
      }).percentage,
    ).toBe(100)
  })

  it('does not count whitespace-only fields', () => {
    expect(
      getProfileCompletion({
        displayName: '   ',
        school: 'Example University',
        classYear: '',
        major: '',
      }).completed,
    ).toBe(1)
  })
})

describe('getStudentGreeting', () => {
  it('personalizes the greeting', () => {
    expect(
      getStudentGreeting({ displayName: 'Alex' }),
    ).toBe('Welcome back, Alex!')
  })

  it('uses a fallback for an empty profile', () => {
    expect(getStudentGreeting({ displayName: '' })).toBe(
      'Welcome to LaunchPath!',
    )
  })
})

describe('dashboardCategories', () => {
  it('contains the four main opportunity categories', () => {
    expect(dashboardCategories.map((category) => category.value)).toEqual([
      'INTERNSHIP',
      'RESEARCH',
      'FELLOWSHIP',
      'PROGRAM',
    ])
  })
})
