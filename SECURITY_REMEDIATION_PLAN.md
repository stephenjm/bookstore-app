# SECURITY_REMEDIATION_PLAN

Last updated: 2026-02-07

## Purpose
This document captures a prioritized, actionable remediation plan for security issues discovered in the Bookstore project. It is intended to be executed incrementally via small PRs with verifiable smoke tests and CI gates.

## TL;DR
- Immediate: remove plaintext secrets from the repo and documentation, rotate any leaked credentials, add secret-scanning.
- Urgent: remove Docker socket access from CI (Jenkins), restrict and protect actuator/prometheus endpoints.
- Next: harden Spring Security (headers, CSRF where applicable, rate limiting), audit repositories for SQL injection risks, make containers non-root.
- Hardening & automation: add SCA (Snyk/Dependency-Check), container scanning (Trivy), semgrep/git-secrets to CI and enforce pre-merge gates.

---

## 1 — Prioritized Findings (summary)
1. Critical
   - Hardcoded/published credentials in repo/docs (`README.md`, compose files, `Jenkinsfile`, env-like files).
   - Jenkins/CI mounted host Docker socket (host compromise risk).
2. High
   - Exposed Actuator/Prometheus endpoints without authentication or network restrictions.
   - Example Basic Auth credentials present in docs and test env files.
3. Medium
   - Missing security headers, inconsistent CSRF policy, no rate limiting.
   - Possible SQL injection via native queries / string-built SQL.
   - No automated SCA/secret/container scans in CI.
   - Containers may run as root.
4. Low
   - Outdated dependencies risk.
   - Potential logging of secrets/PII.

OWASP mapping summary:
- Injection (A1) — native SQL, string concatenation.
- Broken Authentication (A2) — documented credentials in repo, Basic Auth usage.
- Sensitive Data Exposure (A3) — secrets in repo, logs.
- Security Misconfiguration (A5) — exposed actuators, docker socket, root containers.
- Vulnerable & Outdated Components (A6) — dependency issues.
- Insufficient Logging & Monitoring (A10) — lack of CI security checks/alerts.

---

## 2 — Files & areas to inspect / edit (primary targets)
- Documentation & configs: `README.md`, `docs/api-docs/V2_API_DOCUMENTATION.md`, `bruno-tests/environments/*.json`
- Docker/compose: `docker-compose.yml`, `docker-compose-dev.yml`, `docker-compose-monitoring.yml`, `Dockerfile`, `jenkins.Dockerfile`
- CI / Jenkins: `Jenkinsfile`, `JENKINS_SETUP.md`
- Spring Boot config: `src/main/resources/application-*.yml`, `config/*.yml`
- Security code: `src/main/java/.../security/SecurityConfig.java` (search for equivalent)
- Repositories: `src/main/java/**/repository/**/*.java`
- Logging/Audit: `src/main/resources/logback-spring.xml` / `log4j2-spring.xml`, `src/main/java/.../audit/*`
- Tests: `src/test`, `src/integrationTest` (Testcontainers)

Notes: exact package paths may vary — use code search to locate actual SecurityConfig, logback configs, and repositories.

---

## 3 — Concrete remediation actions & commands

Important: take a repository backup before any history-rewrite or destructive operation.

A. Backup & create working branch
```bash
cd /Users/stephenmudehwe/code/bookstore-app
cp -a . ../bookstore-app-backup-$(date +%Y%m%d%H%M%S)
git checkout -b fix/remove-hardcoded-secrets
```

B. Detect likely secrets quickly
```bash
# quick grep for obvious secret words
grep -nR --exclude-dir=.git -E "(password|passwd|secret|token|key|credential|username|AKIA|BEGIN PRIVATE KEY|DB_PASSWORD|adminpass|userpass)" . || true

# install and run git-secrets
brew install git-secrets || true
git secrets --install
git secrets --scan -r

# run semgrep quick policies
brew install semgrep || true
semgrep --config=p/ci . || true
```

C. Remove plaintext credentials from docs (non-destructive)
- Replace real credentials in `README.md` and docs with placeholders like `<ADMIN_USERNAME>` / `<ADMIN_PASSWORD>`.
- Add a `docs/setup-secrets.md` that explains how to provide secrets via environment variables, Docker secrets or your secrets manager.

