# LaunchPad - Daily App & Startup Discovery Dashboard

## Project Overview

A personal web application that automatically scrapes newly launched apps and startup ideas daily from multiple sources (Product Hunt, Hacker News, IndieHackers) and displays them in a filterable, searchable dashboard with trend analysis.

**Owner:** Anwer-Albadarneh
**Type:** Full-stack monorepo (Java backend + React frontend)
**Goal:** Learning project + functional MVP

---

## Tech Stack

### Backend

- **Framework:** Spring Boot 3.x (Java 17+)
- **Build Tool:** Maven
- **Database:** PostgreSQL (Neon free tier for production, Docker for local)
- **Scraping:** Jsoup (HTML parsing) + REST clients for APIs (Hacker News API)
- **Scheduling:** Spring `@Scheduled` for daily cron jobs
- **Security:** Spring Security (basic auth, single user)
- **Hosting:** Render (free tier)

### Frontend

- **Framework:** React 18+ with Vite
- **Routing:** React Router v6
- **HTTP Client:** Axios
- **Charts:** Chart.js + react-chartjs-2
- **Styling:** CSS Modules or Tailwind CSS
- **Hosting:** Vercel (free tier)

---

## Project Structure

```
launchpad/
├── CLAUDE.md
├── README.md
├── .gitignore
│
├── backend/
│   ├── pom.xml
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/launchpad/
│   │   │   │   ├── LaunchpadApplication.java
│   │   │   │   │
│   │   │   │   ├── config/
│   │   │   │   │   ├── CorsConfig.java
│   │   │   │   │   └── SecurityConfig.java
│   │   │   │   │
│   │   │   │   ├── model/
│   │   │   │   │   ├── App.java
│   │   │   │   │   ├── Source.java
│   │   │   │   │   ├── Category.java
│   │   │   │   │   └── Rating.java
│   │   │   │   │
│   │   │   │   ├── repository/
│   │   │   │   │   ├── AppRepository.java
│   │   │   │   │   └── RatingRepository.java
│   │   │   │   │
│   │   │   │   ├── service/
│   │   │   │   │   ├── AppService.java
│   │   │   │   │   ├── TrendService.java
│   │   │   │   │   └── scraper/
│   │   │   │   │       ├── ScraperService.java          (interface)
│   │   │   │   │       ├── HackerNewsScraperService.java
│   │   │   │   │       ├── ProductHuntScraperService.java
│   │   │   │   │       └── IndieHackersScraperService.java
│   │   │   │   │
│   │   │   │   ├── scheduler/
│   │   │   │   │   └── ScrapingScheduler.java
│   │   │   │   │
│   │   │   │   ├── controller/
│   │   │   │   │   ├── AppController.java
│   │   │   │   │   ├── TrendController.java
│   │   │   │   │   └── RatingController.java
│   │   │   │   │
│   │   │   │   └── dto/
│   │   │   │       ├── AppDTO.java
│   │   │   │       ├── AppFilterRequest.java
│   │   │   │       └── TrendDTO.java
│   │   │   │
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       ├── application-dev.yml
│   │   │       └── application-prod.yml
│   │   │
│   │   └── test/java/com/launchpad/
│   │       ├── service/
│   │       └── controller/
│   │
│   └── Dockerfile
│
├── frontend/
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   ├── public/
│   ├── src/
│   │   ├── main.jsx
│   │   ├── App.jsx
│   │   ├── api/
│   │   │   └── client.js               (Axios instance + interceptors)
│   │   ├── components/
│   │   │   ├── AppCard.jsx
│   │   │   ├── AppGrid.jsx
│   │   │   ├── FilterBar.jsx
│   │   │   ├── SearchBar.jsx
│   │   │   ├── StarRating.jsx
│   │   │   ├── TrendChart.jsx
│   │   │   └── Navbar.jsx
│   │   ├── pages/
│   │   │   ├── Dashboard.jsx
│   │   │   ├── Trends.jsx
│   │   │   └── AppDetail.jsx
│   │   └── styles/
│   │
│   └── Dockerfile
│
└── docker-compose.yml                   (local dev: Postgres + backend + frontend)
```

