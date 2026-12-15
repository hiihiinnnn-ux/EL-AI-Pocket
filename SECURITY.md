# Security

Never commit credentials, signing material, cookies, user conversations or production database configuration. Report security issues privately to the maintainer; do not publish account data in public issues.

Native chat must use a dedicated, reviewed, server-authorized mobile session contract with short-lived scoped credentials, system-browser OAuth/PKCE where supported, Keychain/Keystore-backed storage, server-side ownership, quotas, cancellation and redacted logs. Do not reuse partner credentials, spoof Origin, embed web cookies or bypass HyperOS restrictions. No root or privileged access is requested in M0.

The health check accesses only the canonical public health endpoint and never sends user data. Display discovery does not mirror private content.
