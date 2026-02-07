# Contributing

Thanks for contributing! Quick security guidelines for contributors:

- Never commit secrets (passwords, API keys, certificates) to the repository.
- Use `.env.example` or `*.example` files to provide placeholder configuration values.
- For local development, copy `.env.example` to `.env` and keep `.env` in `.gitignore`.
- Run local secret/static scans before opening a PR:

```bash
# Semgrep (install via pip or homebrew)
semgrep --config=p/ci .

# git-secrets
# install: see https://github.com/awslabs/git-secrets
git-secrets --scan -r
```

- Add unit/integration tests for any security-related change (validation, auth)
- PRs modifying CI must include passing CI checks (secret-scan, build, tests)

