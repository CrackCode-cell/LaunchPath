export function validateStudentProfile(profile) {
  if (!profile.displayName?.trim()) {
    return 'Display name is required.'
  }

  if (profile.displayName.trim().length > 100) {
    return 'Display name must be 100 characters or fewer.'
  }

  if ((profile.school || '').trim().length > 180) {
    return 'School must be 180 characters or fewer.'
  }

  if ((profile.major || '').trim().length > 100) {
    return 'Major must be 100 characters or fewer.'
  }

  return ''
}
