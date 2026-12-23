import { useEffect, useState } from "react";
import { useAuth } from "@clerk/react";
import {
  registerOrganization,
  getMyOrganization,
  getMyOpportunities,
  submitOrganizationOpportunity,
} from "../api/organizationApi";
import "./OrganizationDashboard.css";

const emptyOrganization = {
  name: "",
  website: "",
  description: "",
};

const emptyOpportunity = {
  title: "",
  description: "",
  field: "",
  opportunityType: "INTERNSHIP",
  workMode: "REMOTE",
  applicationUrl: "",
  deadline: "",
  sourceUrl: "",
};

function extractItems(result) {
  if (Array.isArray(result)) return result;
  if (Array.isArray(result?.content)) return result.content;
  if (Array.isArray(result?.items)) return result.items;
  if (Array.isArray(result?.data)) return result.data;
  return [];
}

export default function OrganizationDashboard() {
  const { isLoaded, isSignedIn, getToken } = useAuth();
  const [organization, setOrganization] = useState(null);
  const [opportunities, setOpportunities] = useState([]);
  const [organizationForm, setOrganizationForm] =
    useState(emptyOrganization);
  const [opportunityForm, setOpportunityForm] =
    useState(emptyOpportunity);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function loadDashboard() {
    if (!isLoaded || !isSignedIn) {
      setLoading(false);
      setError("Sign in to access your organization dashboard.");
      return;
    }

    setLoading(true);
    setError("");

    try {
      const token = await getToken();
      const result = await getMyOrganization(token);
      setOrganization(result);

      if (result?.id) {
        const submissions = await getMyOpportunities(token);
        setOpportunities(extractItems(submissions));
      } else {
        setOpportunities([]);
      }
    } catch (err) {
      if (err.status === 404) {
        setOrganization(null);
        setOpportunities([]);
      } else {
        setError(err.message || "Unable to load your organization dashboard.");
      }
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    let cancelled = false;

    async function loadInitialDashboard() {
      if (!isLoaded) return;

      if (!isSignedIn) {
        if (!cancelled) {
          setLoading(false);
          setError("Sign in to access your organization dashboard.");
        }
        return;
      }

      try {
        const token = await getToken();
        const result = await getMyOrganization(token);

        if (cancelled) return;
        setOrganization(result);

        if (result?.id) {
          const submissions = await getMyOpportunities(token);
          if (cancelled) return;
          setOpportunities(extractItems(submissions));
        } else {
          setOpportunities([]);
        }
        setError("");
      } catch (err) {
        if (cancelled) return;

        if (err.status === 404) {
          setOrganization(null);
          setOpportunities([]);
        } else {
          setError(err.message || "Unable to load your organization dashboard.");
        }
      } finally {
        if (!cancelled) setLoading(false);
      }
    }

    loadInitialDashboard();

    return () => {
      cancelled = true;
    };
  }, [isLoaded, isSignedIn, getToken]);

  function updateOrganization(event) {
    const { name, value } = event.target;
    setOrganizationForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  function updateOpportunity(event) {
    const { name, value } = event.target;
    setOpportunityForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  async function handleRegistration(event) {
    event.preventDefault();
    setSubmitting(true);
    setError("");
    setNotice("");

    try {
      const token = await getToken();
      await registerOrganization(token, organizationForm);
      setOrganizationForm(emptyOrganization);
      setNotice("Organization registered successfully.");
      await loadDashboard();
    } catch (err) {
      setError(
        err.message || "Unable to register this organization."
      );
    } finally {
      setSubmitting(false);
    }
  }

  async function handleOpportunitySubmission(event) {
    event.preventDefault();

    if (!organization?.id) return;

    setSubmitting(true);
    setError("");
    setNotice("");

    try {
      const token = await getToken();
      await submitOrganizationOpportunity(token, organization.id, {
        ...opportunityForm,
        organizationId: organization.id,
        eligibleClassYears: [],
        eligibleMajors: [],
        minimumGpa: null,
        eligibilityStatus: "UNKNOWN",
        lastVerifiedDate: null,
      });

      setOpportunityForm(emptyOpportunity);
      setNotice(
        "Opportunity submitted. It may require administrator approval before publication."
      );
      await loadDashboard();
    } catch (err) {
      setError(
        err.message || "Unable to submit this opportunity."
      );
    } finally {
      setSubmitting(false);
    }
  }

  if (!isLoaded || loading) {
    return (
      <main className="organization-dashboard">
        <p className="organization-muted">Loading organization dashboard...</p>
      </main>
    );
  }

  return (
    <main className="organization-dashboard">
      <header className="organization-header">
        <div>
          <p className="organization-eyebrow">LAUNCHPATH PARTNER PORTAL</p>
          <h1>Organization Dashboard</h1>
          <p className="organization-muted">
            Share opportunities with students and manage your submissions.
          </p>
        </div>
        <button
          type="button"
          className="organization-refresh"
          onClick={loadDashboard}
          disabled={loading}
        >
          Refresh
        </button>
      </header>

      {error && <div className="organization-alert error">{error}</div>}
      {notice && <div className="organization-alert success">{notice}</div>}

      {!organization ? (
        <section className="organization-panel">
          <h2>Register your organization</h2>
          <p className="organization-muted">
            Create your organization profile to begin submitting opportunities.
          </p>

          <form onSubmit={handleRegistration} className="organization-form">
            <label>
              Organization name
              <input
                name="name"
                value={organizationForm.name}
                onChange={updateOrganization}
                maxLength={180}
                required
              />
            </label>

            <label>
              Website
              <input
                name="website"
                type="url"
                value={organizationForm.website}
                onChange={updateOrganization}
                maxLength={500}
                placeholder="https://example.org"
              />
            </label>

            <label>
              Description
              <textarea
                name="description"
                value={organizationForm.description}
                onChange={updateOrganization}
                maxLength={2000}
                rows={4}
              />
            </label>

            <button type="submit" disabled={submitting}>
              {submitting ? "Registering..." : "Register organization"}
            </button>
          </form>
        </section>
      ) : (
        <>
          <section className="organization-panel organization-profile">
            <div>
              <p className="organization-eyebrow">YOUR ORGANIZATION</p>
              <h2>{organization.name}</h2>
              <p className="organization-muted">
                {organization.description || "No description provided."}
              </p>
              {organization.website && (
                <a
                  href={organization.website}
                  target="_blank"
                  rel="noreferrer"
                >
                  Visit website
                </a>
              )}
            </div>
            <div className="organization-stat">
              <strong>{opportunities.length}</strong>
              <span>Submissions</span>
            </div>
          </section>

          <section className="organization-panel">
            <h2>Submit an opportunity</h2>
            <p className="organization-muted">
              Submitted opportunities may be reviewed before appearing publicly.
            </p>

            <form
              onSubmit={handleOpportunitySubmission}
              className="organization-form organization-grid"
            >
              <label>
                Opportunity title
                <input
                  name="title"
                  value={opportunityForm.title}
                  onChange={updateOpportunity}
                  maxLength={180}
                  required
                />
              </label>

              <label>
                Field
                <input
                  name="field"
                  value={opportunityForm.field}
                  onChange={updateOpportunity}
                  placeholder="Software engineering, research..."
                  required
                />
              </label>

              <label>
                Opportunity type
                <select
                  name="opportunityType"
                  value={opportunityForm.opportunityType}
                  onChange={updateOpportunity}
                >
                  <option value="INTERNSHIP">Internship</option>
                  <option value="RESEARCH">Research</option>
                  <option value="FELLOWSHIP">Fellowship</option>
                  <option value="PROGRAM">Program</option>
                  <option value="OTHER">Other</option>
                </select>
              </label>

              <label>
                Work mode
                <select
                  name="workMode"
                  value={opportunityForm.workMode}
                  onChange={updateOpportunity}
                >
                  <option value="REMOTE">Remote</option>
                  <option value="HYBRID">Hybrid</option>
                  <option value="ON_SITE">On-site</option>
                  <option value="UNKNOWN">Not specified</option>
                </select>
              </label>

              <label>
                Application URL
                <input
                  name="applicationUrl"
                  type="url"
                  value={opportunityForm.applicationUrl}
                  onChange={updateOpportunity}
                  required
                />
              </label>

              <label>
                Application deadline
                <input
                  name="deadline"
                  type="date"
                  value={opportunityForm.deadline}
                  onChange={updateOpportunity}
                />
              </label>

              <label className="organization-full-width">
                Description
                <textarea
                  name="description"
                  value={opportunityForm.description}
                  onChange={updateOpportunity}
                  rows={5}
                  required
                />
              </label>

              <label className="organization-full-width">
                Source URL (optional)
                <input
                  name="sourceUrl"
                  type="url"
                  value={opportunityForm.sourceUrl}
                  onChange={updateOpportunity}
                />
              </label>

              <button type="submit" disabled={submitting}>
                {submitting ? "Submitting..." : "Submit opportunity"}
              </button>
            </form>
          </section>

          <section className="organization-panel">
            <h2>Your opportunity submissions</h2>

            {opportunities.length === 0 ? (
              <p className="organization-muted">
                You haven't submitted any opportunities yet.
              </p>
            ) : (
              <div className="organization-submissions">
                {opportunities.map((item) => (
                  <article
                    className="organization-submission"
                    key={item.id}
                  >
                    <div>
                      <h3>{item.title}</h3>
                      <p className="organization-muted">
                        {item.field || "Field not specified"} ·{" "}
                        {item.opportunityType || "Opportunity"}
                      </p>
                    </div>
                    <span className="organization-status">
                      {item.reviewStatus || "Submitted"}
                    </span>
                  </article>
                ))}
              </div>
            )}
          </section>
        </>
      )}
    </main>
  );
}
