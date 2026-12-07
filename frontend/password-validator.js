export function evaluatePassword(password) {
    const value = String(password || "");

    const checks = {
        minimumLength: value.length >= 8,
        recommendedLength: value.length >= 12,
        uppercase: /[A-Z]/.test(value),
        lowercase: /[a-z]/.test(value),
        number: /\d/.test(value),
        special: /[^A-Za-z0-9\s]/.test(value)
    };

    const score = Object.values(checks)
        .filter(Boolean).length;

    return {
        checks,
        score,
        level: score >= 6
            ? "STRONG"
            : score >= 4
                ? "MODERATE"
                : "WEAK"
    };
}

export function validatePassword(password, confirmation) {
    const errors = [];
    const result = evaluatePassword(password);

    if (!result.checks.minimumLength) {
        errors.push("Password requires at least 8 characters.");
    }

    if (password !== confirmation) {
        errors.push("Passwords do not match.");
    }

    return {
        valid: errors.length === 0,
        errors,
        strength: result.level
    };
}

export function passwordSuggestions(password) {
    const checks = evaluatePassword(password).checks;
    const suggestions = [];

    if (!checks.recommendedLength) {
        suggestions.push("Consider using a longer passphrase.");
    }

    if (!checks.special) {
        suggestions.push("Consider adding punctuation.");
    }

    return suggestions;
}
