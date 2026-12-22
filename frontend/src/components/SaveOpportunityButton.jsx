import { useState } from 'react'
import { useAuth } from '@clerk/react'
import {
  removeSavedOpportunity,
  saveOpportunity,
} from '../api/savedOpportunityApi'

function SaveOpportunityButton({
  opportunity,
  isSaved,
  onSavedChange,
}) {
  const { isLoaded, isSignedIn, getToken } = useAuth()
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  async function handleToggle() {
    if (!isLoaded || !isSignedIn || saving) return

    setSaving(true)
    setError('')

    try {
      const token = await getToken()

      if (isSaved) {
        await removeSavedOpportunity(token, opportunity.id)
        onSavedChange(opportunity, false)
      } else {
        await saveOpportunity(token, opportunity.id)
        onSavedChange(opportunity, true)
      }
    } catch (err) {
      setError(err.message || 'Unable to update saved opportunity.')
    } finally {
      setSaving(false)
    }
  }

  if (!isLoaded || !isSignedIn) return null

  return (
    <div className="save-opportunity-control">
      <button
        className="save-opportunity-button"
        type="button"
        onClick={handleToggle}
        disabled={saving}
        aria-pressed={isSaved}
      >
        {saving ? 'Updating...' : isSaved ? 'Remove Saved' : 'Save Opportunity'}
      </button>

      {error && (
        <p className="save-opportunity-error" role="alert">
          {error}
        </p>
      )}
    </div>
  )
}

export default SaveOpportunityButton
