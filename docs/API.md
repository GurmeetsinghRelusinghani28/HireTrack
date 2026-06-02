# HireTrack REST API

Base URL: `http://localhost:8080` (see `config.properties`)

All responses use:

```json
{
  "success": true,
  "data": { }
}
```

Errors:

```json
{
  "success": false,
  "message": "Description"
}
```

## Endpoints

### GET /api/jobs

List all job postings.

**200** — `data` is an array of jobs.

---

### GET /api/applications

List all applications (with applicant name and job title).

---

### GET /api/applications?status={status}

Filter by hiring status: `Applied`, `Screening`, `Interview`, `Offer`, `Rejected`.

Example: `/api/applications?status=Interview`

---

### POST /api/applications

Create a new application.

**Body:**

```json
{
  "applicantId": 1,
  "jobId": 2,
  "appliedDate": "2026-06-01"
}
```

`appliedDate` is optional (defaults to today).

**400** — validation errors (duplicate application, invalid ids).

---

### PUT /api/applications/{id}/status

Update hiring status and write audit log.

**Body:**

```json
{
  "status": "Interview",
  "notes": "Technical round scheduled"
}
```

**Allowed transitions:**

| From | To |
|------|-----|
| Applied | Screening, Rejected |
| Screening | Interview, Rejected |
| Interview | Offer, Rejected |
| Offer | (terminal) |
| Rejected | (terminal) |

---

### GET /api/applications/{id}/history

Returns `status_log` entries ordered by `changed_at`.
