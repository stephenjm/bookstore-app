# Versioning Strategy

This document describes the automated semantic versioning system used in this project.

## Overview

This project uses **Semantic Versioning 2.0.0** (SemVer) with an automated version bumping system based on conventional commits. Version numbers follow the format: `MAJOR.MINOR.PATCH`

- **MAJOR**: Incremented for breaking changes
- **MINOR**: Incremented for new features (backward compatible)
- **PATCH**: Incremented for bug fixes (backward compatible)

## Conventional Commit Format

All pull request titles must follow the [Conventional Commits](https://www.conventionalcommits.org/) specification.

### Format

```
<type>(<scope>): <description>

[optional body]

[optional footer(s)]
```

### Required PR Title Format

Your PR title must start with one of these types:

- `feat:` - A new feature (bumps MINOR version)
- `fix:` - A bug fix (bumps PATCH version)
- `docs:` - Documentation changes only (bumps PATCH version)
- `style:` - Code style changes (formatting, etc.) (bumps PATCH version)
- `refactor:` - Code refactoring (bumps PATCH version)
- `perf:` - Performance improvements (bumps PATCH version)
- `test:` - Adding or updating tests (bumps PATCH version)
- `build:` - Build system or dependency changes (bumps PATCH version)
- `ci:` - CI/CD pipeline changes (bumps PATCH version)
- `chore:` - Other changes that don't modify src or test files (bumps PATCH version)

### Breaking Changes

For breaking changes that should bump the MAJOR version, include `BREAKING CHANGE:` in the commit body or footer, or append `!` after the type:

```
feat!: redesign authentication API

BREAKING CHANGE: The /auth endpoint now requires a different request format
```

### Legacy Format Support

For backward compatibility, we also recognize:

- `FEATURE-` prefix → bumps MINOR version
- `BUGFIX-` prefix → bumps PATCH version

## Examples

### Good PR Titles

✅ `feat: add user authentication endpoint`
✅ `fix: resolve null pointer exception in order service`
✅ `docs: update API documentation for v2 endpoints`
✅ `feat(auth): implement JWT token refresh mechanism`
✅ `fix(inventory): prevent negative stock values`
✅ `feat!: redesign shopping cart API`
✅ `FEATURE-123: add advanced search functionality`
✅ `BUGFIX-456: fix memory leak in cache layer`

### Bad PR Titles

❌ `Add new feature` (missing type prefix)
❌ `Updated code` (too vague, missing type)
❌ `bug fix for login` (lowercase 'fix', not 'bug')
❌ `Fix: login issue` (capitalized type - should be lowercase)

## How the Automated System Works

### On Pull Request

When you open a PR, the **PR Validation** workflow checks:

1. PR title follows conventional commit format
2. Provides helpful error messages if format is incorrect
3. Blocks merging until title is corrected

### On Merge to Main

When a PR is merged to the `main` branch, the **Version Bump** workflow:

1. Analyzes all commit messages since the last version tag
2. Calculates the new version based on commit types:
   - If any commit contains `BREAKING CHANGE:` or type with `!` → MAJOR bump
   - Else if any commit has `feat:` or `FEATURE-` → MINOR bump
   - Else if any commit has `fix:`, `BUGFIX-`, or other types → PATCH bump
3. Updates the version in `build.gradle` (line 10)
4. Creates an annotated Git tag (e.g., `v0.2.0`)
5. Commits the version change back to `main`

### Version Tags

- Format: `v{MAJOR}.{MINOR}.{PATCH}` (e.g., `v0.2.0`, `v1.0.0`)
- Tags are annotated with a summary of changes
- Tags trigger the build and can be used for releases

## Manual Override Procedures

### If You Need to Manually Set a Version

In rare cases, you may need to manually override the version:

1. **Update `build.gradle`:**
   ```gradle
   version = 'X.Y.Z'
   ```

2. **Create a Git tag:**
   ```bash
   git tag -a vX.Y.Z -m "Manual version bump to X.Y.Z"
   git push origin vX.Y.Z
   ```

3. **Commit the change:**
   ```bash
   git add build.gradle
   git commit -m "chore: manual version bump to X.Y.Z"
   git push origin main
   ```

### If a Workflow Fails

If the version bump workflow fails:

1. Check the workflow logs in GitHub Actions
2. Common issues:
   - Git conflicts (pull latest changes)
   - Invalid commit message format
   - Permissions issues (ensure workflow has write access)
3. Fix the issue and re-run the workflow, or apply the version bump manually

## Version Bump Examples

### Example 1: Feature Addition

**Commits since last tag (v0.1.0):**
- `feat: add shopping cart functionality`
- `docs: update cart API documentation`
- `test: add cart integration tests`

**Result:** Version bumps to `v0.2.0` (MINOR bump due to `feat:`)

### Example 2: Bug Fix

**Commits since last tag (v0.2.0):**
- `fix: resolve inventory sync issue`
- `test: add inventory sync test`

**Result:** Version bumps to `v0.2.1` (PATCH bump due to `fix:`)

### Example 3: Breaking Change

**Commits since last tag (v0.2.1):**
```
feat!: redesign authentication API

BREAKING CHANGE: Authentication endpoints now use JWT tokens instead of
session cookies. Clients must update their authentication logic.
```

**Result:** Version bumps to `v1.0.0` (MAJOR bump due to `!` and `BREAKING CHANGE:`)

### Example 4: Multiple Features

**Commits since last tag (v1.0.0):**
- `feat: add order cancellation`
- `feat: add order history endpoint`
- `fix: correct order status validation`
- `docs: update order API docs`

**Result:** Version bumps to `v1.1.0` (MINOR bump - highest priority change is `feat:`)

## Checking Current Version

To check the current version:

```bash
# View version in build.gradle
grep "^version = " build.gradle

# View latest Git tag
git describe --tags --abbrev=0

# View all tags
git tag -l
```

## Best Practices

1. **Write clear PR titles** that accurately describe the change
2. **Use appropriate commit types** based on the actual change
3. **Include scope** when the change affects a specific component (e.g., `feat(auth):`)
4. **Document breaking changes** clearly in the commit message body
5. **Review the version** that will be bumped before merging
6. **Don't manually edit** version numbers unless necessary
7. **Tag releases** are created automatically - don't create them manually

## Troubleshooting

### PR Validation Fails

**Error:** "PR title does not follow conventional commit format"

**Solution:** Update your PR title to follow the format: `type: description` or `type(scope): description`

### Version Bump Workflow Fails

**Error:** "No commits found since last tag"

**Solution:** This is expected if no changes were made. The workflow will exit gracefully.

**Error:** "Failed to update build.gradle"

**Solution:** Check for syntax errors in build.gradle or merge conflicts.

### Wrong Version Number

If the automated system calculates an incorrect version:

1. Check the commit messages - ensure they follow conventional commit format
2. Verify the last tag exists and is correct
3. Manually override the version if needed (see Manual Override section)

## References

- [Semantic Versioning 2.0.0](https://semver.org/)
- [Conventional Commits Specification](https://www.conventionalcommits.org/)
- [Keep a Changelog](https://keepachangelog.com/)

## Support

For questions or issues with the versioning system:

1. Check this documentation
2. Review workflow logs in GitHub Actions
3. Consult with the development team
