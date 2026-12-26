\# Krikbuzz Live — System Architecture



\## 1. Architecture Overview



Krikbuzz Live is a full-stack, event-driven cricket simulation

platform using a layered Spring Boot backend, React frontend,

PostgreSQL persistence and Google Gemini AI integration.



The system combines REST APIs for request-response operations

and WebSockets for real-time event distribution.



```mermaid

flowchart TD

&#x20;   U\[Users - Browser or PWA] --> F\[React Frontend]

&#x20;   F <-->|REST API and JWT| B\[Spring Boot Backend]

&#x20;   B -->|STOMP WebSocket Events| F

&#x20;   B <-->|Spring Data JPA| D\[(PostgreSQL)]

&#x20;   B <-->|HTTPS| AI\[Google Gemini API]

&#x20;   B --> P\[Web Push Services]

&#x20;   P --> SW\[Browser Service Worker]

&#x20;   SW --> U

&#x20;   F <--> C\[Offline Scorecard Cache]

```



\## 2. Frontend Architecture



The frontend uses React and Vite with a component-based

architecture.



\### Presentation Layer



\- Live scoreboard

\- Current batter and bowler statistics

\- Ball-by-ball commentary

\- Match scorecards

\- Team squads and player profiles

\- Series statistics and schedules

\- Predictions and leaderboard

\- Fan chat and achievement badges

\- AI analysis and cricket assistant

\- Notification settings



\### State Management



React hooks manage component state, dashboard data,

authentication, notifications and offline scorecards.



Authentication context manages user sessions and JWT tokens.



\### Communication Layer



The API service handles REST requests, authorization headers,

JSON responses and error handling.



The WebSocket service manages STOMP subscriptions,

reconnection and real-time event processing.



\### Progressive Web App



The service worker supports application asset caching,

offline scorecard access and Web Push notifications.



Previously saved scorecards remain accessible when network

connectivity is unavailable.



Voice interaction uses the browser Web Speech API.



\## 3. Backend Architecture



The backend follows a layered Spring Boot architecture.



```mermaid

flowchart TD

&#x20;   R\[REST Requests] --> S\[Spring Security]

&#x20;   S --> C\[Controllers]

&#x20;   C --> V\[Service Layer]

&#x20;   V --> RP\[Repository Layer]

&#x20;   RP --> DB\[(PostgreSQL)]

&#x20;   V --> E\[Application Events]

&#x20;   E --> WS\[WebSocket Broadcast Services]

&#x20;   E --> AI\[Asynchronous AI Services]

&#x20;   E --> N\[Notification Services]

```



\### Configuration Layer



Responsible for:



\- Spring Security configuration

\- JWT encoding and decoding

\- Password hashing

\- CORS configuration

\- WebSocket configuration

\- Asynchronous task execution

\- Scheduled task execution

\- AI HTTP client configuration



\### Controller Layer



Exposes REST endpoints for authentication, matches,

scorecards, players, teams, series, predictions, leaderboards,

chat, AI assistance, badges and notifications.



\### Service Layer



Contains application business logic, including cricket

simulation, score calculation, player statistics,

prediction evaluation and AI integration.



\### Repository Layer



Uses Spring Data JPA to access PostgreSQL through repository

interfaces and transaction-aware database operations.



\### Entity Layer



Represents persistent domain objects and database

relationships.



\### DTO Layer



Transfers structured request and response data between

the backend and frontend without directly exposing all

persistent entity fields.



\## 4. Database Architecture



PostgreSQL stores application users, cricket data,

predictions, chat messages, achievements and subscriptions.



