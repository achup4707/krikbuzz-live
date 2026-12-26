
const API_BASE_URL = (
    import.meta.env.VITE_API_BASE_URL ||
    "http://localhost:8080/api"
).replace(/\/+$/, "");


// ==========================================
// COMMON API REQUEST FUNCTION
// ==========================================

async function request(
    endpoint,
    {
        method = "GET",
        body,
        token,
        headers = {},
        signal
    } = {}
) {

    const authToken =
        token ?? sessionStorage.getItem("krikbuzz_token");

    const requestHeaders = {
        Accept: "application/json",
        ...headers
    };

    if (body !== undefined) {
        requestHeaders["Content-Type"] = "application/json";
    }

    if (authToken) {
        requestHeaders.Authorization = `Bearer ${authToken}`;
    }

    const response = await fetch(
        `${API_BASE_URL}${endpoint}`,
        {
            method,
            headers: requestHeaders,
            body: body !== undefined
                ? JSON.stringify(body)
                : undefined,
            signal
        }
    );

    const raw = await response.text();

    let data = null;

    if (raw) {
        try {
            data = JSON.parse(raw);
        } catch {
            data = raw;
        }
    }

    if (!response.ok) {

        const message =
            data?.message ||
            data?.detail ||
            (typeof data === "string" ? data : null) ||
            `Request failed (${response.status})`;

        const error = new Error(message);

        error.status = response.status;
        error.data = data;

        throw error;
    }

    return data;
}


const encode = (value) =>
    encodeURIComponent(String(value));


// ==========================================
// HEALTH CHECK
// ==========================================

export function checkHealth() {

    return request("/health");
}


// ==========================================
// AUTHENTICATION
// ==========================================

export function registerUser(userData) {

    return request("/auth/register", {
        method: "POST",
        body: userData,
        token: ""
    });
}


export function loginUser(credentials) {

    return request("/auth/login", {
        method: "POST",
        body: credentials,
        token: ""
    });
}


export function getCurrentUser(token) {

    return request("/users/me", {
        token
    });
}


// ==========================================
// MATCHES
// ==========================================

export function getMatches() {

    return request("/matches");
}


export function getMatch(matchId) {

    return request(
        `/matches/${encode(matchId)}`
    );
}


export function getLiveMatch(matchId) {

    return request(
        `/matches/${encode(matchId)}/live`
    );
}


// ==========================================
// SCORECARDS
// ==========================================

export function getMatchScorecard(matchId) {

    return request(
        `/matches/${encode(matchId)}/scorecard`
    );
}


export function getInningsScorecard(
    matchId,
    inningsNumber
) {

    return request(
        `/matches/${encode(matchId)}` +
        `/innings/${encode(inningsNumber)}/scorecard`
    );
}


// ==========================================
// BALL HISTORY AND COMMENTARY
// ==========================================

export function getBallHistory(matchId) {

    return request(
        `/matches/${encode(matchId)}/balls`
    );
}


export function getMatchHistory(matchId) {

    return request(
        `/matches/${encode(matchId)}/history`
    );
}


export function getInningsHistory(
    matchId,
    inningsNumber
) {

    return request(
        `/matches/${encode(matchId)}` +
        `/history/innings/${encode(inningsNumber)}`
    );
}


export function getMatchWickets(matchId) {

    return request(
        `/matches/${encode(matchId)}/history/wickets`
    );
}


export function getMatchBoundaries(matchId) {

    return request(
        `/matches/${encode(matchId)}/history/boundaries`
    );
}


// ==========================================
// PLAYERS
// ==========================================

export function getPlayers() {

    return request("/players");
}


export function getPlayer(playerId) {

    return request(
        `/players/${encode(playerId)}`
    );
}


export function searchPlayers(name) {

    return request(
        `/players/search?name=${encode(name)}`
    );
}


// ==========================================
// TEAM SQUADS
// ==========================================

export function getTeamPlayers(teamId) {

    return request(
        `/teams/${encode(teamId)}/players`
    );
}


export function getTeamSquad(teamId) {

    return request(
        `/teams/${encode(teamId)}/squad`
    );
}