---

## Database Schema

```sql
-- Sources: where apps were scraped from
CREATE TABLE sources (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,       -- 'producthunt', 'hackernews', 'indiehackers'
    base_url VARCHAR(255),
    active BOOLEAN DEFAULT true
);

-- Categories for organizing apps
CREATE TABLE categories (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,      -- 'AI', 'SaaS', 'Developer Tools', etc.
    slug VARCHAR(100) NOT NULL UNIQUE
);

-- Main apps table
CREATE TABLE apps (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    url VARCHAR(500),
    source_id INTEGER REFERENCES sources(id),
    category_id INTEGER REFERENCES categories(id),
    external_id VARCHAR(255),               -- ID from the source (e.g., HN story ID)
    launch_date DATE NOT NULL,
    scraped_at TIMESTAMP DEFAULT NOW(),
    upvotes_from_source INTEGER DEFAULT 0,  -- upvotes on the original platform
    UNIQUE(source_id, external_id)          -- prevent duplicates per source
);

-- User ratings (personal ratings)
CREATE TABLE ratings (
    id SERIAL PRIMARY KEY,
    app_id INTEGER REFERENCES apps(id) ON DELETE CASCADE,
    score INTEGER CHECK (score >= 1 AND score <= 5),
    notes TEXT,
    rated_at TIMESTAMP DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_apps_launch_date ON apps(launch_date DESC);
CREATE INDEX idx_apps_category ON apps(category_id);
CREATE INDEX idx_apps_source ON apps(source_id);
CREATE INDEX idx_apps_name_search ON apps(name varchar_pattern_ops);
```

---

## API Endpoints

### Apps

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/apps` | List apps with filters (query params: `category`, `source`, `date_from`, `date_to`, `search`, `sort`, `page`, `size`) |
| GET | `/api/apps/{id}` | Get single app details |
| POST | `/api/apps/{id}/rate` | Rate an app (body: `{ score, notes }`) |
| GET | `/api/apps/today` | Get today's scraped apps |

### Trends

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/trends/daily` | Apps count per day (last 30 days) |
| GET | `/api/trends/categories` | Apps count by category |
| GET | `/api/trends/sources` | Apps count by source |

### Admin / Scraper

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/scraper/run` | Manually trigger a scrape |
| GET | `/api/scraper/status` | Last scrape time + results |

---

## Data Sources & Scraping Strategy

### Hacker News (Priority 1 - easiest)
- **API:** https://hacker-news.firebaseio.com/v0/ (free, no auth)
- **Strategy:** Fetch "Show HN" posts from `/topstories.json`, filter by title prefix "Show HN:"
- **Schedule:** Every day at 08:00 UTC

### Product Hunt (Priority 2)
- **API:** GraphQL API requires an access token (free developer account)
- **Strategy:** Fetch daily top posts via API
- **Fallback:** Scrape the homepage with Jsoup if API access is limited
- **Schedule:** Every day at 09:00 UTC

### IndieHackers (Priority 3)
- **API:** No public API
- **Strategy:** Scrape the product listings page with Jsoup
- **Note:** Most fragile source, HTML changes may break scraper
- **Schedule:** Every day at 10:00 UTC

### Scraping Rules
- Always respect `robots.txt`
- Add 2-3 second delays between requests
- Rotate user-agent strings
- Log all scraping failures with source and timestamp
- Deduplicate by `(source_id, external_id)` before inserting

---

## Environment Variables

### Backend (`application.yml` / env vars)

```
DATABASE_URL=postgresql://user:pass@host:5432/launchpad
SPRING_PROFILES_ACTIVE=dev
APP_SECURITY_USERNAME=admin
APP_SECURITY_PASSWORD=<your-password>
PRODUCTHUNT_API_TOKEN=<optional>
SCRAPER_ENABLED=true
CORS_ALLOWED_ORIGINS=http://localhost:5173
```

### Frontend (`.env`)

```
VITE_API_BASE_URL=http://localhost:8080/api
```

---

## Development Commands

### Backend

```bash
# Navigate to backend
cd backend