```mermaid

erDiagram

&#x20;   TEAM ||--o{ PLAYER : contains

&#x20;   SERIES ||--o{ MATCH : contains

&#x20;   MATCH ||--o{ INNINGS : contains

&#x20;   MATCH ||--o{ BALL\_EVENT : records

&#x20;   INNINGS ||--o{ BATTING\_STATS : contains

&#x20;   INNINGS ||--o{ BOWLING\_STATS : contains

&#x20;   PLAYER ||--o{ BATTING\_STATS : produces

&#x20;   PLAYER ||--o{ BOWLING\_STATS : produces

&#x20;   USER ||--o{ PREDICTION : submits

&#x20;   MATCH ||--o{ PREDICTION : receives

&#x20;   USER ||--o{ CHAT\_MESSAGE : sends

&#x20;   MATCH ||--o{ CHAT\_MESSAGE : contains

&#x20;   USER ||--o{ USER\_BADGE : earns

&#x20;   BADGE ||--o{ USER\_BADGE : defines

&#x20;   USER ||--o{ PUSH\_SUBSCRIPTION : registers

```



This diagram represents logical domain relationships.

Some associations are stored using identifier fields rather

than direct JPA entity relationships.



Database tables and initial demonstration data are created

automatically during application startup.



\## 5. Cricket Simulation Engine



The match simulator generates a delivery approximately

every three seconds for active matches.



Each delivery is processed within a database transaction.



```mermaid

flowchart TD

&#x20;   A\[Scheduled Simulation Tick] --> B\[Find Active Match]

&#x20;   B --> C\[Lock Match Record]

&#x20;   C --> D\[Generate Delivery Outcome]

&#x20;   D --> E\[Update Batter and Bowler Statistics]

&#x20;   E --> F\[Update Innings and Match Score]

&#x20;   F --> G\[Evaluate Fan Predictions]

&#x20;   G --> H\[Check Innings or Match Completion]

&#x20;   H --> I\[Calculate Win Probability]

&#x20;   I --> J\[Persist Match and Ball Event]

&#x20;   J --> K\[Commit Transaction]

&#x20;   K --> L\[Publish Real-Time Updates]

&#x20;   K --> M\[Trigger Eligible AI Tasks]

&#x20;   K --> N\[Trigger Eligible Notifications]

```



The simulator supports:



\- Two innings per match

\- Twenty overs per innings

\- Strike rotation

\- Wickets and batter replacement

\- Bowler rotation

\- Target calculation

\- Required run rate

\- Match completion and result calculation

\- Player and series statistics



Delivery outcomes are generated using weighted random

selection.



Matches are simulated and do not represent official

live cricket events.



\## 6. Real-Time Communication



REST APIs provide initial application data and handle

operations such as login, registration and predictions.



WebSockets distribute live updates without requiring

the user to manually refresh the page.



The backend uses STOMP topics for:



\- Match updates

\- Live scorecards

\- Ball commentary

\- Chat messages

\- Win probability

\- Match analysis

\- Series updates

\- Notifications



Application events are processed after successful

database transactions where applicable, reducing the risk

of broadcasting uncommitted match state.



The frontend also uses periodic data fetching to

refresh application state.



\## 7. Authentication and Security



```mermaid

sequenceDiagram

&#x20;   participant U as User

&#x20;   participant F as React

&#x20;   participant B as Spring Boot

&#x20;   participant D as PostgreSQL



&#x20;   U->>F: Enter email and password

&#x20;   F->>B: POST /api/auth/login

&#x20;   B->>D: Retrieve user

&#x20;   D-->>B: Stored password hash

&#x20;   B->>B: Verify BCrypt password

&#x20;   B-->>F: Signed JWT

&#x20;   F->>B: Request with Bearer token

&#x20;   B->>B: Validate JWT

&#x20;   B-->>F: Authorized response

```



Security mechanisms include:



\- BCrypt password hashing

\- JWT authentication

\- Protected API endpoints

\- Request validation

\- Restricted CORS origins

\- WebSocket subscription validation

\- Administrative match activation key

\- Environment-based secret configuration



Public cricket data is accessible without authentication.



Fan-specific actions require authentication.



The current architecture is designed for demonstration

purposes and has not undergone a comprehensive security audit.



\## 8. Artificial Intelligence Architecture



Google Gemini is integrated through a backend HTTP client.



AI capabilities include:



\- Contextual ball commentary

\- Cricket question answering

\- Match momentum analysis

\- Innings summaries