Example edit (manual):
- Find:
  - `Credentials: admin/adminpass, user/userpass`
- Replace with:
  - `Credentials example (placeholders only): <ADMIN_USERNAME>/<ADMIN_PASSWORD> — do NOT commit real credentials.`

Commit:
```bash
git add README.md docs/api-docs/V2_API_DOCUMENTATION.md
git commit -m "docs(security): replace example credentials with placeholders; add secret handling guidance"
```

D. If secrets were committed and must be purged from history (coordinate and backup)
- Preferred: use `git-filter-repo`. This rewrites history — coordinate with the team.

Install & use (example — removes specified files from history):
```bash
python3 -m pip install --user git-filter-repo
# Example: remove README.md and docker-compose.yml history (adjust paths)
git fetch --all
git branch --show-current
git filter-repo --path README.md --path docker-compose.yml --invert-paths
# Validate then force-push (only after team coordination)
git remote set-url origin <REPO_URL_IF_NEED_TO_REWRITE_PUSH>
git push --force --all
git push --force --tags
```

Alternative: BFG (less flexible than filter-repo). If you cannot rewrite history, rotate leaked credentials immediately in systems (DB, Jenkins, Grafana, cloud keys).

E. Rotate any leaked credentials immediately
- For each exposed secret: rotate in the service (e.g., create new DB user, rotate Jenkins admin, rotate cloud keys). Update secrets in your secret manager or environment and restart affected services. Do not commit new secrets.

F. Remove Docker socket usage from CI (Jenkins)
- Search for socket references and replace with safer agent models:
```bash
grep -nR "docker.sock\|/var/run/docker.sock\|mount.*docker" || true
```
- Update `Jenkinsfile` / `jenkins.Dockerfile`:
  - Do NOT mount `/var/run/docker.sock`.
  - Use DIND with TLS or dedicated build agents (Kubernetes/ephermeral runners) or a remote Docker daemon.
- Move secrets to Jenkins Credentials store (use Credentials Binding plugin).

Checklist for Jenkins hardening (manual):
- In Jenkins UI: Manage Jenkins → Configure Global Security → enable security, use Role-Based Authorization Strategy.
- Disable anonymous, require TLS for controller and agent connections.
- Run Jenkins agents with least privilege (non-root user), and remove any privileged host mounts.

G. Restrict and protect Actuator / Prometheus
- Limit exposed endpoints in production config (example to add to `src/main/resources/application-prod.yml` or `config/application-prod.yml`):
```yaml
management:
  server:
    address: 127.0.0.1  # bind management to loopback or internal interface
    port: 8081
  endpoints:
    web:
      exposure:
        include: health,info
        exclude: prometheus,env,shutdown,beans
```
- If Prometheus must scrape metrics, ensure scrape job runs within secure network and uses TLS or authentication.
- Edit `docker-compose-monitoring.yml` to avoid binding actuator/prometheus to host 0.0.0.0.

H. Replace Basic Auth examples in docs & require TLS
- Update docs to use placeholders and instruct `https://` for production examples.
- In `SecurityConfig` ensure management and other sensitive endpoints require appropriate roles (admin) and production requires TLS (enforce redirect https).

I. Add security headers, CSRF policy and rate-limiting
- In Spring Security configuration (search for `SecurityConfig` or `HttpSecurity`), add headers:
  - Content-Security-Policy
  - X-Frame-Options: DENY
  - X-Content-Type-Options: nosniff
  - Referrer-Policy: no-referrer-when-downgrade (or stricter)
  - Strict-Transport-Security: max-age=31536000; includeSubDomains; preload
- CSRF:
  - If session-based web UI exists, enable CSRF.
  - If API is stateless with tokens, document that CSRF is not required but ensure cookies are not used for auth.
- Rate limiting:
  - Add a filter using Bucket4j or Spring Rate Limiter to throttle endpoints like `/login`, `/v2/orders`, `/v2/shopping-cart/items`.
- Add unit and integration tests to verify headers and rate limiting.

