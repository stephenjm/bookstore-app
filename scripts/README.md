# Development Scripts

Utility scripts for development, testing, and maintenance.

## Available Scripts

### `db-reset.sh`
**Purpose:** Completely reset the database to a clean state

**Usage:**
```bash
./scripts/db-reset.sh
```

**What it does:**
- ✅ Stops and removes existing MySQL container
- ✅ Removes data volume (complete clean slate)
- ✅ Starts fresh MySQL container
- ✅ Waits for MySQL to be ready
- ✅ Verifies database is empty
- ✅ Displays next steps

**When to use:**
- Database has migration corruption issues
- Flyway validation errors
- Want a completely clean database state
- Starting fresh development

**Next steps after running:**
```bash
./gradlew clean build
./gradlew bootRun
```

## Future Scripts

This directory can expand to include:
- `integration-test.sh` - Run full test suite
- `local-deploy.sh` - Deploy to local environment
- `generate-docs.sh` - Generate API documentation
- etc.

## Notes

- All scripts use relative paths (portable across machines)
- Temporary work is done in `/tmp` only
- No permanent files pollute the root directory
- All scripts are version-controlled in this directory