# Run locally (requires Postgres running)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Run tests
./mvnw test

# Build JAR
./mvnw clean package -DskipTests

# Run with Docker
docker-compose up backend db
```

### Frontend

```bash
# Navigate to frontend
cd frontend

# Install dependencies
npm install

# Run dev server (port 5173)
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

### Full Stack (Docker Compose)

```bash
# Start everything
docker-compose up

# Start with rebuild
docker-compose up --build
```

---

## Code Conventions

### Java (Backend)
- Follow standard Java naming conventions (camelCase methods, PascalCase classes)
- Use constructor injection (not `@Autowired` on fields)
- DTOs for all API responses (never expose entities directly)
- Use `Optional` return types from repositories
- Write unit tests for services, integration tests for controllers
- Keep controllers thin — business logic goes in services

### React (Frontend)
- Functional components only (no class components)
- Use `useState` and `useEffect` for state management (no Redux needed for personal app)
- File naming: PascalCase for components (`AppCard.jsx`), camelCase for utilities (`client.js`)
- One component per file
- API calls go in `src/api/` directory, not inside components
- Use `async/await` over `.then()` chains

### Git
- Branch naming: `feature/description`, `fix/description`
- Commit messages: imperative mood, e.g., "Add HN scraper service"
- Keep commits atomic — one logical change per commit

---

## Implementation Phases

### Phase 1 — Backend Foundation (Week 1)
- [ ] Initialize Spring Boot project with Maven
- [ ] Define entities: App, Source, Category, Rating
- [ ] Create JPA repositories
- [ ] Build AppService with filtering/pagination
- [ ] Build REST controllers (apps, trends)
- [ ] Configure PostgreSQL connection
- [ ] Add CORS configuration
- [ ] Write basic tests

### Phase 2 — Scrapers (Week 2)
- [ ] Implement ScraperService interface
- [ ] Build HackerNewsScraperService (using free API)
- [ ] Build ProductHuntScraperService
- [ ] Build IndieHackersScraperService (Jsoup)
- [ ] Set up ScrapingScheduler with @Scheduled
- [ ] Add deduplication logic
- [ ] Add error handling and logging

### Phase 3 — React Frontend (Week 3)
- [ ] Scaffold Vite + React project
- [ ] Create Axios API client
- [ ] Build Dashboard page with AppGrid
- [ ] Build FilterBar and SearchBar components
- [ ] Build StarRating component
- [ ] Build TrendChart with Chart.js
- [ ] Add React Router for navigation

### Phase 4 — Deploy & Polish (Week 4)
- [ ] Add Spring Security (basic auth)
- [ ] Create Dockerfiles for both services
- [ ] Deploy backend to Render
- [ ] Deploy frontend to Vercel
- [ ] Configure environment variables in production
- [ ] Test full pipeline: scrape → store → display
- [ ] Add scraper failure alerting (log-based)

---

## Free Tier Hosting Plan

| Service | Provider | Free Tier Limits |
|---------|----------|-----------------|
| PostgreSQL | Neon | 0.5 GB storage, auto-suspend after 5 min idle |
| Backend | Render | 750 hours/month, sleeps after 15 min idle |
| Frontend | Vercel | 100 GB bandwidth, unlimited deploys |
| Source Control | GitHub | Unlimited private repos |

**Note:** Render free tier sleeps the backend after 15 min of inactivity. The `@Scheduled` cron jobs will NOT fire while the app is sleeping. Workaround: use a free cron service like cron-job.org to ping your health endpoint every 14 minutes to keep it alive, OR use Render's cron job feature (free tier includes one cron job).

---

## Scalability Notes (Future)

- If data grows large, add full-text search with PostgreSQL `tsvector` instead of `LIKE` queries
- If more sources are added, extract scrapers into a separate worker service
- If the app becomes multi-user, add JWT auth and a users table
- If real-time updates are needed, add WebSocket support with Spring WebSocket
- Consider adding Redis for caching frequently accessed dashboard data
