# Git Conventions

## Branch Strategy

- `main` — Production-ready code, protected
- `develop` — Integration branch for ongoing development
- `feature/*` — New features (e.g., `feature/student-registration`)
- `bugfix/*` — Bug fixes (e.g., `bugfix/score-calculation`)
- `hotfix/*` — Urgent production fixes (e.g., `hotfix/auth-bypass`)

## Commit Message Format

Follow Conventional Commits:

```
<type>(<scope>): <subject>

[optional body]
```

**Types:**
- `feat` — New feature
- `fix` — Bug fix
- `docs` — Documentation only
- `style` — Code style (formatting, no logic change)
- `refactor` — Code restructuring (no behavior change)
- `test` — Add or update tests
- `chore` — Build, tooling, dependencies

**Examples:**
```
feat(student): add batch import functionality
fix(test): correct BMI calculation for edge cases
docs(api): update authentication endpoints
```

## PR/MR Workflow

1. Create feature branch from `develop`
2. Implement changes with atomic commits
3. Open PR/MR to `develop`
4. Code review + approval required
5. Merge to `develop` (squash or merge commit)
6. Release: `develop` → `main` (tagged with version)

## Best Practices

- **Atomic commits** — One logical change per commit
- **Meaningful messages** — Describe "why", not just "what"
- **No direct commits to `main`** — Always via PR from `develop`
- **Rebase before merge** — Keep history clean
- **Delete merged branches** — Reduce clutter
