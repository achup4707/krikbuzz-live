
const BASE_URL = import.meta.env.BASE_URL || "/";


// ==========================================
// PLAYER IMAGE
// ==========================================

export function getPlayerImage(playerId) {

    if (!playerId) {
        return null;
    }

    const id = String(playerId).toUpperCase();

    if (!/^(IND|AUS)\d{2}$/.test(id)) {
        return null;
    }

    return `${BASE_URL}images/players/${id}.png`;
}


// ==========================================
// TEAM FLAG
// ==========================================

export function getTeamFlag(team) {

    const value = String(team || "")
        .trim()
        .toUpperCase();

    if (
        value === "IND" ||
        value === "IN" ||
        value === "INDIA"
    ) {

        return `${BASE_URL}images/flags/in.png`;
    }

    if (
        value === "AUS" ||
        value === "AU" ||
        value === "AUSTRALIA"
    ) {

        return `${BASE_URL}images/flags/au.png`;
    }

    return null;
}


// ==========================================
// TEAM COLOURS
// ==========================================

export function getTeamColors(team) {

    const value = String(team || "")
        .trim()
        .toUpperCase();

    if (["IND", "IN", "INDIA"].includes(value)) {

        return {
            primary: "#245AA5",
            secondary: "#E88B35",
            background: "#142D50"
        };
    }

    if (["AUS", "AU", "AUSTRALIA"].includes(value)) {

        return {
            primary: "#D4AD46",
            secondary: "#315B49",
            background: "#34301F"
        };
    }

    return {
        primary: "#64748B",
        secondary: "#94A3B8",
        background: "#253247"
    };
}


// ==========================================
// PLAYER INITIALS
// ==========================================

export function getPlayerInitials(name) {

    if (!name) {
        return "?";
    }

    return name
        .trim()
        .split(/\s+/)
        .filter(Boolean)
        .slice(0, 2)
        .map(word => word[0].toUpperCase())
        .join("") || "?";
}
