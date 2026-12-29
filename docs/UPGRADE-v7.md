# Upgrade notes (v7)

## Credit rules and recalculation
- Profile has two new settings: **Count failed subjects' credits in CGPA** (default on) and **Pass mark** (minimum grade points, default 1).
  With the first one off, subjects below the pass mark are left out of SGPA, CGPA and the dashboard. `POST /api/v1/analyze` accepts the optional fields `countFailed` and `passGp`.
- `POST /api/v1/semesters/recalculate` re-reads every grade letter against the current grading system and refreshes the stored grade points. Grades that are not in the new system are reported, not changed.

## Backlogs linked to subjects
- A backlog can reference the failed subject (`subjectId`). `GET /api/v1/subjects` now returns each subject's `id`.
- `POST /api/v1/backlogs/{id}/clear` with `{"grade":"A"}` applies your backlog rule to the saved semesters:
  - **replace**: the failed subject's grade is overwritten.
  - **both**: a retake ("Subject (attempt 2)") is added to the latest semester (or `semesterId` if given).
- Database: `V2__credit_rules_backlog_link.sql` adds three columns. It runs automatically.

## Housekeeping
Expired refresh tokens are deleted daily (03:30 server time). The in-memory rate limiter drops idle entries.

## Frontend
- Light and dark theme (button at the bottom of the sidebar; remembers your choice, starts from your system setting).
- **Grade combos** page: manual what-if grades plus a search for the easiest grade mix that reaches a target.
- 27 frontend tests (calculator, semesters, profile, backlogs, predictor maths, login, token refresh).

## Coming in v8
httpOnly cookie tokens (needs a same-site proxy on Vercel), shareable read-only link, forgot-password email.
