import "./AdminModerationDashboard.css";
import AdminOrganizationModeration from "./AdminOrganizationModeration";
import AdminOpportunityModeration from "./AdminOpportunityModeration";

export default function AdminModerationDashboard() {
  return (
    <main className="admin-moderation-dashboard">
      <header>
        <h1>Admin Moderation</h1>
        <p>Review organization registrations and submitted opportunities.</p>
      </header>

      <section aria-labelledby="organization-moderation-heading">
        <h2 id="organization-moderation-heading">Organization Verification</h2>
        <AdminOrganizationModeration />
      </section>

      <section aria-labelledby="opportunity-moderation-heading">
        <h2 id="opportunity-moderation-heading">Opportunity Review</h2>
        <AdminOpportunityModeration />
      </section>
    </main>
  );
}
