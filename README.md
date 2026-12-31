# SkillBridge

SkillBridge connects youth job seekers with employers through private accounts, career recommendations, applications and learning resources.

## Run locally

Use Java 21, Maven, Node.js and MySQL. Create the `skill_bridge_db` database in MySQL first.

In PowerShell, set the database credentials for the backend and start it.

```powershell
cd backend
$env:DB_USER = "your_database_user"
$env:DB_PASSWORD = "your_database_password"
mvn spring-boot:run
```

In a second terminal, start the frontend.

```powershell
cd frontend
npm install
npm run dev
```

Open the Vite URL, normally http://localhost:5173. The API defaults to http://localhost:8080/api. Set `VITE_API_URL` before starting Vite to change it. Set `SKILLBRIDGE_FRONTENDORIGIN` to the frontend origin if using a different port.

The live verification used http://localhost:15173 with the API at http://localhost:18080/api because the default ports were occupied. Set `SERVER_PORT=18080`, `SKILLBRIDGE_FRONTENDORIGIN=http://localhost:15173` and `VITE_API_URL=http://localhost:18080/api` to use those ports.

## Accounts and privacy

Create a youth or employer account with an email and password. Youth users manage their own profile and resume. Applying to a job shares the current profile with the employer who posted that job. Employers can see applicants for their own jobs and update application statuses. The old unrestricted profile endpoints are blocked.

Passwords are salted and hashed with PBKDF2. Sessions use random bearer tokens stored as hashes in the database and expire after 12 hours. The browser keeps its token in session storage. For public deployment, add HTTPS, email verification, password recovery, login rate limiting and operational session cleanup. Employer signup is currently self-service.

Existing profiles are not automatically linked to new accounts. Users can create a separate private profile even if an unlinked legacy profile has the same email. Only the account's `profile_id` grants access. For an older MySQL database, back it up and run `backend/src/main/resources/db/migration/relax_legacy_profile_email.sql` to remove the old profile email uniqueness index. The account email remains unique. Legacy jobs have no employer owner until an administrator assigns `owner_account_id` after verifying ownership. Hibernate currently updates the schema on startup.

Profile deletion removes the account's profile and withdraws its applications. Employers lose access to that profile. The account and resume draft remain.

The original database password was present in the project configuration. Rotate it if it was used, including in any deployed environments.

## Features

- Explore 18 ECE, Mechanical and EEE career paths and 11 government exam routes, including RRB, Group I, SSC and UPSC. Links lead to official portals for current notifications and eligibility.
- The AI assistant retrieves relevant catalogue routes using local TF-IDF scoring and can use saved skills for personalized suggestions. It also provides basic resume and skill-gap guidance. It has no external language model or live vacancy feed.

- Email/password signup, login and sign out for youth and employers
- Private profiles, content-based career recommendations and skill-gap breakdowns
- Resume drafts with print/save-as-PDF export
- Job posting, applications, applicant review and status tracking
- In-app notices for applications, matching jobs and learning suggestions
- Skill quizzes with private score history
- Training catalogue ranked against missing skills from top recommendations

Career ranking uses TF-IDF weighted cosine similarity over skills and job titles. It runs locally without an external AI provider. Quiz scores are practice results and do not independently certify skills. Training links may lead to provider catalogues.

## Checks

```powershell
cd backend
mvn test
```

```powershell
cd frontend
npm run lint
npm run build
```

Backend tests use an isolated in-memory H2 database.

The optional `scripts/live-smoke-test.ps1` exercises a running local API and its matching MySQL database. Set `DB_USER` and `DB_PASSWORD` first. It creates synthetic records and removes records identified by its unique test ID. Back up the database before running it.

## Free Render + Supabase deployment

The root `Dockerfile` builds the React frontend into the Spring Boot application. `render.yaml` defines one free Render web service. PostgreSQL is selected with the `postgres` Spring profile. Local MySQL and Docker Compose remain available.

### Set up Supabase

1. Create a Free Supabase project. Choose a region near the Render service and keep the database password private.
2. In **Connect**, copy the **Session pooler** host, port and username. Use the exact values shown in your dashboard.
3. Keep the `skillbridge` schema out of Supabase's exposed schemas. The application creates it at startup. The app uses its own email/password authentication and connects directly to PostgreSQL.
4. For a JDBC URL, use `jdbc:postgresql://POOLER_HOST:5432/postgres?sslmode=require&prepareThreshold=0`. Use the pooler username, usually `postgres.PROJECT_REF`, as `DB_USER`. Supply the database password separately as `DB_PASSWORD`. For production, configure certificate verification using the Supabase CA.

### Set up Render

1. Push the code to a Git repository that Render can access. Exclude local backups and secrets.
2. Create a Blueprint from the repository in Render. Enter `DB_URL`, `DB_USER` and `DB_PASSWORD` as secret environment variables when prompted.
3. Review the Free plan and deploy. The initial database is empty. Register an employer and post a job to populate it.

Render Free services spin down after 15 minutes of inactivity. Supabase Free projects can pause after low activity and have a 500 MB database quota. Review current quotas before deploying.

This setup is intended for a demo. Before inviting real users, add email verification, password recovery and login rate limiting, establish backups, and review employer onboarding. Rotate the old local database password previously committed to Git history.

### Local containers

Copy `.env.example` to `.env`, set distinct strong passwords, and run `docker compose up --build`. The site will be available at http://localhost:8088 with a separate local MySQL volume.

See the [Render Free guide](https://render.com/docs/free), [Supabase connection guide](https://supabase.com/docs/guides/database/connecting-to-postgres) and [custom schema guide](https://supabase.com/docs/guides/api/using-custom-schemas).
