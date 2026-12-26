\# Krikbuzz Live



An interactive, real-time cricket experience combining live

match simulation, AI-powered cricket insights, fan engagement

and modern web technologies.



\## Project Overview



Krikbuzz Live simulates a five-match India vs Australia T20

cricket series with ball-by-ball updates approximately every

three seconds during active play.



The platform allows users to follow matches, explore player

statistics, predict delivery outcomes, earn achievements,

participate in live discussions and interact with an AI-powered

cricket assistant.



\## Features



\### Live Cricket Experience

\- Real-time scoreboard using WebSockets

\- Two-innings T20 match simulation

\- Ball-by-ball commentary

\- Current batter and bowler statistics

\- Batting and bowling scorecards

\- Fall of wickets

\- Target and required run rate calculations

\- Match results and Player of the Match



\### Series Management

\- Five-match India vs Australia T20 series

\- Match schedules and venue information

\- Upcoming, live and completed match filters

\- Series standings

\- Batting and bowling rankings

\- Leading run scorer and wicket taker

\- Team squads with 30 player profiles



\### AI Features

\- Gemini-powered cricket commentary

\- Context-aware cricket question answering

\- Match analysis and momentum insights

\- Post-match and series analysis

\- AI-assisted chat moderation

\- Match-data fallback when AI is unavailable



\### Fan Engagement

\- User registration and login

\- JWT-based authentication

\- Next-ball predictions

\- Automatic prediction evaluation

\- Points and leaderboard

\- Nine achievement badges

\- Real-time fan chat



\### Additional Features

\- Dynamic win probability charts

\- Voice input and spoken AI responses

\- Progressive Web App support

\- Offline access to saved scorecards

\- Wicket, six and match-result notifications

\- Web Push subscription support

\- AI-generated player portrait illustrations

\- Responsive dark navy interface



\## Technology Stack



| Layer | Technology |

|---|---|

| Frontend | React, JavaScript, Vite |

| Backend | Java 21, Spring Boot |

| Database | PostgreSQL |

| ORM | Spring Data JPA, Hibernate |

| Security | Spring Security, JWT, BCrypt |

| Real-time communication | WebSocket, STOMP |

| Artificial intelligence | Google Gemini API |

| Charts | Recharts |

| Icons | Lucide React |

| Offline support | Service Worker, PWA |

| Voice assistant | Web Speech API |

| Notifications | Web Push, VAPID |

| Build tools | Maven, npm |

| Version control | Git, GitHub |



\## System Architecture



&#x20;   React Frontend

&#x20;        |

&#x20;        | REST API / WebSocket

&#x20;        |

&#x20;   Spring Boot Backend

&#x20;        |

&#x20;        +-- Authentication and Security

&#x20;        +-- Match Simulation Engine

&#x20;        +-- Scorecard and Statistics Services

&#x20;        +-- Prediction and Leaderboard Services

&#x20;        +-- Chat and Achievement Services

&#x20;        +-- AI Integration

&#x20;        +-- Push Notification Services

&#x20;        |

&#x20;        +-- PostgreSQL Database

&#x20;        |

&#x20;        +-- Google Gemini API



\## Project Structure



&#x20;   krikbuzz-live/

&#x20;   |

&#x20;   +-- backend/

&#x20;   |   +-- src/main/java/com/krikbuzz/backend/

&#x20;   |   |   +-- config/

&#x20;   |   |   +-- controller/

&#x20;   |   |   +-- dto/

&#x20;   |   |   +-- entity/

&#x20;   |   |   +-- repository/

&#x20;   |   |   +-- service/

&#x20;   |   |   +-- util/

&#x20;   |   +-- src/main/resources/

&#x20;   |   +-- pom.xml

&#x20;   |   +-- mvnw.cmd

&#x20;   |

&#x20;   +-- frontend/

&#x20;   |   +-- public/

&#x20;   |   |   +-- images/

&#x20;   |   |   +-- icons/

&#x20;   |   +-- src/

&#x20;   |   |   +-- components/

&#x20;   |   |   +-- context/

&#x20;   |   |   +-- hooks/

&#x20;   |   |   +-- pages/

&#x20;   |   |   +-- services/

&#x20;   |   |   +-- utils/

&#x20;   |   +-- package.json

&#x20;   |

&#x20;   +-- README.md

&#x20;   +-- .gitignore



\## Prerequisites



\- Java 21

\- Node.js 24 or a compatible version

\- npm

\- PostgreSQL

\- Git

\- Gemini API key for AI features

\- Modern browser, preferably Chrome or Edge



\## Installation and Setup



\### 1. Database Setup



Open PostgreSQL using psql or pgAdmin.



Create the application database and database user:



```sql

CREATE USER krikbuzz\_user WITH PASSWORD 'your\_password';

CREATE DATABASE krikbuzz OWNER krikbuzz\_user;

```



Database tables and initial demonstration data are created

automatically by the backend.



\### 2. Backend Configuration



The backend runs on port 8080.



Configure the following environment variables:



| Variable | Purpose |

|---|---|

| DB\_PASSWORD | PostgreSQL password |

| JWT\_SECRET | Base64-encoded JWT signing secret |

| GEMINI\_API\_KEY | Google Gemini API key |

| DEMO\_CONTROL\_KEY | Administrative match activation key |

| VAPID\_PUBLIC\_KEY | Web Push public key |

| VAPID\_PRIVATE\_KEY | Web Push private key |

| VAPID\_SUBJECT | Web Push contact URI |



Never commit actual credentials to version control.