J. Audit repositories for possible SQL injection
- Search for patterns:
```bash
# Find native queries
grep -nR "@Query(.*nativeQuery" src/main/java || true

# Find usage of createNativeQuery
grep -nR "createNativeQuery" src/main/java || true

# Find concatenation that builds SQL strings
grep -nR "\\+ \".*SELECT\\|INSERT\\|UPDATE\\|DELETE\"" src/main/java || true
```
- For each match:
  - Replace with parameterized JPQL or Spring Data methods using `:param` bindings.
  - Add parameter validation with `@Validated` and `@Valid` on DTOs.

K. Make Docker images run non-root
- Update `Dockerfile` / `jenkins.Dockerfile`:
  - Create non-root user and switch `USER`.
  - Set proper file permissions during build.
Example snippet:
```dockerfile
FROM eclipse-temurin:17-jdk-jammy
# ...existing steps...
RUN addgroup --system appgroup && adduser --system --ingroup appgroup appuser
USER appuser
```
- Build and validate:
```bash
docker build -t bookstore-app:local .
docker run --rm bookstore-app:local id
```

L. Add SCA, secret scanning and image scanning to CI
- Tools recommended:
  - Secret scanning: `git-secrets`, `semgrep`
  - SCA: `Snyk` or `OWASP Dependency-Check` (Gradle plugin)
  - Container scanning: `Trivy`
- Local install (macOS zsh):
```bash
brew install git-secrets trivy semgrep || true
python3 -m pip install --user snyk || true
```
- Example CI snippets (to run early in pipeline):
```bash
# secret scan
git secrets --scan -r

# semgrep quick CI policies
semgrep --config=p/ci .

# dependency scan (Gradle)
./gradlew dependencyCheckAnalyze

# build image and scan
./gradlew bootJar
docker build -t bookstore-app:${GIT_SHA} .
trivy image --severity HIGH,CRITICAL -q bookstore-app:${GIT_SHA}
```
- Fail pipelines on secret detection or critical/high vulnerabilities by default.

M. Logging & audit: do not log secrets or PII
- Search for suspicious logging calls:
```bash
grep -R "password\\|token\\|ssn\\|creditCard\\|toString()" src/main/java || true
```
- Update logback/log4j configuration to:
  - Remove sensitive debug logging in prod.
  - Add masking of sensitive fields in audit logs (custom masking utility).
- Add tests to assert no sensitive tokens are emitted by loggers during sample flows.

N. Dev / Test dummy credential policy (recommended)

Purpose: provide a safe, repeatable developer experience for local testing while ensuring no sensitive or production credentials are committed to the repository.

Steps (minimum baseline):
1. Add a `.env.example` with non-sensitive example values and add `.env` to `.gitignore`. Developers copy `.env.example` → `.env` locally.
2. Replace any committed environment files used by test harnesses (e.g., `bruno-tests/environments/local.json`) with `*.example` variants and add the real file paths to `.gitignore`.
3. Update `DataInitializer` (or equivalent startup code) to prefer reading passwords from environment variables or Spring properties. Only allow an in-repo fallback in the `dev` profile, and document this clearly.
4. Update integration tests to either create test users programmatically at runtime (recommended) or read credentials from environment variables so CI can inject secrets securely.
5. Update `scripts/db-reset.sh` to read `.env` if present and to require `DB_PASSWORD` be set; fail fast with a helpful message if not set.

Rationale: these steps preserve developer convenience while preventing secrets from being tracked in source control, enable CI to inject real test credentials securely, and make it easier to rotate any leaked credentials.

---

## 4 — Incremental PR plan (small, verifiable changes)

PR-001 — docs: remove hardcoded secrets & add secret-scan
- Files: `README.md`, `docs/api-docs/V2_API_DOCUMENTATION.md`, `bruno-tests/environments/*.json`, `docs/setup-secrets.md`, add `git-secrets` instruction to CONTRIBUTING.md
- Tests/smoke:
  - `git secrets --scan -r` (should pass)
  - Start compose with `.env` (local only) verifying app starts.
- Est: 3–4 hours

PR-002 — CI/Jenkins hardening: remove docker.sock and credentialize
- Files: `Jenkinsfile`, `JENKINS_SETUP.md`, possibly `jenkins.Dockerfile`
- Tests/smoke:
  - Dry-run pipeline in isolated Jenkins
  - Validate no `/var/run/docker.sock` mount
