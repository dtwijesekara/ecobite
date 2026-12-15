# EcoBite frontend
Plain HTML, CSS and JavaScript, no npm dependencies. Start the backend and Gateway, then from this folder run `python -m http.server 3000 --bind 127.0.0.1` (Windows `py` also works). Open http://localhost:3000. Do not open index.html as file://. API base is in app.js. Run on the same computer as the backend. Admin key is held only in the password input, not persisted. Select partner by ID is a demo workflow, not authentication. Claim history/cancellation and partial quantities are intentionally absent. The backend remains authoritative; do not expose these services to the internet. JavaScript syntax has been checked

PUID-27106067
