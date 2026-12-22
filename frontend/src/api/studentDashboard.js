export const dashboardCategories = [
  { label: 'Internships', value: 'INTERNSHIP' },
  { label: 'Research', value: 'RESEARCH' },
  { label: 'Fellowships', value: 'FELLOWSHIP' },
  { label: 'Programs', value: 'PROGRAM' },
]

export function getProfileCompletion(profile = {}) {
  const fields = [
    profile.displayName,
    profile.school,
    profile.classYear,
    profile.major,
  ]

  const completed = fields.filter(
    (value) => typeof value === 'string' && value.trim().length > 0,
  ).length

  return {
    completed,
    total: fields.length,
    percentage: Math.round((completed / fields.length) * 100),
  }
}

export function getStudentGreeting(profile) {
  const name = profile?.displayName?.trim()
  return name ? `Welcome back, ${name}!` : 'Welcome to LaunchPath!'
}
