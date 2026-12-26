# Release preparation QA — Community 1.0

## Verified in the cloud

- Android package `org.tradejournal.community` (version code 1), signed with a separate Community release key; signing certificate and ZIP alignment verified. Windows uses a separate OS data directory. Browser database and UI preference names are also separate.
- Fresh browser profiles contain zero trades and zero custom rules. Only generic educational note defaults exist. Source scan and archive inspection found no personal account identifiers, screenshots, backup files, private keys, API keys, or journal database files. The few bundled PNGs are the app icons.
- Seven Chromium viewport runs: 320×700, 390×844, 768×1024, 1280×800, 1366×768, 1920×1080 and 3840×1600. Tabs, fixed navigation, bounds, rule save/reload, 100-row bounded scroll and trade open passed. Test records existed only in isolated test browsers, never release assets.
- Browser app shell installed in service-worker cache, opened offline, preserved a saved test rule, and recognized a synthetic offline OCR image (`Entry 123.45`). Browser API key was cleared on reload and absent from exported backup and local state. A simulated free-model answer rendered a locally generated red/green candlestick illustration. Paid model and malicious prompt requests were blocked.
- Scroll frame p95 in isolated retests was approximately 16.7–16.8 ms at 1280/1920 pixels, with one 33 ms run and a desktop outlier under simultaneous build/download load. This is a cloud browser benchmark, not a physical-device guarantee.
- Official OpenRouter CORS preflight worked; public Fed/ECB/BoE endpoints responded, but do not expose browser CORS access, hence the static-web official source fallback. Optional same-origin host and native code use only fixed public news destinations. Native free-only validation and news security tests passed, including invalid inputs, redirects and response-size restrictions.
- WebKit (Safari-engine) smoke: 25 viewport/navigation checks passed and the cached app reopened with the server shut down, retaining the local test rule. Playwright’s artificial offline-mode navigation raised an internal WebKit error; server shutdown was used for the independent offline retest. Physical Safari/iOS remains unverified.
- APK signature and archive CRCs verified; Windows and web ZIP contents inspected. Native encrypted key mechanisms and existing journal features retained.

## Still requires physical/live validation

- Actual Android, Windows, iOS/iPadOS or macOS hardware performance and installation, native Windows SmartScreen reputation (unsigned), physical touch/keyboard behavior, and a real OpenRouter key are not claimed as verified. The standalone web version works after HTTPS hosting/first load; GitHub Pages is not deployed yet. No public Git repository has been created or modified.
- Project license selection remains with the owner. The private release signing recovery is deliberately not included in this source tree.

## Community 1.1 — mentor caption polish

Removed the static mentor scope/free-model/conversation subtitle and duplicate visual footer captions. Sample charts retain one compact Example title, and substantive uncertainty remains visible when the model provides it. This is a presentation-only patch; native encryption, request policies, OCR, local storage and other screens are unchanged. Phone (390×844) and laptop (1366×768) focused browser regression tests passed, including empty first run, consented mocked API, color illustration, no repeated disclaimer, local rule/backup, offline reload/OCR, and 100-row scroll. APK remains signed with the same Community certificate and a higher version code. Package CRCs checked.
