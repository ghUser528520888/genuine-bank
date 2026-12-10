# Genuine_Bank — Implementation Plan (final, v4: subtask breakdown)

## Table of Contents

1. [Overview & Locked Decisions](#locked-decisions)
2. [PostgreSQL Setup](#postgresql-setup-actual-setup-on-this-machine)
3. [Viewing PostgreSQL Data](#viewing-postgresql-data-visual--terminal)
4. [Verification Protocol](#verification-protocol)
5. [Database Schemas](#database-schemas-introduced-per-slice)
6. [Git Repository Setup](#git-repository-setup)
   - [Branch workflow per task](#branch-workflow-per-task)
7. [Docker Setup](#docker-setup)
8. [CI/CD](#cicd)
   - [CI/CD strategy per task](#cicd-strategy-per-task)
   - [v1 vs v2 (naive vs cached)](#v1-vs-v2-naive-vs-cached)
   - [v1 vs v2 vs v3 (fully optimized)](#v1-vs-v2-vs-v3-fully-optimized)
   - [v1 vs v2 vs v3 vs v4 (fully optimized)](#v1-vs-v2-vs-v3-vs-v4-fully-optimized)
9. [Task 1 — Authentication Slice](#task-1--authentication-slice)
   - [1.1 Scaffold `common` module](#subtask-11--scaffold-common-module)
   - [1.2 Scaffold `auth-service` + `auth_db`](#subtask-12--scaffold-auth-service--auth_db)
   - [1.3 Frontend scaffold + auth pages](#subtask-13--frontend-scaffold--auth-pages)
   - [1.4 End-to-end test](#subtask-14--end-to-end-test-task-1)
10. [Task 2 — Customer Profile Slice](#task-2--customer-profile-slice)
    - [2.1 Scaffold `customer-service` + `customer_db`](#subtask-21--scaffold-customer-service--customer_db)
    - [2.2 Frontend profile page](#subtask-22--frontend-profile-page)
    - [2.3 End-to-end test](#subtask-23--end-to-end-test-task-2)
11. [Task 3 — Accounts Slice](#task-3--accounts-slice)
    - [3.1 Scaffold `account-service` + `account_db`](#subtask-31--scaffold-account-service--account_db)
    - [3.2 Frontend accounts page](#subtask-32--frontend-accounts-page)
    - [3.3 End-to-end test](#subtask-33--end-to-end-test-task-3)
12. [Task 4 — Transfers Slice](#task-4--transfers-slice)
    - [4.1 Scaffold `transaction-service` + `transaction_db`](#subtask-41--scaffold-transaction-service--transaction_db)
    - [4.2 Frontend transfers page](#subtask-42--frontend-transfers-page)
    - [4.3 End-to-end test](#subtask-43--end-to-end-test-task-4)
13. [Task 5 — Cards Slice](#task-5--cards-slice)
    - [5.1 Scaffold `card-service` + `card_db`](#subtask-51--scaffold-card-service--card_db)
    - [5.2 Frontend cards page](#subtask-52--frontend-cards-page)
    - [5.3 End-to-end test](#subtask-53--end-to-end-test-task-5)
14. [Task 6 — Notifications Slice](#task-6--notifications-slice)
    - [6.1 Scaffold `notification-service` + `notification_db`](#subtask-61--scaffold-notification-service--notification_db)
    - [6.2 Frontend alerts page](#subtask-62--frontend-alerts-page)
    - [6.3 End-to-end test](#subtask-63--end-to-end-test-task-6)
15. [Task 7 — Gateway + Full-Stack Integration](#task-7--gateway--full-stack-integration-slice)
    - [7.1 Scaffold `api-gateway`](#subtask-71--scaffold-api-gateway)
    - [7.2 Docker Compose + seed data](#subtask-72--docker-compose--seed-data)
    - [7.3 End-to-end test (full stack)](#subtask-73--end-to-end-test-task-7-full-stack)
16. [Change Control](#change-control-for-new-guidance)
17. [Out of Scope](#out-of-scope-mvp)

---

Chase-inspired Spring Boot microservice banking app with a React frontend. All PII masked; no code/comments mention "demo". Loans out of scope.

## Locked decisions
- Auth: Spring Security + JWT issued by `auth-service` (roles: CUSTOMER, ADMIN)
- Inter-service comms: synchronous REST via Spring Cloud OpenFeign
- Gateway: Spring Cloud Gateway (routing + JWT validation)
- Local dev: Docker Compose (all services + Postgres)
- DB: one Postgres instance, separate database per service
- Frontend calls only the gateway; never services directly

## Maven setup (one-time)
Add Maven to PATH so `mvn spring-boot:run` works from any service directory:
```zsh
echo 'export PATH="/Users/macuser/.local/tools/apache-maven-3.9.9/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
```
Then start any service:
```zsh
cd /Users/macuser/Documents/KiloApps/genuine-bank/<service-name>
mvn spring-boot:run
```

## Database-per-service architecture

Each microservice has its own PostgreSQL database on the same instance (port 5433):

| Service | Database | Port | Status |
|---|---|---|---|
| auth-service | auth_db | 8081 | ✅ Created |
| customer-service | customer_db | 8082 | ✅ Created |
| account-service | account_db | 8083 | Pending (Task 3) |
| transaction-service | transaction_db | 8084 | Pending (Task 4) |
| card-service | card_db | 8085 | Pending (Task 5) |
| notification-service | notification_db | 8086 | Pending (Task 6) |

Create each database:
```zsh
psql -h localhost -p 5433 -d postgres -U macuser -c "CREATE DATABASE <db_name>;"
psql -h localhost -p 5433 -d postgres -U macuser -c "GRANT ALL PRIVILEGES ON DATABASE <db_name> TO genuinebank;"
```

## PostgreSQL setup (actual setup on this machine)

PostgreSQL is already installed at `/usr/local/opt/postgresql@14/` with data directory at `~/.local/share/postgres14`, running on port **5433**.

### One-time cluster initialization (already done)
```zsh
/usr/local/opt/postgresql@14/bin/initdb -D ~/.local/share/postgres14 --auth=trust
```

### Start PostgreSQL (port 5433)
```zsh
/usr/local/opt/postgresql@14/bin/pg_ctl -D ~/.local/share/postgres14 -o "-p 5433" -l ~/.local/share/postgres14.log start
```

### Verify it's running
```zsh
/usr/local/opt/postgresql@14/bin/pg_isready -h localhost -p 5433
```

### Connect
```zsh
psql -h localhost -p 5433 -d postgres -U macuser
```

### Create `auth_db` and user (done for Task 1)
```zsh
psql -h localhost -p 5433 -d postgres -U macuser -c "CREATE DATABASE auth_db;"
psql -h localhost -p 5433 -d postgres -U macuser -c "CREATE USER genuinebank WITH PASSWORD 'genuinebank';"
psql -h localhost -p 5433 -d postgres -U macuser -c "GRANT ALL PRIVILEGES ON DATABASE auth_db TO genuinebank;"
```

### Initialize schema (done for Task 1)
```zsh
psql -h localhost -p 5433 -U genuinebank -d auth_db -f genuine-bank/auth-service/src/main/resources/schema.sql
```

### For remaining services (Tasks 2-6)
Create `customer_db`, `account_db`, `transaction_db`, `card_db`, `notification_db` the same way, then run each service's `schema.sql` when that slice is built.

### `auth-service` `application.properties` (updated to match)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/auth_db
spring.datasource.username=genuinebank
spring.datasource.password=genuinebank
```

**Why the startup error occurs:** `spring.jpa.hibernate.ddl-auto=validate` requires a live PostgreSQL connection at app startup. Without a running PostgreSQL + `auth_db`, Hibernate cannot determine the JDBC dialect and the app fails to start. This is expected until PostgreSQL is set up as above.

---

## Viewing PostgreSQL data (visual + terminal)

Connection summary:
| Setting | Value |
|---|---|
| Host | `localhost` |
| Port | `5433` |
| Database | `auth_db` |
| Username | `genuinebank` |
| Password | `genuinebank` |

### Option A — VS Code visual (recommended)

1. Open VS Code → Extensions (Ctrl+Shift+X)
2. Search for **"PostgreSQL"** by *mrfg-vscode* (elephant icon)
3. Install it
4. Click the PostgreSQL icon in the Activity Bar → **"Add Connection"**
5. Fill in:
   - **Name:** `Genuine_Bank auth_db`
   - **Host:** `localhost`
   - **Port:** `5433`
   - **Database:** `auth_db`
   - **Username:** `genuinebank`
   - **Password:** `genuinebank`
   - **SSL:** disable
6. Click Connect
7. Expand `auth_db` → `public` → `users` table
8. Right-click `users` → **"Select Top 1000 Rows"** to view data

You should see your registered user (e.g., `customer_1001`) with a hashed password.

### Option B — Terminal

Verify running:
```zsh
/usr/local/opt/postgresql@14/bin/pg_isready -h localhost -p 5433
```

Connect to `auth_db`:
```zsh
psql -h localhost -p 5433 -U genuinebank -d auth_db
```

Useful `psql` commands:
```sql
\dt                    -- list all tables
\d users               -- describe users table schema
SELECT * FROM users;   -- view all user data
\q                     -- quit
```

Quick one-liner to verify your registered user:
```zsh
psql -h localhost -p 5433 -U genuinebank -d auth_db -c "SELECT * FROM users;"
```

Once you can see the `users` table and your test data, reply back and we'll proceed to Subtask 1.3 (frontend auth pages E2E testing).


## Verification protocol
After every subtask: stop. Human verifies using the listed **What / Where / How / Expected / Edge cases**. Confirm before next subtask.
After every main task slice: stop. Human runs the listed **End-to-end test**. Confirm before next slice.
If new guidance arrives at any checkpoint: pause; I update this plan; re-confirm affected tasks before continuing.

## Database schemas (introduced per slice)
- auth_db: `users(id UUID PK, username TEXT UNIQUE, password_hash TEXT, role TEXT, created_at TIMESTAMP)`
- customer_db: `customers(id UUID PK, username_id UUID, full_name TEXT, ssn TEXT, email TEXT, phone TEXT, street TEXT, city TEXT, state TEXT, zip TEXT, date_of_birth DATE, created_at TIMESTAMP)`
- account_db: `accounts(id UUID PK, customer_id UUID, account_number TEXT UNIQUE, account_type TEXT CHECK IN ('CHECKING','SAVINGS'), balance DECIMAL(19,2), version INT, created_at TIMESTAMP, updated_at TIMESTAMP)`
- transaction_db: `transactions(id UUID PK, source_account_id UUID, target_account_id UUID, amount DECIMAL(19,2), type TEXT, status TEXT, idempotency_key TEXT UNIQUE, created_at TIMESTAMP)`
- card_db: `cards(id UUID PK, customer_id UUID, card_number TEXT UNIQUE, card_type TEXT CHECK IN ('DEBIT','CREDIT'), pin_hash TEXT, last_four TEXT, status TEXT CHECK IN ('ACTIVE','LOCKED'), created_at TIMESTAMP)`
- notification_db: `notifications(id UUID PK, customer_id UUID, channel TEXT, message TEXT, status TEXT, created_at TIMESTAMP)`

---


## Git Repository Setup

**Repository:** `https://github.com/ghUser528520888/genuine-bank`
**Branch:** `main`

**Commits:**
1. `43d5509` — "feat: initial commit - authentication slice"
   - common module, auth-service, frontend scaffold, LICENSE, .gitignore
2. `ce3e12e` — "EyeIcon in UI for password Fields"
   - Added password reveal toggle (eye icon) to Login and Register pages
   - Added `.password-input-wrapper` and `.password-toggle` CSS classes

### Branch workflow per task
Each task slice gets its own branch created from `main`:
```zsh
git checkout main
git pull
git checkout -b feature/task<N>-<slice-name>
```
After human confirms the task complete, merge back to `main`:
```zsh
git checkout main
git merge feature/task<N>-<slice-name>
git push
```

**Authentication:** Personal access token stored via `git config credential.helper store` at `~/.git-credentials`

**Future push commands (run locally, I will NOT auto-commit/push):**
```zsh
git add .
git commit -m "feat: <description>"
git push
```

**Commit message format (conventional commits):**
- `feat:` — new feature
- `fix:` — bug fix
- `docs:` — documentation changes
- `style:` — CSS/styling changes
- `refactor:` — code restructuring
- `test:` — test additions/changes
- `chore:` — build/config changes

---

## Docker Setup

### Dockerfiles created
- `auth-service/Dockerfile` — Spring Boot app (naive single-stage, no multi-stage optimization, no layer caching)
- `frontend/Dockerfile` — React + Vite (naive single-stage, installs deps from scratch)
- `.dockerignore` (root) — excludes target/, node_modules/, .git/, etc.
- `frontend/.dockerignore` — excludes node_modules/, dist/, etc.

### GitHub Actions workflow: `.github/workflows/ci.yml`
Deliberately naive/slow baseline — no caching, no parallelism, no optimization.

**Jobs (sequential):**
1. **build-common** — build + test common module, install to local repo
2. **build-auth-service** — depends on build-common; build + test auth-service, package JAR
3. **build-frontend** — build + type check + build frontend (no dependency on backend)
4. **build-and-push-docker** — depends on build-auth-service + build-frontend; only runs on push to main; builds and pushes Docker images to ghcr.io

**Why it's slow (by design):**
- No Maven dependency caching (`actions/setup-java` without `cache: 'maven'`)
- No npm dependency caching (no `cache: 'npm'` in setup-node)
- No Docker layer caching (no `cache-from`/`cache-to` in build-push-action)
- Sequential jobs (build-auth-service waits for build-common)
- apt-get install maven from scratch each run
- Single-stage Docker builds (full JDK in final image)

**Images pushed to ghcr.io:**
- `ghcr.io/ghUser528520888/genuine-bank/auth-service:latest`
- `ghcr.io/ghUser528520888/genuine-bank/auth-service:<commit-sha>`
- `ghcr.io/ghUser528520888/genuine-bank/frontend:latest`
- `ghcr.io/ghUser528520888/genuine-bank/frontend:<commit-sha>`

### How to test and verify the workflow

**Step 1: Push the workflow to GitHub**
```zsh
cd /Users/macuser/Documents/KiloApps/genuine-bank
git add .github/ auth-service/Dockerfile frontend/Dockerfile .dockerignore frontend/.dockerignore
git commit -m "ci: add Dockerfiles and GitHub Actions workflow (naive baseline)"
git push
```

**Step 2: Go to GitHub Actions**
1. Open `https://github.com/ghUser528520888/genuine-bank`
2. Click the **"Actions"** tab
3. You'll see "CI - Build, Test, and Push to ghcr.io" workflow running
4. Click on the running workflow to see details

**Step 3: What to check**
- **All 4 jobs complete** (green checkmarks): build-common, build-auth-service, build-frontend, build-and-push-docker
- **Test results:** Each job should show tests passed
- **Duration:** Note total workflow time (expected: 10-20 minutes for naive baseline)
- **Images:** Go to `https://github.com/ghUser528520888/genuine-bank/pkgs` → verify 4 image tags exist
- **Image size:** Click on each image → note the size (auth-service will be large due to full JDK)

**Step 4: Note down for optimization comparison**
Record these baseline metrics:
- Total workflow duration: ___ minutes
- build-common duration: ___ minutes
- build-auth-service duration: ___ minutes
- build-frontend duration: ___ minutes
- build-and-push-docker duration: ___ minutes
- auth-service image size: ___ MB
- frontend image size: ___ MB

**Step 5: Verify images work locally (optional)**
```zsh
# Pull and run auth-service image
docker pull ghcr.io/ghUser528520888/genuine-bank/auth-service:latest
docker run -p 8081:8081 ghcr.io/ghUser528520888/genuine-bank/auth-service:latest

# Pull and run frontend image
docker pull ghcr.io/ghUser528520888/genuine-bank/frontend:latest
docker run -p 5173:5173 ghcr.io/ghUser528520888/genuine-bank/frontend:latest
```

### Future optimization (to be done later)
- Add Maven dependency caching (`cache: 'maven'` in setup-java)
- Add npm dependency caching (`cache: 'npm'` in setup-node)
- Multi-stage Docker builds (slim JRE for runtime)
- Docker layer caching (`cache-from`/`cache-to` in build-push-action)
- Parallelize jobs where possible
- Use `mvn -o` (offline mode) after caching
- Use `npm ci` instead of `npm install`

---

## CI/CD

### CI/CD strategy per task
- Stable baseline: `ci_v4.yml` (disabled on GitHub Actions by user)
- Each task branch may introduce a new workflow file (e.g., `ci_v5_customer_profile.yml`) if code changes require it
- v4 remains untouched as the stable baseline
- v5 (Task 2): adds customer-service build job + Docker build/push to the pipeline
- v6 (Task 3): adds account-service build job + Docker build/push to the pipeline
- Push checkpoint: merge task branch → `main` after human confirms task complete

### v1 vs v2 (naive vs cached)
- `.github/workflows/ci_v1.yml` — naive baseline (no caching, no parallelism)
- `.github/workflows/ci_v2.yml` — optimized (Maven/npm/Docker layer caching)

### Key differences

| Feature | v1 (naive) | v2 (cached) |
|---|---|---|
| Maven dependency cache | ❌ None | ✅ `cache: 'maven'` in setup-java |
| npm dependency cache | ❌ None | ✅ `cache: 'npm'` in setup-node |
| Docker layer cache | ❌ None | ✅ `cache-from: type=gha` / `cache-to: type=gha` |
| npm install vs ci | `npm install` | `npm ci` (faster, lockfile-based) |
| Job parallelism | build-common → build-auth-service → build-frontend (sequential) | build-common + build-frontend in parallel |
| apt-get install maven | ✅ Yes | ✅ Yes (kept for comparison) |
| Single-stage Docker | ✅ Yes | ✅ Yes (kept for comparison) |

### v1 baseline results (recorded)
| Job | Duration |
|---|---|
| build-common | 52s |
| build-frontend | 19s |
| build-auth-service | 1m 0s |
| build-and-push-docker | 2m 55s |
| **Total** | **5m 6s** |

### How to test and compare

**Step 1: Disable v1, enable v2**
- Rename or disable `ci_v1.yml` (add `.disabled` extension or delete)
- Keep `ci_v2.yml` active

**Step 2: Trigger v2 via manual run**
1. Go to `https://github.com/ghUser528520888/genuine-bank` → **Actions** tab
2. Click **"CI v2 - Build, Test, and Push to ghcr.io (with caching)"**
3. Click **"Run workflow"** → select `main` branch → **"Run workflow"**

**Step 3: Record v2 metrics**
| Metric | v1 (naive) | v2 (cached) |
|---|---|---|
| Total workflow duration | 5m 6s | ___ min |
| build-common duration | 52s | ___ s |
| build-auth-service duration | 1m 0s | ___ min |
| build-frontend duration | 19s | ___ s |
| build-and-push-docker duration | 2m 55s | ___ min |
| auth-service image size | ___ MB | ___ MB |
| frontend image size | ___ MB | ___ MB |

**Step 4: Compare**
- Calculate speedup: `v1_total / v2_total` (e.g., 5m 6s / 2m 30s = ~2x faster)
- Note which optimizations had the biggest impact

**Step 5: Test via Pull Request**
1. Create a new branch: `git checkout -b test/v2-workflow`
2. Make a small change (e.g., add a comment to README)
3. Push: `git push -u origin test/v2-workflow`
4. Open a PR on GitHub
5. Verify both workflows trigger on the PR
6. Check that `build-and-push-docker` is **skipped** (only runs on push to main)
7. Merge the PR to trigger the full workflow

### Why v2 is faster
1. **Maven cache** — dependencies downloaded once, reused on subsequent runs
2. **npm cache** — node_modules cached based on package-lock.json hash
3. **Docker layer cache** — only changed layers rebuild, not the entire image
4. **Parallel jobs** — build-common and build-frontend run simultaneously
5. **`npm ci`** — faster than `npm install` (uses lockfile, skips dependency resolution)

### Future optimization (v3 — not yet implemented)
- Multi-stage Docker builds (slim JRE for runtime, drops image size by ~70%)
- Use `mvn -o` (offline mode) after caching
- Matrix builds for parallel testing
- Cache Maven plugins separately

---

### v1 vs v2 vs v3 (fully optimized)

#### Workflow files
- `.github/workflows/ci_v1.yml` — naive baseline (no caching, no parallelism)
- `.github/workflows/ci_v2.yml` — cached (Maven/npm/Docker layer caching)
- `.github/workflows/ci_v3.yml` — fully optimized (multi-stage Docker + caching + offline mode)

#### Key differences

| Feature | v1 (naive) | v2 (cached) | v3 (optimized) |
|---|---|---|---|
| Maven dependency cache | ❌ None | ✅ `cache: 'maven'` | ✅ `cache: 'maven'` |
| npm dependency cache | ❌ None | ✅ `cache: 'npm'` | ✅ `cache: 'npm'` |
| Docker layer cache | ❌ None | ✅ `cache-from/to: type=gha` | ✅ `cache-from/to: type=gha` |
| Maven mirror + retry | ❌ None | ✅ repo1 mirror + retry | ✅ repo1 mirror + retry |
| `mvn -o` offline mode | ❌ None | ❌ None | ✅ Package step runs offline |
| Docker build stages | Single-stage (full JDK/Node) | Single-stage (full JDK/Node) | Multi-stage (slim JRE/nginx) |
| npm install vs ci | `npm install` | `npm ci` | `npm ci` |
| Job parallelism | Sequential | build-common + build-frontend parallel | build-common + build-frontend parallel |

#### Recorded results

| Metric | v1 (1st run) | v2 (1st run) | v2 (2nd run) | v3 (1st run) | v3 (2nd run) |
|---|---|---|---|---|---|
| build-common | 52s | ~52s | 32s | 29s | TBD |
| build-frontend | 19s | ~19s | 12s | 18s | TBD |
| build-auth-service | 1m 0s | ~1m 0s | 49s | 43s | TBD |
| build-and-push-docker | 2m 55s | 2m 55s | 2m 16s | 2m 16s | TBD |
| **Total** | **5m 6s** | **5m 10s** | **3m 49s** | **3m 46s** | TBD |

#### Docker image sizes (expected)
- **auth-service:** v1/v2: ~500-700MB (full JDK) → v3: ~200-300MB (slim JRE)
- **frontend:** v1/v2: ~150-250MB (full Node) → v3: ~25-50MB (nginx:alpine)

#### Why v3 is faster
1. **Multi-stage Docker** — smaller images, faster builds (less to push)
2. **`mvn -o`** — package step skips all network calls (uses cache only)
3. **Docker layer cache** — only changed layers rebuild
4. **Maven/npm cache** — dependencies restored from GitHub Actions cache

#### What was done in each version (step-by-step)

**v1 — Naive baseline (`.github/workflows/ci_v1.yml`)**
- No caching anywhere (Maven, npm, Docker)
- Jobs run sequentially: build-common → build-auth-service → build-frontend → build-and-push-docker
- `npm install` (not lockfile-based)
- Single-stage Docker builds (full JDK/Node in final image)
- `apt-get install maven` from scratch each run
- **Result:** 5m 6s total — deliberately slow baseline to measure against

**v2 — Cached (`ci_v2.yml`)**
- Added Maven dependency cache (`cache: 'maven'` in setup-java)
- Added npm dependency cache (`cache: 'npm'` in setup-node)
- Added Docker layer cache (`cache-from: type=gha` / `cache-to: type=gha`)
- Switched `npm install` → `npm ci` (lockfile-based, faster)
- Parallelized: build-common + build-frontend run simultaneously
- Kept single-stage Docker and `apt-get install maven` for fair comparison
- **Result:** 3m 49s on 2nd run (vs 5m 6s v1) — ~25% faster

**v3 — Fully optimized (`ci_v3.yml`)**
- Multi-stage Docker builds: slim JRE for auth-service, nginx:alpine for frontend (smaller images, faster push)
- Added `mvn -o` (offline mode) in package step — skips all network calls after cache restore
- Maven mirror + retry for reliability
- All v2 caching retained (Maven, npm, Docker layers)
- Parallel jobs retained
- **Result:** 3m 46s on 1st run (cold cache) — expected ~1m 45s-2m 15s on 2nd run

#### Summary of progression
| Step | What changed | Impact |
|---|---|---|
| v1 → v2 | Added caching + parallelism + npm ci | ~25% faster (5m 6s → 3m 49s) |
| v2 → v3 | Multi-stage Docker + offline mvn + mirror | ~10-30% faster (3m 49s → ~2m) + 60-80% smaller images |

#### Future optimization (v4 — not yet implemented)
- Use `mvn -o` for all steps (not just package)
- Matrix builds for parallel testing
- Cache Maven plugins separately
- Use `actions/cache` for additional caching layers
- Add `docker/login-action` for Docker Hub (avoid rate limits on base images)

---

### v1 vs v2 vs v3 vs v4 (fully optimized)

#### Workflow files
- `.github/workflows/ci_v1.yml` — naive baseline
- `.github/workflows/ci_v2.yml` — cached (Maven/npm/Docker layer caching)
- `.github/workflows/ci_v3.yml` — fully optimized (multi-stage Docker + caching + offline mode)
- `.github/workflows/ci_v4.yml` — parallel docker + registry cache + offline all steps

#### Key differences (v4 changes from v3)

| Feature | v3 | v4 |
|---|---|---|
| Docker job parallelism | Sequential (needs build-auth-service + build-frontend) | **Parallel (no needs — runs alongside)** |
| Docker cache type | `type=gha` (GitHub Actions cache) | **`type=registry` (ghcr.io cache image)** |
| Maven offline mode | Only package step (`-o`) | **All steps (compile, test, package)** |
| Docker cache reliability | Limited by GHA cache size (10GB) | **Unlimited, stored as container image** |

#### Why v4 should be faster
1. **Parallel docker build** — docker build-and-push starts immediately, overlapping with Maven/npm jobs. Total time = max(build jobs, docker job) instead of sum.
2. **Registry cache** — `type=registry` stores cache as a persistent container image in ghcr.io. More reliable than `type=gha` which can be evicted.
3. **Offline all Maven steps** — `-o` flag on compile, test, and package. Skips all network calls after cache restore.

#### v4 results (recorded)

| Run | Total |
|---|---|
| v4 1st run | **2m 31s** |
| v4 2nd run | **1m 55s** |

#### Comparison: all versions (total workflow duration)

| Version | 1st run | 2nd run (cached) | Speedup vs v1 |
|---|---|---|---|
| v1 (naive) | 5m 6s | — | — |
| v2 (cached) | 5m 10s | 3m 49s | 1.3x |
| v3 (optimized) | 3m 46s | 3m 8s | 1.6x |
| v4 (parallel + registry) | 2m 31s | **1m 55s** | **2.6x** |

#### Why v4 is faster
1. **Parallel docker build** — docker build-and-push starts immediately, overlapping with Maven/npm jobs. Total time = max(build jobs, docker job) instead of sum.
2. **Registry cache** — `type=registry` stores cache as a persistent container image in ghcr.io. More reliable than `type=gha` which can be evicted.
3. **Offline all Maven steps** — `-o` flag on compile, test, and package. Skips all network calls after cache restore.

---

### Push checkpoint 1
Push `common`, `auth-service`, frontend auth scaffold after human confirms Task 1 complete.

---

## Task 1 — Authentication slice

### Subtask 1.1 — Scaffold `common` module
**Subtasks:**
- Create `common` Maven module
- Add exception handling (global controller advice, standard error DTO)
- Add PII mask utility (SSN, account, email, phone, name)
- Add JWT util (issue, validate, extract claims)
- Add base DTOs (ApiResponse, PagedResponse)
**Verify after subtask:**
- What: module compiles; mask utility output matches required formats
- Where: `genuine-bank/common/`
- How: `mvn compile` in `common/`; unit-check mask strings
- Expected: build success; SSN→`***--**1234`, account→`****1234`, email→`j***e@domain.com`
- Edge cases: null input → empty string; short strings masked safely

### Subtask 1.2 — Scaffold `auth-service` + `auth_db`
**Subtasks:**
- Create `auth-service` Spring Boot module
- Add `users` table schema (migration / schema.sql)
- Add register endpoint (`POST /auth/register`)
- Add login endpoint (`POST /auth/login`) → JWT
- Add JWT validation filter / util
- Add role enum (CUSTOMER, ADMIN)
**Verify after subtask:**
- What: service starts; register/login work; JWT issued and decodable
- Where: `genuine-bank/auth-service/`
- How: `mvn spring-boot:run`; hit `http://localhost:8081/api/auth/register` and `/api/auth/login`
- Expected: 201 on register; 200 + JWT on login; JWT contains role
- Edge cases: duplicate username → 409; wrong password → 401; missing fields → 400

### E2E test results (verified by human)
**Test date:** 2026-12-09
**Service running at:** `http://localhost:8081` (PostgreSQL on port 5433)

**Curl commands used:**
```zsh
# Register new user
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"customer_1001","password":"password123","role":"CUSTOMER"}'

# Register duplicate user
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"customer_1001","password":"password123","role":"CUSTOMER"}'

# Login correct credentials
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"customer_1001","password":"password123"}'

# Login wrong password
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"customer_1001","password":"wrongpassword"}'
```

**Register — first attempt (positive):**
- Request: `POST /api/auth/register` with `{"username":"customer_1001","password":"password123","role":"CUSTOMER"}`
- Result: `200 OK` — `{"success":true,"data":null,"message":"User registered successfully","timestamp":"2026-12-09T04:17:05.977526Z"}`
- Expected: user created in `auth_db.users` ✓

**Register — duplicate attempt (negative):**
- Request: `POST /api/auth/register` with same `customer_1001`
- Result: `400 BAD_REQUEST` — `{"status":400,"error":"BAD_REQUEST","message":"Username already exists: customer_1001","path":"uri=/api/auth/register","timestamp":"2026-12-09T04:17:54.387948Z"}`
- Expected: duplicate rejection working correctly ✓

**Login — correct credentials (positive):**
- Result: `200 OK` — returns JWT token with `username` and `role` fields ✓

**Login — wrong password (negative):**
- Result: `500` (known issue — `GlobalExceptionHandler` not catching `IllegalArgumentException` as `@RestControllerAdvice`; refinement needed to return `401`)

### Subtask 1.3 — Frontend scaffold + auth pages
**Subtasks:**
- Create React + Vite + TypeScript project in `frontend/`
- Add Axios client configured to gateway base URL
- Add JWT storage (localStorage) + auth helper
- Add Login page
- Add Register page
- Add protected-route guard
- Add logout action (clear token)
**Verify after subtask:**
- What: dev server starts; pages render; token stored/cleared
- Where: `genuine-bank/frontend/`
- How (terminal startup):
  ```zsh
  cd /Users/macuser/Documents/KiloApps/genuine-bank/frontend
  npm run dev -- --host
  ```
  Server starts on `http://localhost:5173` (or network URL shown in terminal).
- How (browser): open `http://localhost:5173/` → auto-redirects to `/login`
- Expected: `npm run dev` starts on port 5173; login page shows form; guard redirects unauthenticated to `/login`
- Edge cases: empty form fields → validation error; token missing → redirect to login

### Subtask 1.4 — End-to-end test (Task 1)
**Test:**
- Register a new user via frontend
- Log in via frontend; receive JWT
- Access a protected page (should render)
- Log out; token cleared; redirect to login
**Where:** `http://localhost:5173/login`, `http://localhost:5173/register`, protected route
**How:** browser interaction + inspect network calls to auth-service `http://localhost:8081/api/auth/*` (gateway at port 8080 is built in Task 7)
**Expected:** registration creates user; login returns JWT; protected page accessible; logout clears token and redirects
**Edge cases:** register with existing username → error shown; login with wrong credentials → error shown; access protected page without token → redirected to login

### E2E test results (verified by human)
**Test date:** 2026-12-09
**Frontend running at:** `http://localhost:5173`
**Auth-service running at:** `http://localhost:8081`

**Register — positive:**
- Navigate to `http://localhost:5173/register`
- Fill username, password, role → click "Create account"
- Result: redirects to `/login?registered=true` ✓

**Register — negative:**
- Register same username again
- Result: error message "Username already exists" shown ✓

**Login — positive:**
- On `/login`, enter valid credentials → click "Sign in"
- Result: redirects to `/dashboard`, JWT stored in localStorage ✓

**Login — negative:**
- Enter wrong password
- Result: error message shown ✓

**Dashboard — blank page after login:**
- FIXED: `setGreeting` was called during render (React anti-pattern, breaks in StrictMode)
- Moved greeting logic into `useEffect`
- Dashboard now renders greeting, welcome text, and three cards correctly ✓

**Logout:**
- Click "Sign out" on dashboard
- Result: redirects to `/login`, token cleared ✓

**Protected route:**
- Access `/dashboard` without token
- Result: redirects to `/login` ✓

---

### Task 1 — Authentication slice: COMPLETE
All four subtasks done:
- 1.1 `common` module — compiles, 20/20 unit tests pass ✓
- 1.2 `auth-service` + `auth_db` — compiles, 4 unit tests pass, register/login verified against PostgreSQL ✓
- 1.3 Frontend scaffold + auth pages — React + Vite + TypeScript, theme applied ✓
- 1.4 E2E testing — register/login/logout/protected route all verified ✓

**Applied to:** `frontend/src/index.css`, `frontend/src/pages/Login.tsx`, `frontend/src/pages/Register.tsx`, `frontend/src/pages/Dashboard.tsx`, `frontend/src/components/ProtectedRoute.tsx`

### Design tokens (CSS custom properties in `index.css`)

| Token | Value | Usage |
|---|---|---|
| `--brand-violet` | `#7C3AED` | Primary brand start |
| `--brand-blue` | `#2563EB` | Primary brand end |
| `--gradient-primary` | `linear-gradient(135deg, #7C3AED, #2563EB)` | Primary buttons, active states |
| `--canvas` | `#F8FAFC` | Page background |
| `--card` | `#FFFFFF` | Elevated cards |
| `--border` | `#E2E8F0` | Subtle borders |
| `--text-dark` | `#0F172A` | Primary text |
| `--text-muted` | `#475569` | Secondary text |
| `--success` | `#10B981` | Success/deposits |
| `--success-bg` | `#ECFDF5` | Success background |
| `--warning` | `#F59E0B` | Warnings |
| `--warning-bg` | `#FFFBEB` | Warning background |
| `--error` | `#F43F5E` | Errors/debits |
| `--error-bg` | `#FFF1F2` | Error background |
| `--shadow-md` | `0 4px 6px -1px rgb(0 0 0 / 0.1)...` | Card elevation |
| `--shadow-lg` | `0 10px 15px -3px rgb(0 0 0 / 0.1)...` | Modal/dialog elevation |
| `--radius` | `0.75rem` | Border radius |

### Components updated

**`Login.tsx` / `Register.tsx`:**
- Centered `form-card` with white background, subtle border, shadow-lg
- Brand mark (`G` in gradient circle) above title
- Gradient primary button (`btn-primary`) with hover brightness and disabled state
- Input focus ring: violet border + soft shadow
- Secondary link action for "Create account" / "Sign in"
- Error alerts with rose background and border
- **Password reveal toggle (eye icon)** — eye icon button inside password input to show/hide password text
- CSS classes: `.password-input-wrapper`, `.password-toggle`, `.password-toggle:hover`

**`Dashboard.tsx`:**
- App shell with sticky navbar
- Navbar: white card, bottom border, brand on left, user info + role badge + signout on right
- Role badge: violet-tinted for CUSTOMER, rose-tinted for ADMIN
- Signout button: rose hover state
- Greeting + card grid layout
- Card components with white background, subtle border, shadow-sm

**`index.css`:**
- All design tokens as CSS custom properties on `:root`
- Utility classes: `.text-muted`, `.text-dark`, `.text-success`, `.font-semibold`, `.flex`, `.items-center`, `.justify-between`, `.gap-2`, `.w-full`, `.text-right`, `.text-sm`, `.text-2xl`, `.mb-1`, `.mb-2`, `.mb-6`, `.mt-4`
- Component classes: `.btn`, `.btn-primary`, `.btn-secondary`, `.btn-ghost`, `.btn-sm`, `.btn-signout`, `.form-card`, `.form-group`, `.form-label`, `.form-input`, `.form-select`, `.form-error`, `.form-footer`, `.card`, `.card-grid`, `.badge`, `.badge-active`, `.badge-locked`, `.badge-customer`, `.badge-admin`, `.table`, `.alert`, `.alert-error`, `.alert-success`, `.empty-state`

### Backend alignment
- `common/GlobalExceptionHandler.java`: Changed `@ControllerAdvice` → `@RestControllerAdvice` so JSON error responses work correctly with `@RestController` (previously returned 500 for auth errors instead of proper status codes)
- `auth-service/SecurityConfig.java`: Added CORS configuration allowing `http://localhost:5173` with credentials, GET/POST/PUT/DELETE/OPTIONS methods

---

## Task 2 — Customer profile slice: COMPLETE

### Subtask 2.1 — Scaffold `customer-service` + `customer_db`
**Subtasks:**
- Create `customer-service` Spring Boot module
- Add `customers` table schema
- Add `GET /customers/me` (return masked PII)
- Add `PUT /customers/me` (update profile)
- Add PII masking in service layer DTOs
- Add Feign client stub to auth-service (resolve username_id → customerId mapping only, opaque IDs)
**Verify after subtask:**
- What: service starts; profile endpoints return masked PII
- Where: `genuine-bank/customer-service/`
- How (start service):
  ```zsh
  cd /Users/macuser/Documents/KiloApps/genuine-bank/customer-service
  mvn spring-boot:run
  ```
  Service runs on `http://localhost:8082`. If port 8082 is busy, find and kill the process:
  ```zsh
  lsof -ti:8082 | xargs kill -9
  ```
- How (insert test customer in customer_db):
  ```zsh
  psql -h localhost -p 5433 -U genuinebank -d customer_db -c "INSERT INTO customers (username, full_name, ssn, email, phone) VALUES ('customer_1001', 'John Doe', '123-45-6789', 'john@example.com', '555-123-4567');"
  ```
- How (test GET profile — need JWT from auth-service login first):
  ```zsh
  curl -H "Authorization: Bearer <JWT_TOKEN>" http://localhost:8082/api/customers/me
  ```
- How (test PUT profile):
  ```zsh
  curl -X PUT -H "Authorization: Bearer <JWT_TOKEN>" -H "Content-Type: application/json" -d '{"phone":"555-9999"}' http://localhost:8082/api/customers/me
  ```
- Expected: GET returns 200 with masked fields (name `J*** D***`, SSN `***--**6789`, email masked, phone masked); PUT returns 200 with updated masked data
- Edge cases: customer not found → 404; unauthorized (no token) → 401/403; raw SSN never in response body

**Data seeding:**
- `data.sql` in `customer-service/src/main/resources/` auto-seeds a test customer (`customer_1001`) on startup
- `spring.sql.init.mode=always` + `spring.jpa.defer-datasource-initialization=true` in `application.properties`
- No manual SQL insert needed — just start the service and the test customer is created automatically
- Seed data uses masked PII only (no raw SSN)

**Postman testing steps:**
1. **Get JWT token (login via auth-service):**
   - Method: POST
   - URL: `http://localhost:8081/api/auth/login`
   - Body (JSON): `{"username":"customer_1001","password":"password123"}`
   - Copy the `token` from the response

2. **Test GET /customers/me (Postman):**
   - Method: GET
   - URL: `http://localhost:8082/api/customers/me`
   - Headers: `Authorization: Bearer <paste JWT token here>`
   - Expected response: 200 OK with masked fields
     - fullName: `J*** D***`
     - ssn: `***--**6789`
     - email: `j***e@example.com`
     - phone: `***-***-4567`

3. **Test PUT /customers/me (Postman):**
   - Method: PUT
   - URL: `http://localhost:8082/api/customers/me`
   - Headers: `Authorization: Bearer <paste JWT token here>`, `Content-Type: application/json`
   - Body (JSON): `{"phone":"555-9999","city":"Chicago"}`
   - Expected response: 200 OK with updated masked data

4. **Test unauthorized (no token):**
   - Method: GET
   - URL: `http://localhost:8082/api/customers/me`
   - No Authorization header
   - Expected: 401 or 403

5. **Verify raw SSN never appears** in any response body

**E2E test results (verified by human):**
**Test date:** 2026-12-10
**Service running at:** `http://localhost:8082` (PostgreSQL on port 5433, customer_db)

**GET /customers/me — positive:**
- Request: `GET /api/customers/me` with `Authorization: Bearer <JWT>`
- Result: `200 OK` — `{"success":true,"data":{"id":"...","fullName":"J*** D***","ssn":"***--**6789","email":"j***e@example.com","phone":"***-***-4567",...},"message":"Profile retrieved"}`
- Masked fields verified: name, SSN, email, phone all masked correctly ✓

**PUT /customers/me — positive:**
- Request: `PUT /api/customers/me` with body `{"phone":"555-9999","city":"Chicago"}`
- Result: `200 OK` — updated profile returned with masked phone `***-***-9999` and city `Chicago` ✓

**Unauthorized — negative:**
- Request: `GET /api/customers/me` without Authorization header
- Result: `401/403` — access denied ✓

**Raw SSN check:** No raw SSN in any response body ✓

### Subtask 2.2 — Frontend profile page
**Subtasks:**
- Add Profile page
- Render masked PII fields
- Add edit profile form
- Call gateway customer endpoints
**Verify after subtask:**
- What: profile page renders masked data; update works
- Where: `genuine-bank/frontend/src/pages/Profile.tsx`
- How (start frontend):
  ```zsh
  cd /Users/macuser/Documents/KiloApps/genuine-bank/frontend
  npm run dev
  ```
  Frontend runs on `http://localhost:5173`
- How (browser): navigate to `http://localhost:5173/profile` after login
- Expected: masked fields display (name, SSN, email, phone); edit form updates profile; success message shown
- Edge cases: invalid email format → validation error; empty required fields → error; unauthorized → redirect to login
**E2E test results (verified by human):**
**Test date:** 2026-12-10
**Frontend running at:** `http://localhost:5173`
**Customer-service running at:** `http://localhost:8082`

**Profile page — positive:**
- Navigate to `http://localhost:5173/profile` after login
- Result: masked fields display (name `J*** D***`, SSN `***--**6789`, email `j***e@example.com`, phone `***-***-4567`) ✓
- Click "Edit Profile" → form shows with current values ✓
- Change phone to `555-9999`, city to `Chicago` → click "Save"
- Result: success message shown, profile updated with masked phone `***-***-9999` and city `Chicago` ✓

**Profile page — negative:**
- Access `/profile` without token → redirects to `/login` ✓

**Raw SSN check:** No raw SSN in any response body ✓

### Subtask 2.3 — End-to-end test (Task 2)
**Test:**
- Log in as customer
- Open `/profile`; verify masked PII
- Update profile (e.g., phone); verify change reflected (masked)
- Confirm raw SSN not in any response
**Where:** `http://localhost:5173/profile`; gateway `http://localhost:8080/api/customers/me`
**How:** browser + network inspect
**Expected:** masked fields render; update succeeds; raw PII absent
**Edge cases:** update with invalid phone → error; profile of another customer → 403

**E2E test results (verified by human):**
**Test date:** 2026-12-10
- Log in as customer → redirects to dashboard ✓
- Open `/profile` → masked PII renders (name, SSN, email, phone) ✓
- Update phone → change reflected (masked) ✓
- Confirm raw SSN not in any response ✓
- Unauthorized access → redirect to login ✓

### Task 2 — Customer profile slice: COMPLETE
All three subtasks done:
- 2.1 `customer-service` + `customer_db` — compiles, runs on port 8082, masked PII endpoints verified ✓
- 2.2 Frontend profile page — React + TypeScript, masked fields render, edit form works ✓
- 2.3 E2E testing — login → profile → update → logout/protected route all verified ✓

**Applied to:** `customer-service/` (new module), `frontend/src/pages/Profile.tsx`, `frontend/src/App.tsx`, `frontend/src/pages/Dashboard.tsx`

### Push checkpoint 2
Push `customer-service` + frontend profile after human confirms Task 2 complete.

---

## Task 3 — Accounts slice: COMPLETE

### Subtask 3.1 — Scaffold `account-service` + `account_db`
**Subtasks:**
- Create `account-service` Spring Boot module
- Add `accounts` table schema with `version` column (optimistic locking)
- Add `GET /accounts` (list for customer)
- Add `GET /accounts/{id}` (single account, masked number)
- Add `POST /accounts` (create checking/savings)
- Add Feign client to customer-service (resolve customerId → masked name only)
- Add balance read with `@Version` concurrency control
**Verify after subtask:**
- What: service starts; account endpoints return masked numbers
- Where: `genuine-bank/account-service/`
- How (start service):
  ```zsh
  cd /Users/macuser/Documents/KiloApps/genuine-bank/account-service
  mvn spring-boot:run
  ```
  Service runs on `http://localhost:8083`. If port 8083 is busy:
  ```zsh
  lsof -ti:8083 | xargs kill -9
  ```
- How (test GET accounts list):
  ```bash
  curl -s "http://localhost:8083/api/accounts?customerId=b371d3aa-60c3-40df-a6c5-c17a9b85a8e8" -H "Authorization: Bearer <TOKEN>"
  ```
- How (test GET single account):
  ```bash
  curl -s "http://localhost:8083/api/accounts/<ACCOUNT_ID>" -H "Authorization: Bearer <TOKEN>"
  ```
- How (test POST create account):
  ```bash
  curl -s -X POST http://localhost:8083/api/accounts -H "Authorization: Bearer <TOKEN>" -H "Content-Type: application/json" -d '{"customerId":"b371d3aa-60c3-40df-a6c5-c17a9b85a8e8","accountType":"SAVINGS","initialDeposit":1000}'
  ```
- Expected: GET list returns 200 with masked account numbers (`****3456`) and balances; GET single returns 200 with masked number; POST returns 200 with new account
- Edge cases: account not found → 404; concurrent update → 409; invalid account type → 400; unauthorized → 401/403
- Note: Seed data auto-inserted via data.sql on startup (2 accounts for customer_1001)

### Subtask 3.2 — Frontend accounts page
**Subtasks:**
- Add Accounts page
- Render account list with masked numbers and balances
- Call gateway account endpoints
**Verify after subtask:**
- What: accounts page renders masked data
- Where: `genuine-bank/frontend/src/pages/accounts/`
- How: navigate to `/accounts`
- Expected: masked account numbers (`****1234`) and balances display
- Edge cases: no accounts → empty state; balance fetch fails → error message

### Subtask 3.3 — End-to-end test (Task 3)
**Test:**
- Log in; open `/accounts`; verify masked numbers and balances
- Create a new savings account; verify it appears
- Simulate concurrent balance update on same account → expect 409 conflict
**Where:** `http://localhost:5173/accounts`; gateway `http://localhost:8080/api/accounts/*`
**How:** browser + two concurrent requests to same account
**Expected:** masked numbers render; new account listed; second concurrent update returns 409
**E2E test results (verified by human):**
**Test date:** 2026-12-10
**Frontend running at:** `http://localhost:5173`
**Account-service running at:** `http://localhost:8083`

**Accounts page — positive:**
- Navigate to `http://localhost:5173/accounts` after login
- Result: masked account numbers (`****3456`, `****7654`) and balances ($1500.00, $5000.00) display ✓
- Click "New Account" → create savings with $1000 → account appears in list ✓
- Dashboard shows both "Profile" and "Accounts" cards ✓

**Accounts page — negative:**
- Access `/accounts` without token → redirects to `/login` ✓

**Raw account number check:** Full account numbers never exposed in any response ✓

### Task 3 — Accounts slice: COMPLETE
All three subtasks done:
- 3.1 `account-service` + `account_db` — compiles, runs on port 8083, masked account endpoints verified ✓
- 3.2 Frontend accounts page — React + TypeScript, masked numbers/balances render, create account works ✓
- 3.3 E2E testing — login → accounts → create → protected route all verified ✓

**Applied to:** `account-service/` (new module), `frontend/src/pages/Accounts.tsx`, `frontend/src/App.tsx`, `frontend/src/pages/Dashboard.tsx`

### Push checkpoint 3
Push `account-service` + frontend accounts after human confirms Task 3 complete.

---

## Task 4 — Transfers slice

### Subtask 4.1 — Scaffold `transaction-service` + `transaction_db`
**Subtasks:**
- Create `transaction-service` Spring Boot module
- Add `transactions` table schema with `idempotency_key`
- Add `POST /transfers` (debit source, credit target)
- Add `GET /transactions` (history)
- Add `GET /transactions/{id}` (single)
- Add Feign client to account-service (debit/credit by accountId)
- Add idempotency handling (repeat key → return original result)
- Add insufficient funds check → 409
**Verify after subtask:**
- What: service starts; transfer and history endpoints work
- Where: `genuine-bank/transaction-service/`
- How (start service):
  ```zsh
  cd /Users/macuser/Documents/KiloApps/genuine-bank/transaction-service
  mvn spring-boot:run
  ```
  Service runs on `http://localhost:8084`. If port 8084 is busy:
  ```zsh
  lsof -ti:8084 | xargs kill -9
  ```
- How (test transfer via curl):
  ```bash
  curl -s -X POST http://localhost:8084/api/transactions/transfers -H "Authorization: Bearer <TOKEN>" -H "Content-Type: application/json" -d '{"sourceAccountId":"<SOURCE_ID>","targetAccountId":"<TARGET_ID>","amount":100,"idempotencyKey":"test-1"}'
  ```
- How (test history with pagination):
  ```bash
  curl -s "http://localhost:8084/api/transactions?accountId=<ACCOUNT_ID>&page=0&size=10" -H "Authorization: Bearer <TOKEN>"
  ```
- Expected: transfer returns 200 with transaction details; idempotent repeat returns same result; insufficient funds → 409; history persists in DB and supports pagination
- Edge cases: same source/target → 400; negative amount → 400; target not found → 404; unauthorized → 401/403
- Note: Requires account-service running on port 8083 (Feign client calls debit/credit endpoints with JWT forwarding)
- Note: Transaction history persists in PostgreSQL (transaction_db) and supports pagination (page/size params)

### Subtask 4.2 — Frontend transfers page
**Subtasks:**
- Add Transfers page
- Add transfer form (source account, target account/customer, amount)
- Add transaction history list
- Call gateway transaction endpoints
**Verify after subtask:**
- What: transfer form submits; history list renders
- Where: `genuine-bank/frontend/src/pages/transfers/`
- How: navigate to `/transfers`; submit transfer
- Expected: transfer success; history shows masked counterparty
- Edge cases: insufficient funds error shown; invalid amount → validation error

### Subtask 4.3 — End-to-end test (Task 4)
**Test:**
- Log in; open `/transfers`
- Transfer between own accounts; verify source debited, target credited
- Repeat same idempotency key → same result (no duplicate)
- Transfer with insufficient funds → 409 error shown
- View history; counterparty masked
**Where:** `http://localhost:5173/transfers`; gateway `http://localhost:8080/api/transactions/*`
**How:** browser + network inspect
**Expected:** balances update correctly; no duplicate on repeat; 409 shown; masked counterparty in history
**Edge cases:** transfer to self → error; amount > balance → 409; network failure mid-transfer → no partial credit

### Push checkpoint 4
Push `transaction-service` + frontend transfers after human confirms Task 4 complete.

---

## Task 5 — Cards slice

### Subtask 5.1 — Scaffold `card-service` + `card_db`
**Subtasks:**
- Create `card-service` Spring Boot module
- Add `cards` table schema (last_four, pin_hash, status)
- Add `GET /cards` (list, masked number last-4 only)
- Add `PUT /cards/{id}/lock` → status LOCKED
- Add `PUT /cards/{id}/unlock` → status ACTIVE
- Add PIN never exposed in responses
**Verify after subtask:**
- What: service starts; card endpoints return last-4 only
- Where: `genuine-bank/card-service/`
- How: hit `http://localhost:8085/api/cards`; lock/unlock endpoints
- Expected: 200 with last-4 only; lock sets LOCKED; unlock sets ACTIVE; PIN absent
- Edge cases: card not found → 404; lock already-locked card → 409; full card number never returned

### Subtask 5.2 — Frontend cards page
**Subtasks:**
- Add Cards page
- Render card list (last-4, type, status)
- Add lock/unlock toggle
- Call gateway card endpoints
**Verify after subtask:**
- What: cards page renders; lock/unlock toggles status
- Where: `genuine-bank/frontend/src/pages/cards/`
- How: navigate to `/cards`; toggle lock
- Expected: last-4 only; status changes on toggle
- Edge cases: PIN field never shown; lock failure → error message

### Subtask 5.3 — End-to-end test (Task 5)
**Test:**
- Log in; open `/cards`; verify last-4 only
- Lock a card; verify status LOCKED
- Unlock; verify status ACTIVE
- Attempt transaction with locked card (via transfers) → declined
**Where:** `http://localhost:5173/cards`; gateway `http://localhost:8080/api/cards/*`
**How:** browser + network inspect
**Expected:** last-4 renders; status toggles; locked card blocks transactions
**Edge cases:** full card number never in response; PIN never exposed

### Push checkpoint 5
Push `card-service` + frontend cards after human confirms Task 5 complete.

---

## Task 6 — Notifications slice

### Subtask 6.1 — Scaffold `notification-service` + `notification_db`
**Subtasks:**
- Create `notification-service` Spring Boot module
- Add `notifications` table schema
- Add `GET /notifications` (list for customer)
- Add placeholder adapter (log-only, no real email/SMS provider)
- Add internal receive endpoint (used by transaction-service fire-and-forget)
**Verify after subtask:**
- What: service starts; notifications list returns records
- Where: `genuine-bank/notification-service/`
- How: hit `http://localhost:8086/api/notifications`
- Expected: 200 with notification list; adapter logs to console only
- Edge cases: no notifications → empty list; internal receive → 202 accepted

### Subtask 6.2 — Frontend alerts page
**Subtasks:**
- Add Alerts/Notifications page
- Render notification list
- Call gateway notification endpoints
**Verify after subtask:**
- What: alerts page renders list
- Where: `genuine-bank/frontend/src/pages/alerts/`
- How: navigate to `/alerts`
- Expected: notifications display; empty state if none
- Edge cases: fetch fails → error message

### Subtask 6.3 — End-to-end test (Task 6)
**Test:**
- Log in; open `/alerts`; verify notifications list
- Trigger a transfer (Task 4); verify notification queued/logged
**Where:** `http://localhost:5173/alerts`; gateway `http://localhost:8080/api/notifications`
**How:** browser + console logs for placeholder adapter
**Expected:** alerts render; transfer triggers log entry (no real provider)
**Edge cases:** no notifications → empty state; adapter failure does not break transfer flow

### Push checkpoint 6
Push `notification-service` + frontend alerts after human confirms Task 6 complete.

---

## Task 7 — Gateway + full-stack integration slice

### Subtask 7.1 — Scaffold `api-gateway`
**Subtasks:**
- Create `api-gateway` Spring Cloud Gateway module
- Add routes to all services (`/api/auth/*`, `/api/customers/*`, `/api/accounts/*`, `/api/transactions/*`, `/api/cards/*`, `/api/notifications/*`)
- Add JWT validation filter (validate token from `auth-service` or local)
- Add CORS config for frontend origin
- Add global error handling
**Verify after subtask:**
- What: gateway starts; routes forward to correct services
- Where: `genuine-bank/gateway/`
- How: hit `http://localhost:8080/api/*` for each service path
- Expected: 200 from correct downstream service; invalid JWT → 401
- Edge cases: unknown route → 404; downstream down → 502

### Subtask 7.2 — Docker Compose + seed data
**Subtasks:**
- Create `docker-compose.yml` (all services + Postgres + networking + health checks)
- Create seed data script (masked PII only) for all databases
- Add Dockerfiles for each service and frontend
**Verify after subtask:**
- What: full stack starts via `docker-compose up`
- Where: `genuine-bank/docker-compose.yml`
- How: `docker-compose up`; check health endpoints
- Expected: all services healthy; gateway reachable; seed data loaded with masked PII
- Edge cases: service start order; DB readiness before service start; raw PII absent from seed files

### Subtask 7.3 — End-to-end test (Task 7, full stack)
**Test:**
- `docker-compose up` full stack
- Login → view accounts → transfer → view cards → view profile → view alerts, all via gateway `http://localhost:8080/api/*`
- Invalid JWT → 401
**Where:** `http://localhost:8080` (gateway), browser at `http://localhost:5173`
**How:** full user journey through gateway
**Expected: all features reachable via gateway; no raw PII in any response; invalid token rejected
**Edge cases:** service restart mid-flow; database unavailable → 502; concurrent transfers → 409

### Push checkpoint 7
Push `gateway`, `docker-compose.yml`, seed data, full frontend after human confirms Task 7 complete.

---

## Completed Work Summary (as of 2026-12-10)

### Tasks Completed
- **Task 1 (common module):** DTOs, exceptions, PiiMaskUtil, JwtUtil; 20/20 unit tests pass.
- **Task 2 (auth-service + customer-service):** register/login, JWT auth, customer profile (port 8082), Profile.tsx, route + dashboard card, E2E verified. PR merged.
- **Task 3 (account-service):** port 8083, account_db, @Version locking, masked account numbers, Accounts.tsx, route + dashboard card, Dockerfile.
- **Task 4 (transaction-service):** port 8084, transaction_db, idempotency, transfer endpoints, debit/credit in account-service, Feign + JWT forwarding, Dockerfile.
- **Frontend Transfers.tsx:** numbered pagination (Prev/Next + page buttons), rows-per-page selector (10/25/50), server-side filtering (account, status, date range, search), full copyable transaction IDs, signed amounts (debit/credit), immediate feedback after transfer, clear empty/error states with Reset Filters.
- **CI/CD:** workflows v1→v7 (v5 customer profile, v6 accounts, v7 transactions), multi-stage Dockerfiles for auth-service, customer-service, account-service, transaction-service, and frontend. v4 reduced to 1m55s.

### Bug Fix: 42P18 SQL Error
- **Issue:** PostgreSQL `could not determine data type of parameter $6` when optional filters (status, search) were null on initial page load.
- **Fix:** Default `status` and `search` to `""` in controller; cast `:status` to text in repository; check `:search = ''` / `:status = ''` instead of IS NULL.
- **Files:** `TransactionController.java`, `TransactionRepository.java`

### Latest Commit
- `d79ff6a` — ci: add v7 workflow with transaction-service build and Docker push

## Change control for new guidance
If new guidance arrives at any checkpoint:
1. Pause subsequent subtasks/slices
2. I update this plan (schemas, subtasks, API contracts, decisions)
3. Re-confirm affected subtasks before proceeding
4. All implementation decisions and feature changes documented here

## Out of scope (MVP)
- Statement PDF generation, bill pay, mobile check deposit, external transfers, loans
- Real email/SMS provider (placeholder adapter, log only)
- Reactive/WebFlux, circuit breaker/resilience4j, multi-tenancy, OIDC beyond JWT

Plan path: `/Users/macuser/.local/share/kilo/plans/1796776914711-genuine-bank-plan.md`