- Est: 5–8 hours

PR-003 — restrict management endpoints & require auth
- Files: `src/main/resources/application-prod.yml`, `docker-compose-monitoring.yml`, update or add `ManagementSecurityConfig.java` / modify `SecurityConfig.java`
- Tests/smoke:
  - curl health (200) and env/shutdown (401/403)
- Est: 4–6 hours

PR-004 — security headers + CSRF + rate limiting (small scope)
- Files: `src/main/java/.../security/SecurityConfig.java`, add `RateLimitingFilter.java`, `build.gradle` (add Bucket4j)
- Tests:
  - unit test: response contains security headers
  - rate-limit test: repeated calls => HTTP 429
- Est: 8 hours

PR-005 — audit & fix SQL/native queries + add repository tests
- Files: `src/main/java/**/repository/**/*.java`, tests in `src/test/java/**`
- Tests:
  - integration tests using Testcontainers MySQL to assert parameter-binding
- Est: 10–14 hours

PR-006 — Dockerfile least-privilege + add Trivy in CI
- Files: `Dockerfile`, `jenkins.Dockerfile`, CI pipeline
- Tests:
  - build image & `id` check for non-root
  - `trivy image bookstore-app:pr-local` (no critical)
- Est: 3–4 hours

---

## 5 — Verification checklist (per PR)
- Unit tests: `./gradlew test`
- Integration tests: `./gradlew integrationTest` (Testcontainers)
- Secret-scan: `git secrets --scan -r`
- Semgrep scan: `semgrep --config=p/ci .`
- Trivy scan (images): `trivy image --severity HIGH,CRITICAL bookstore-app:${GIT_SHA}`
- Actuator access checks:
```bash
# after PR-003 changes:
docker compose up -d --build
curl -v http://localhost:8081/actuator/health   # expect 200
curl -v http://localhost:8081/actuator/env      # expect 401/403
```
- Jenkins check: ensure pipeline runs in test environment and no host docker socket mount exists.

---

## 6 — Rollback & coordination guidance
- Non-destructive PRs: revert via `git revert <merge-commit>` or revert PR in UI.
- History rewrite (git-filter-repo / BFG): destructive — do ONLY after team coordination. Keep backup copy created at start. If you must revert, restore backup rather than trying to undo a filter-repo rewrite.
- Credential rotation: rotate any secrets that were exposed in public repo history immediately (DB users, API keys, cloud IAM keys).

---

## 7 — Automation & CI enhancements (recommended)
- Add job: `secret-scan` (git-secrets + semgrep)
- Add job: `dependency-scan` (gradle dependency-check or snyk)
- Add job: `image-scan` (trivy)
- Add policy: fail PR for secret detection or critical vuln; allow manual override with documented whitelist and security review.
- Add Dependabot/renovate to auto-raise dependency update PRs.

Example GitHub Actions step (secret-scan):
```yaml
jobs:
  secret-scan:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Install Semgrep
        run: sudo snap install semgrep --classic || pip install semgrep
      - name: Run semgrep
        run: semgrep --config=p/ci
      - name: Install git-secrets
        run: |
          sudo apt-get update && sudo apt-get install -y git-secrets || true
      - name: Run git-secrets
        run: git secrets --scan -r
```

---

## 8 — Quick references
- git-filter-repo: https://github.com/newren/git-filter-repo
- BFG Repo-Cleaner: https://rtyley.github.io/bfg-repo-cleaner/
- Trivy: https://github.com/aquasecurity/trivy
- Snyk: https://snyk.io/
- semgrep: https://semgrep.dev/
- git-secrets: https://github.com/awslabs/git-secrets
- OWASP Top Ten: https://owasp.org/www-project-top-ten/

---

## 9 — Assumptions & notes
- Some file paths in this plan are best-guess patterns — search the repo for actual filenames before applying code edits:
```bash
grep -nR "class .*SecurityConfig\\|@EnableWebSecurity\\|logback" src || true
```
- If a secret appears to have been pushed to a publicly accessible remote, rotate it immediately — do not rely solely on history rewrite.
- Prioritize small, reversible PRs. Start with docs/CI non-breaking changes, then progress to app config and code changes.

---

End of plan.

