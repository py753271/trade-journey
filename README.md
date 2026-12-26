# Trade Journey | Trading Journal & AI Mentor

Trade Journey is a free, open-source, offline-first **trade journal and trading journal app** for forex, gold and other commodities, crypto, and indices. Log trades, analyze performance, track trading psychology and rule adherence, and review chart screenshots on your own device.

[Open web app](https://trade-journey-trading-journal-web.vercel.app) · [Download for Android or Windows](https://github.com/py753271/trade-journey-trading-journal/releases/tag/v1.7) · [QA and security test report](docs/QA-v1.7.md) · [MIT license](LICENSE)

## Screenshots

These views show a synthetic example trade, not personal trading data.

### Dashboard
![Dashboard with a synthetic sample trade](docs/trade-journey-dashboard.png)

### Review
![Review with a synthetic sample trade](docs/trade-journey-review.png)

## Features

- **Trade logging:** enter positions, trading sessions, outcomes, screenshots and lessons.
- **Offline screenshot OCR:** extracts supported TradingView chart details using a bundled Tesseract model; review extracted fields before saving.
- **Trading analytics:** win/loss, rule adherence, true averages and performance by instrument; review saved trades and identify patterns.
- **AI trading mentor:** optional OpenRouter integration for journal review, independent questions, practical improvement advice and contextual official news.
- **Local-first privacy:** local journal storage, encrypted native API keys, backup/import and export. No account required; online AI is optional.
- **Cross-platform:** Android APK, portable Windows x64 desktop app and responsive browser/PWA source.

## Technology

Vanilla JavaScript, HTML/CSS, IndexedDB, Tesseract.js, Android (Java), Electron, optional OpenRouter API, and automated regression/security tests.

**This source distribution is clean.** No personal trades, screenshots, backups, accounts, API keys or signing keys are included. Each fresh installation has an empty trade list and empty custom rules; generic editable educational notes are included. Do not distribute your exported journal backups or your application-data folder.

## Run on your device

- **Windows x64:** extract the Trade Journey Windows release ZIP and open `Trade Journey.exe` in the extracted folder. Keep all files together. Trade Journey keeps the existing Community edition data directory for update compatibility; separate from the old Personal edition. The executable is an unsigned portable Electron application; do not disable Windows security. Review and verify the package before running.
- **Android 6+:** install the separately signed Community APK. It has a distinct package ID and does not replace the Personal APK. Allow installation only from a trusted release source. Do not uninstall an existing journal until you have a backup.
- **Other devices (iPhone/iPad, macOS, Linux, ChromeOS, Windows/Android browsers):** serve the `web/` directory from an HTTPS static host. Visit the URL on a modern browser, then add/install it to the home screen where supported. The first successful load caches the app shell for offline use. File:// opening is not supported. Browser installation and download behaviors vary by OS/browser.
- **Local browser:** run `npm start` with Node 20+ and open `http://127.0.0.1:8080`. The optional server hosts the static files and only relays allowlisted public central-bank feeds; it does not receive or store journal data or OpenRouter keys.

### Sharing and privacy

Ask AI sends your question, selected journal summary and opted-in notes to OpenRouter on click, as disclosed inline. Follow-up includes recent conversation. Generate Review and online screenshot analysis retain explicit confirmation. Free-model performance varies; the app handles plain answers and bounded timeouts.

Share **only the release APK, Windows ZIP, or public web URL**. Never send a backup unless you intentionally want to reveal the records in it. Every recipient enters their own OpenRouter key and keeps their own local journal. There is no account, telemetry or cross-device cloud sync; use Backup Export/Import manually to move data between devices. Browser storage can be cleared by the browser; keep backups. Native keys use Android Keystore AES-GCM or Windows OS encryption. Web keys remain only in current-page memory; re-enter after a reload. Do not use the web key on untrusted hosting.

The AI mentor requests explicit consent before sharing selected journal summaries, questions, and optional note text. No paid fallback, live trading actions, or arbitrary AI-generated external assets. Visuals are locally rendered, with color only for meaningful candlesticks and win/loss or checklist differences. The mentor's guidance is educational, not a profitability guarantee. Official news is limited to central-bank feeds and does not establish actual index moves. Static hosting without the optional server cannot retrieve those feeds because the sources do not allow cross-origin browser requests; the app offers official source links instead. Native builds support direct official-feed requests.

## Build

- Web: `python3 scripts/build-web.py` (generates `web/` from shared assets).
- Android: use `scripts/build-android.sh` with JDK 17, Android platform 35, build-tools 35, ECJ 3.39.0 and a signing keystore that remains outside the repository. See the script's usage.
- Windows: `scripts/build-windows.sh` packages the shared assets into a pinned Electron 45.8.2 Windows-x64 distribution. Download Electron from the official release and verify the release checksum before packaging. For development copy `assets` into `windows/assets` and run `npm install && npm start` inside `windows`.
- `npm test` runs focused free-only request and news-route guard tests. For browser QA, install Playwright as a development-only dependency and run `node tests/browser-smoke.cjs 1366 768 full` (uses synthetic records and a mocked API). See `docs/QA.md`.

This repository holds the v1.7 application source. Download verified release binaries from [GitHub Releases](https://github.com/py753271/trade-journey-trading-journal/releases/tag/v1.7). Host `web/` using an HTTPS static host if desired.

## Software licensing

Original Trade Journey code and documentation are available under the [MIT License](LICENSE). Copyright (c) 2026 Pradeep Yadav (py753271). Third-party components retain their respective licenses and copyright notices; see the notices bundled with Tesseract and its English OCR assets, as well as the Electron/Chromium notices in `docs/`. The MIT license does not supersede those third-party licenses.
