# ReVive Frontend

A lightweight, responsive HTML/CSS/JavaScript frontend for the ReVive Spring Boot backend.

## Included
- Responsive discovery feed with search, category and Available/Needed filters
- Register/login using the backend JWT API
- Create listings with an optional image upload and view listing details
- Send item requests
- My items and sent/received request views
- Mobile bottom navigation and PWA shell caching

## Recommended: serve from Spring Boot (same origin)

1. Open the `ReVive_Backend` project.
2. Copy the contents of this folder (`index.html`, `style.css`, `app.js`, `manifest.webmanifest`, `sw.js`) into:
   `ReVive_Backend/src/main/resources/static/`
3. Run the backend with MySQL configured.
4. Open `http://localhost:8080`.

Serving from the backend avoids local CORS configuration and gives the simplest deployment setup.

## Separate frontend preview (optional)

You can open this folder in VS Code and run it with Live Server at `http://127.0.0.1:5500`. The frontend then needs the backend CORS allowlist to include that exact origin. In `application.properties`, update:

`app.cors.allowed-origins=${CORS_ALLOWED_ORIGINS:http://localhost:8080,http://127.0.0.1:8080,http://127.0.0.1:5500,http://localhost:5500}`

Restart Spring Boot after changing it.

## API connection

By default `API_BASE` is an empty string, so the frontend expects the backend and frontend to share the same origin. For a separate hosted frontend, set `window.REVIVE_API_BASE` before `app.js` to the backend base URL and configure the backend CORS allowlist for that frontend origin.

## Important notes

- This frontend uses the exact API routes and DTO field names from the supplied ReVive backend.
- Optional image upload is wired to the backend upload endpoint. The backend must serve its `/uploads/**` files for uploaded photos to display; that static resource mapping may need to be added to the backend before relying on image URLs.
- AI reuse suggestions and maps are intentionally not shown as fake/demo features. They can be integrated after a real API/provider is configured.
- The service worker caches the app shell only. Listing data and account actions still require an internet connection.
- This is an MVP frontend; test all flows locally before public deployment. Do not publish secrets or use a development JWT secret in production.
