# Phase 17: Student Eligibility and Listing Quality

## Goal

Make LaunchPath more useful to early-career students by showing eligibility
requirements clearly, supporting class-year and major filters, and distinguishing
verified information from information that has not been confirmed.

## Eligibility fields

Each opportunity can include:

- `eligibleClassYears`: eligible student class years.
- `eligibleMajors`: eligible majors.
- `minimumGpa`: optional minimum GPA.
- `eligibilityStatus`: `VERIFIED`, `UNKNOWN`, or `UNVERIFIED`.
- `lastVerifiedDate`: date eligibility information was last checked.
- `sourceUrl`: official source used to verify the listing.

## Eligibility status meanings

| Status | Meaning |
|---|---|
| VERIFIED | Eligibility information has been checked against a source. |
| UNKNOWN | Eligibility information is not currently known. |
| UNVERIFIED | Eligibility information exists but has not been confirmed. |

Unknown or unverified eligibility must not be presented as confirmed eligibility.

## Public opportunity filtering

The opportunity listing endpoint supports these additional query parameters:

- `classYear`: filter by eligible class year.
- `major`: filter by eligible major.

Existing search, opportunity type, work mode, availability status, sorting,
and pagination behavior remain supported.

Example:

`GET /api/v1/opportunities?classYear=FRESHMAN&major=Computer%20Science`

Class-year values should use the values expected by the application, such as
`FRESHMAN`, `SOPHOMORE`, `JUNIOR`, and `SENIOR`.

Major filtering uses the stored major value. Administrators should use
consistent major names when entering listings.

## Listing quality

- Application and source URLs must use HTTP or HTTPS.
- Expired application deadlines are visibly flagged in the frontend.
- The frontend displays eligibility status and available eligibility details.
- Official source and application links are displayed when provided.
- An expired deadline warning does not automatically change the database
  availability status.

## Data entry policy

LaunchPath does not automatically scrape or invent opportunities in this phase.

Listings should be entered and reviewed manually. Administrators should use
official employer or institution sources whenever possible.

If eligibility cannot be confirmed, use `UNKNOWN` or `UNVERIFIED` rather
than marking the listing `VERIFIED`.

## Out of scope

Phase 17 does not implement:

- Automated web scraping or ingestion.
- Automated eligibility matching.
- Student accounts or saved opportunities.
- Recommendation algorithms.
- Persistent administrator account management.

## Verification checklist

- [ ] Existing backend tests pass.
- [ ] Eligibility model tests pass.
- [ ] Backend class-year and major filters work.
- [ ] Frontend lint passes.
- [ ] Frontend production build succeeds.
- [ ] Existing search, sorting, and pagination still work.
- [ ] Eligibility details and source links display correctly.
- [ ] Documentation is reviewed.
