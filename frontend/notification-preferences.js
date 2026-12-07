const defaults = Object.freeze({
    deadlineReminders: true,
    overdueReminders: true,
    assignmentReminders: true,
    announcements: true,
    reminderDays: 1
});

function storageKey(userId) {
    if (userId === null || userId === undefined) {
        throw new Error("User ID is required.");
    }

    return "taskflow.notifications." + String(userId);
}

export function normalizePreferences(values = {}) {
    const result = { ...defaults };

    Object.keys(defaults).forEach(key => {
        if (typeof defaults[key] === "boolean" &&
            typeof values[key] === "boolean") {
            result[key] = values[key];
        }
    });

    if ([1, 3, 7].includes(values.reminderDays)) {
        result.reminderDays = values.reminderDays;
    }

    return result;
}

export function loadPreferences(userId) {
    const key = storageKey(userId);

    try {
        const raw = localStorage.getItem(key);

        return raw
            ? normalizePreferences(JSON.parse(raw) || {})
            : { ...defaults };
    } catch {
        return { ...defaults };
    }
}

export function savePreferences(userId, values) {
    const preferences = normalizePreferences(values);

    localStorage.setItem(
        storageKey(userId),
        JSON.stringify(preferences)
    );

    return preferences;
}

export function resetPreferences(userId) {
    localStorage.removeItem(storageKey(userId));

    return { ...defaults };
}
