# PR.SOCIAL Auto Tasker Pro backend

This small Node.js service keeps the PR.SOCIAL API token on the server. The Android app must call this service; it must never receive the PR.SOCIAL token.

## Deploy

1. Create a private HTTPS web service from this GitHub repository on a Node hosting provider such as Render.
2. Use the included `render.yaml` blueprint, or configure root directory `backend`, build command `npm install`, start command `npm start`.
3. Add `PR_SOCIAL_API_TOKEN` in the hosting dashboard using a newly generated `prsa_` token.\n4. Add a long random `APP_ACCESS_KEY` environment variable in the hosting dashboard. Enter this same key in the app. Never commit either secret to GitHub.
5. After deployment, test `https://YOUR-SERVICE/health` and `https://YOUR-SERVICE/api/dashboard`.

## Current dashboard data

`GET /api/dashboard` requires the `X-App-Key` header and fetches documented read-only PR.SOCIAL endpoints: `/health`, `/services`, and `/accounts`. Service objects include the documented `service_id`, `name`, `platform`, `action`, `reward`, `available`, and `delay` fields where returned by PR.SOCIAL.

The service does not claim tasks, submit reports, or perform engagement actions. Task claiming and reporting require a separate explicit user action and the exact documented request parameters.

## Security notes

- Keep this repository private if possible.
- Use only a fresh, unexposed API token; revoke any token previously pasted into chat.
- The token is added to upstream requests server-side and is never returned to the app.
- HTTPS only; responses are not cached; a basic per-IP rate limit is enabled.\n- Dashboard access is gated by a separate app access key (`APP_ACCESS_KEY`) and compared in constant time.
