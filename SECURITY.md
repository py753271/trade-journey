# Security and privacy

Report vulnerabilities privately to the project maintainer using the repository's security reporting channel once published. Do not post keys or journal backups in issues or pull requests.

- Trade records and screenshots stay in local storage unless explicitly exported by their owner.
- Optional online analysis transfers only after consent. API keys authenticate with OpenRouter; they are not added to AI prompts or journal exports.
- Strict CSP, origin restrictions, native IPC allowlists, bounded requests, fixed news endpoints and strict response schemas guard the app. These reduce risk, but cannot guarantee immunity against all attacks.
- Browser keys are transient and are not stored on disk. The optional web host relays public news only and has no endpoint for private data.
- No trade execution, arbitrary tools or paid fallback. Do not trust speculative AI outputs as market facts.
