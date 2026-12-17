# Security Policy

## Project status

ASRA is an experimental project under active design and development. It is not production-ready. Do not rely on it for safety-critical decisions or use it as a substitute for attentive driving.

## Reporting a vulnerability

Please do not disclose security vulnerabilities in public issues, discussions, pull requests, screenshots, or social posts.

If GitHub's private vulnerability reporting is enabled for this repository, use the repository's **Security → Advisories → Report a vulnerability** flow. If that option is unavailable, contact the repository maintainer privately through GitHub before sharing technical details.

Include:
- A concise description of the affected component and impact.
- The affected commit, version, or file path.
- Reproduction steps that do not expose real credentials or personal data.
- Any suggested mitigation, if known.

Please allow the maintainer reasonable time to investigate and prepare a fix before public disclosure.

## Secrets and sensitive data

Never commit:
- API keys, access tokens, passwords, cookies, or private keys.
- Cloud credentials, service-account files, signing certificates, or provisioning profiles.
- Production endpoints or configuration that grants access to private systems.
- Real user, driver, location, device, or account data.

If a credential has been exposed, revoke or rotate it immediately. Removing it from the latest commit is not sufficient if it remains in Git history, forks, caches, or release artifacts.

## Scope and limitations

This policy does not promise a response time or a security-service-level agreement. ASRA is experimental; all security reports are reviewed on a best-effort basis.