export function getAllTeamSquads() {

    return request("/teams/squads");
}


// ==========================================
// SERIES
// ==========================================

export function getAllSeries() {

    return request("/series");
}


export function getSeries(seriesId) {

    return request(
        `/series/${encode(seriesId)}`
    );
}


export function getSeriesStandings(seriesId) {

    return request(
        `/series/${encode(seriesId)}/standings`
    );
}


export function getSeriesBattingStats(seriesId) {

    return request(
        `/series/${encode(seriesId)}/stats/batting`
    );
}


export function getSeriesBowlingStats(seriesId) {

    return request(
        `/series/${encode(seriesId)}/stats/bowling`
    );
}


export function getSeriesFixtures(
    seriesId,
    status = "ALL"
) {

    return request(
        `/series/${encode(seriesId)}/fixtures` +
        `?status=${encode(status)}`
    );
}


// ==========================================
// MATCH SCHEDULE
// ==========================================

export function getSchedule(status = "ALL") {

    return request(
        `/schedule?status=${encode(status)}`
    );
}


export function getFixture(matchId) {

    return request(
        `/schedule/${encode(matchId)}`
    );
}


// ==========================================
// WIN PROBABILITY
// ==========================================

export function getWinProbability(matchId) {

    return request(
        `/matches/${encode(matchId)}/win-probability`
    );
}


export function getWinProbabilityHistory(matchId) {

    return request(
        `/matches/${encode(matchId)}` +
        "/win-probability/history"
    );
}


// ==========================================
// AI MATCH ANALYSIS
// ==========================================

export function getMatchAnalysis(matchId) {

    return request(
        `/matches/${encode(matchId)}/analysis`
    );
}


export function getLatestMatchAnalysis(matchId) {

    return request(
        `/matches/${encode(matchId)}/analysis/latest`
    );
}


export function getMatchAnalysisByType(
    matchId,
    analysisType
) {

    return request(
        `/matches/${encode(matchId)}` +
        `/analysis/type/${encode(analysisType)}`
    );
}


// ==========================================
// PLAYER OF THE MATCH
// ==========================================

export function getPlayerOfMatch(matchId) {

    return request(
        `/matches/${encode(matchId)}/player-of-match`
    );
}


// ==========================================
// AI SERIES ANALYSIS
// ==========================================

export function getSeriesAnalysis(seriesId) {

    return request(
        `/series/${encode(seriesId)}/analysis`
    );
}


export function getSeriesAnalysisHistory(seriesId) {

    return request(
        `/series/${encode(seriesId)}/analysis/history`
    );
}


// ==========================================
// PREDICTIONS
// ==========================================

export function getPredictionStatus(
    matchId,
    token
) {

    return request(
        `/matches/${encode(matchId)}/prediction-status`,
        {
            token
        }
    );
}


export function submitPrediction(
    predictionData,
    token
) {

    return request("/predictions", {
        method: "POST",
        body: predictionData,
        token
    });
}


export function getMyPredictions(token) {

    return request("/predictions/me", {
        token
    });
}


// ==========================================
// LEADERBOARD
// ==========================================

export function getLeaderboard() {

    return request("/leaderboard");
}


// ==========================================
// FAN ACHIEVEMENT BADGES
// ==========================================

export function getAllBadges(token) {

    return request("/badges", {
        token
    });
}


export function getMyBadges(token) {

    return request("/badges/me", {
        token
    });
}


export function getUnlockedBadges(token) {

    return request("/badges/me/unlocked", {
        token
    });
}


export function getRecentBadges(token) {

    return request("/badges/me/recent", {
        token
    });
}


// ==========================================
// LIVE CHAT
// ==========================================

export function getChatHistory(matchId) {

    return request(
        `/chat/${encode(matchId)}`
    );
}


export function sendChatMessage(
    messageData,
    token
) {

    return request("/chat", {
        method: "POST",
        body: messageData,
        token
    });
}


// ==========================================
// ASK KRIKBUZZ AI
// ==========================================

export function askKrikbuzz(
    questionData,
    token
) {

    return request("/ask", {
        method: "POST",
        body: questionData,
        token
    });
}