Generate a JWT secret using Windows PowerShell:



```powershell

$bytes = New-Object byte\[] 32

$rng = \[System.Security.Cryptography.RandomNumberGenerator]::Create()

$rng.GetBytes($bytes)

\[Convert]::ToBase64String($bytes)

$rng.Dispose()

```



Generate VAPID keys:



```powershell

npx.cmd web-push generate-vapid-keys

```



Set the environment variables in IntelliJ IDEA under

Run > Edit Configurations, or configure them in the shell

before starting the backend.



The VAPID subject should be a valid contact URI such as

mailto:your-email@example.com.



\### 3. Run the Backend



From the backend directory:



```powershell

.\\mvnw.cmd spring-boot:run

```



Alternatively, open the backend in IntelliJ IDEA and run

BackendApplication with the configured environment variables.



Health endpoint:



&#x20;   http://localhost:8080/api/health



\### 4. Run the Frontend



From the frontend directory:



```powershell

npm.cmd ci

npm.cmd run build

npm.cmd run preview -- --host localhost --port 5173 --strictPort

```



Open:



&#x20;   http://localhost:5173



Register a new account to access authenticated fan features.



\## Match Simulation



The demonstration series contains five simulated matches:



| Match | Match ID |

|---|---|

| Match 1 | demo |

| Match 2 | demo-2 |

| Match 3 | demo-3 |

| Match 4 | demo-4 |

| Match 5 | demo-5 |



Each match supports two innings, up to 20 overs per innings,

player statistics, predictions and automatic result calculation.



The first demonstration match starts automatically on a fresh

database when automatic startup is enabled.



Subsequent matches can be activated using the administrative

API. Existing completed matches are preserved.



\### Activate the Next Match



Register and log in to obtain a JWT.



Send a POST request to:



&#x20;   /api/admin/series/ind-aus-t20-2026/start-next



Required headers:



&#x20;   Authorization: Bearer YOUR\_JWT

&#x20;   X-Demo-Control-Key: YOUR\_DEMO\_CONTROL\_KEY



Only one match in the series can be active at a time.



\## REST API Examples



| Method | Endpoint |

|---|---|

| GET | /api/health |

| POST | /api/auth/register |

| POST | /api/auth/login |

| GET | /api/users/me |

| GET | /api/matches |

| GET | /api/matches/demo/live |

| GET | /api/matches/demo/scorecard |

| GET | /api/matches/demo/history |

| GET | /api/matches/demo/win-probability |

| GET | /api/matches/demo/analysis |

| GET | /api/players |

| GET | /api/teams/squads |

| GET | /api/series |

| GET | /api/schedule |

| POST | /api/predictions |

| GET | /api/predictions/me |

| GET | /api/leaderboard |

| POST | /api/chat |

| GET | /api/chat/demo |

| POST | /api/ask |

| GET | /api/badges/me |



Protected endpoints require JWT authentication.



\## WebSocket Topics



WebSocket endpoint:



&#x20;   ws://localhost:8080/ws



Example subscription topics:



&#x20;   /topic/matches/demo

&#x20;   /topic/scorecard/demo

&#x20;   /topic/chat/demo

&#x20;   /topic/commentary/demo

&#x20;   /topic/probability/demo

&#x20;   /topic/analysis/demo

&#x20;   /topic/notifications/demo

&#x20;   /topic/series/ind-aus-t20-2026

&#x20;   /topic/series-analysis/ind-aus-t20-2026



\## Security



\- BCrypt password hashing

\- JWT-based authentication

\- Protected REST endpoints

\- Input validation

\- Restricted CORS origins

\- WebSocket subscription validation

\- Administrative match activation key

\- Environment-based credential management

\- Local and AI-assisted chat moderation



\## Testing



The application has undergone manual integration testing

covering authentication, match simulation, WebSocket updates,

scorecards, predictions, leaderboards, AI features, offline

scorecards and frontend rendering.



Production build commands:



Backend:



```powershell

.\\mvnw.cmd clean package -DskipTests

```



Frontend:



```powershell

npm.cmd run build

```



The backend packaging command skips automated tests.



\## Limitations and Disclosures



\- Cricket matches, schedules and results are simulated.

\- The project does not consume an official live cricket feed.

\- Player squads are illustrative rather than current official

&#x20; national team selections.

\- Win probability is calculated using a rule-based heuristic,

&#x20; not a trained machine learning model.

\- AI responses depend on API availability and rate limits.

\- Chat moderation uses local rules when AI is unavailable.

\- Voice and push notifications depend on browser support,

&#x20; permissions and configuration.

\- Background push delivery requires additional verification

&#x20; across browsers and operating systems.

\- Offline scorecards display previously saved data rather than

&#x20; live updates. Complete wicket history may be unavailable.

\- The 30 player portraits are AI-generated illustrations,

&#x20; not official photographs. Facial likenesses are approximate.

\- Cricket rules are simplified for demonstration purposes.



\## Future Enhancements



\- Integration with an official cricket data provider

\- Additional international teams and tournaments

\- Machine learning-based win probability

\- Advanced cricket analytics

\- Expanded automated test coverage

\- Cloud deployment and scalability improvements

\- Additional cricket formats and delivery rules



\## Acknowledgements



Built using Java, Spring Boot, React, PostgreSQL and

Google Gemini.



Country flag assets are sourced from FlagCDN.



Player portraits are AI-generated illustrations.



Krikbuzz Live is an independent educational demonstration

project and is not affiliated with any official cricket

organization or commercial cricket platform.



