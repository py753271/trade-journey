# Trade Journey v1.7 – full QA
Date: 25 December 2026. Baseline v1.6; v1.7 fixes a reproducible AI-response edge case only.

## Essential fix
A free provider can return a valid advice-only or patterns-only JSON response without a summary. v1.6 rejected that useful response. v1.7 accepts safe substantive advice/patterns without inventing a summary; empty or tool-call envelopes remain rejected. No layout, OCR, storage, API connection, encryption, consent, export or navigation behavior changed.

## Responsive/UI/functional checks
- Chromium: 9 viewport sizes (320×640, 390×844, 430×932, 768×1024, 1024×768, 1366×768, 1920×1080, 2560×1440, 3840×2160). Navigation, fixed bottom bar, absence of horizontal overflow, fresh empty profile, rule save, offline reload, scrolling and trade detail all passed. Full synthetic OCR and API mock on phone/tablet/laptop widths passed. Final v1.7 phone full regression passed.
- 23 end-to-end functionality checks: rule add/edit/delete, Notes edit/persistence, automatic date, conditional timeframe, two real supplied chart uploads (offline, all six expected readable Entry/SL/Target values and instrument, direction, timeframe exact; actual exit/R not invented), unrelated image abstention, synthetic manual entries, list/grid/detail/edit, averages, AI review/consent, filter, ZIP export, backup restore and invalid backup rejection, historical checklists, cancel/delete. Test entries were isolated synthetic, not user performance. ZIP CRC passed.
- AI review retested with 30 synthetic trades: Gold 7/3, USTEC 5/5, EURUSD 4/6; separate checklist completion; no R displayed in requested AI graph; structured advice, plain-text local fallback and advice-only response passed; six widths from 320 to 1920. Offline Review and its existing R calculations unchanged.
- WebKit: 26 navigation/layout/persistence checks across five viewport sizes passed. Firefox installation succeeded but headless launch failed at host RenderCompositorSWGL before the app ran; Firefox is not verified. Browser engine checks are not physical iOS/browser/device tests.

## Performance
- Browser startup in 9-width test: 305–915 ms; final phone 571 ms. 100-record plain list scrolling p95 frame interval 16.7–33.4 ms.
- Controlled 100 distinct synthetic chart screenshots (2.88 MB data URI total): phone/tablet/laptop/desktop first rendered frame 118/90/199/121 ms; scroll p95 frame intervals 33.3/33.3/16.8/16.7 ms; grid 1/2/4/5 columns; detail opened all four. Earlier first pass had 810 ms phone first frame; isolated rerun 118 ms. Not a guarantee of real-device FPS or response latency.
- Mock API error statuses 401, 402, 403, 404, 408, 429 and 503 recovered; no paid model fallback. A deliberately stalled mock provider timed out at 38.163 seconds, spinner cleared and retry recovered. Mentor UI phone and laptop each passed 12 mock requests including plain text, JSON, optional visuals, quick empty retry, truncation, injection rejection and no repeated Ask consent popup.

## Security
- 27 mentor regression checks after fix, 41 Windows and 41 Android JVM request-validation cases, free-only price cap, model/role allowlist, no tool calls, fixed news destinations, blocked remote images/redirects, body limits; mock API, backup and prompt injection checks passed.
- Registry npm audit on resolved pinned Windows dependency graph: 13 dependencies, zero listed advisories; does not establish absence of unknown vulnerabilities. API keys not sent in body or backup, no user data/credentials shipped. Notes optional; Generate Review still requires informed consent.
- Android original signing certificate verified, versionCode 8/versionName 1.7, alignment passed. Windows portable ZIP, web ZIP and source ZIP CRC passed. All application assets match source; Windows executable is unsigned as before. Existing package identity and data paths preserved.

## Not verified
Physical Samsung phone/tablet, live OpenRouter key/provider accuracy, real native Windows v1.7 runtime and Firefox due to host graphics failure. No claim of universal compatibility, bug-free software, real-device smoothness, or live response accuracy. No personal journal modified or sent outside the test.
eaa55853e9d94060c4f9dac5f34ef339fb049437c10555a9a44aaf77f21cc776  Trade-Journey-v1.7.apk
cd49bf9cae8f9df8a4220b223aee7e27e368d2df85659baf6dce65b3546b69d0  Trade-Journey-Windows-v1.7-x64.zip
84e96c07d88f4f4414a4b9e1bcaed98ebff5213bab4faea4c79b9cf8d1bb81d9  Trade-Journey-Web-v1.7.zip
d89a4d7a95c6cc2c524bb621ec9b62e4ccda063b3254c4a5ee2a6b5c327cb81d  Trade-Journey-Source-v1.7.zip