\- Post-match summaries

\- Series analysis

\- Chat moderation



The backend supplies structured cricket context to AI

prompts to improve relevance.



Eligible commentary and analysis tasks execute

asynchronously so that AI requests do not directly block

the normal delivery simulation workflow.



Request throttling and cooldown mechanisms help manage

API rate limits.



When AI is unavailable, supported features use

match-data-based or local-rule fallbacks.



AI-generated responses can contain inaccuracies.



\## 9. Win Probability Architecture



Win probability is calculated using a rule-based heuristic.



The calculation considers match conditions such as:



\- Current innings

\- Runs scored

\- Wickets remaining

\- Balls remaining

\- Target

\- Current run rate

\- Required run rate



Probability values are stored with delivery events and

displayed as historical charts in the frontend.



Completed matches receive definitive result probabilities.



This is not a trained machine learning prediction model.



\## 10. Fan Engagement Architecture



Authenticated users submit predictions for upcoming deliveries.



The backend validates prediction timing and prevents

duplicate predictions for the same user and delivery.



After each delivery:



\- Pending predictions are evaluated.

\- Correct predictions receive points.

\- Leaderboard statistics are updated from stored results.

\- Achievement eligibility is evaluated periodically.



Chat messages are validated and moderated before being

persisted and broadcast to connected clients.



\## 11. Offline and Notification Architecture



The PWA service worker caches application resources and

supported public cricket data.



Offline scorecards are displayed using previously saved

snapshots with an offline status indicator.



Push notification subscriptions are stored in PostgreSQL.



Eligible match events trigger notification processing

for wickets, sixes and match results.



VAPID credentials are used for Web Push authentication.



Browser permissions, service worker support and network

availability determine notification delivery.



\## 12. Deployment Architecture



The current local development environment uses:



\- React frontend on port 5173

\- Spring Boot backend on port 8080

\- PostgreSQL on port 5432

\- Google Gemini as an external AI service



The intended cloud deployment separates the frontend,

backend and managed PostgreSQL database.



```mermaid

flowchart TD

&#x20;   U\[Internet Users] -->|HTTPS| F\[Hosted React Frontend]

&#x20;   F <-->|HTTPS REST and WSS| B\[Hosted Spring Boot Backend]

&#x20;   B <-->|Database Connection| D\[(Managed PostgreSQL)]

&#x20;   B <-->|HTTPS| G\[Google Gemini API]

&#x20;   B --> P\[Web Push Providers]

```



Production deployment requires:



\- Public HTTPS frontend and backend URLs

\- Secure WebSocket connections

\- Production CORS configuration

\- Cloud database connection settings

\- Secure environment variables

\- Persistent database storage



Secrets must not be committed to GitHub.



\## 13. Design Decisions



\### React and Spring Boot



Separates presentation logic from backend business logic

and allows independent frontend and backend development.



\### PostgreSQL



Provides relational data storage, transactions and

persistent cricket and user statistics.



\### WebSockets



Enables real-time score updates and fan interactions.



\### Asynchronous AI Processing



Reduces the impact of external AI response latency on

the cricket simulation workflow.



\### Progressive Web App



Provides an installable web experience without requiring

separate native Android and iOS applications.



\## 14. Limitations



\- Cricket data and schedules are simulated.

\- Win probability uses a heuristic rather than trained ML.

\- Player portraits are AI-generated illustrations.

\- AI availability depends on external API quotas.

\- Offline data is historical rather than live.

\- Cricket delivery and dismissal rules are simplified.

\- Background push delivery requires further verification.

\- Automated test coverage and production load testing

&#x20; require further development.

\- Multi-instance simulation coordination would require

&#x20; additional design before horizontal scaling.



\## 15. Future Scalability



Potential improvements include:



\- Official cricket data integration

\- Redis caching

\- Distributed event processing

\- Dedicated simulation workers

\- Database connection pooling optimization

\- Centralized monitoring and logging

\- Automated CI/CD pipelines

\- Machine learning-based cricket analytics

\- Expanded integration and load testing



