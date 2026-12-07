export function normalizeProfile(profile) {
    return {
        name: String(profile.name || "").trim(),
        email: String(profile.email || "").trim(),
        bio: String(profile.bio || "").trim()
    };
}

export function validateName(name) {
    const value = String(name || "").trim();

    if (value.length < 2) {
        return "Name must contain at least two characters.";
    }

    if (value.length > 100) {
        return "Name must not exceed 100 characters.";
    }

    return null;
}

export function validateEmail(email) {
    const value = String(email || "").trim();

    if (value.length > 254) {
        return "Email address is too long.";
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
        return "Enter a valid email address.";
    }

    return null;
}

export function validateProfile(profile) {
    const normalized = normalizeProfile(profile);

    const errors = {
        name: validateName(normalized.name),
        email: validateEmail(normalized.email),
        bio: normalized.bio.length > 500
            ? "Biography must not exceed 500 characters."
            : null
    };

    return {
        valid: Object.values(errors).every(value => value === null),
        errors,
        profile: normalized
    };
}
