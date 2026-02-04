## Description

<!-- Provide a brief description of the changes in this PR -->

## Type of Change

<!-- Check the type that applies to this PR -->

- [ ] 🐛 Bug fix (non-breaking change which fixes an issue)
- [ ] ✨ New feature (non-breaking change which adds functionality)
- [ ] 💥 Breaking change (fix or feature that would cause existing functionality to not work as expected)
- [ ] 📝 Documentation update
- [ ] 🔧 Configuration change
- [ ] ♻️ Code refactoring
- [ ] ✅ Test updates

## Conventional Commit Format

**⚠️ IMPORTANT:** Your PR title must follow [Conventional Commits](https://www.conventionalcommits.org/) format.

**Required Format:** `type: description` or `type(scope): description`

**Valid types:** `feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`

**Examples:**
- ✅ `feat: add user authentication endpoint`
- ✅ `fix: resolve null pointer in order service`
- ✅ `docs: update API documentation`
- ✅ `feat(auth)!: redesign authentication API` (breaking change)

❌ **Invalid:** `Add new feature`, `Fixed bug`, `Updated code`

📖 See [Versioning Guide](../docs/guides/VERSIONING.md) for complete details.

## Version Impact

<!-- This PR will automatically trigger a version bump when merged to main -->

This change will bump the:
- [ ] MAJOR version (breaking change with `!` or `BREAKING CHANGE:` in commit)
- [ ] MINOR version (new feature with `feat:` type)
- [ ] PATCH version (bug fix with `fix:` or other types)

## Checklist

- [ ] My PR title follows the conventional commit format
- [ ] I have performed a self-review of my code
- [ ] I have commented my code, particularly in hard-to-understand areas
- [ ] I have made corresponding changes to the documentation
- [ ] My changes generate no new warnings
- [ ] I have added tests that prove my fix is effective or that my feature works
- [ ] New and existing unit tests pass locally with my changes
- [ ] Any dependent changes have been merged and published

## Testing

<!-- Describe the tests you ran to verify your changes -->

- [ ] Unit tests pass
- [ ] Integration tests pass
- [ ] Manual testing completed

## Related Issues

<!-- Link any related issues here -->

Closes #

## Additional Notes

<!-- Add any additional notes or context about the PR -->
