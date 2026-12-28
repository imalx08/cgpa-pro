# Database backup and restore

## Local PostgreSQL
```bash
# Backup (compressed custom format)
pg_dump -U postgres -Fc cgpa > cgpa-$(date +%F).dump

# Restore into a fresh database
createdb -U postgres cgpa_restore
pg_restore -U postgres -d cgpa_restore --clean --if-exists cgpa-2026-12-27.dump
```
Plain SQL also works: `pg_dump -U postgres cgpa > backup.sql` and `psql -U postgres -d cgpa_restore -f backup.sql`.

To use the restored copy, start the backend with `DB_NAME=cgpa_restore`.

## Hosted database (Render)
Copy the **External Database URL** from the Render dashboard, then:
```bash
pg_dump "<external-url>" -Fc --no-owner > render-$(date +%F).dump
pg_restore --no-owner -d "<target-url>" --clean --if-exists render-2026-12-27.dump
```
Check your plan's own backup options and retention, and keep an off-site copy of important dumps. Run the backup on a schedule (cron or a GitHub Actions workflow with the URL stored as a secret).

## App-level backup
Reports, then **Backup (JSON)** saves your semesters, and **Restore backup** adds them back to an account. This does not include your password or backlogs.
