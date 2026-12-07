function parseDate(value) {
    if (!/^\d{4}-\d{2}-\d{2}$/.test(value || "")) {
        return null;
    }

    const date = new Date(value + "T00:00:00Z");

    if (Number.isNaN(date.getTime())) {
        return null;
    }

    return date.toISOString().slice(0, 10) === value
        ? date
        : null;
}

export function daysUntilDeadline(dueDate, today) {
    const deadline = parseDate(dueDate);
    const current = parseDate(today);

    if (!deadline || !current) {
        return null;
    }

    return Math.round(
        (deadline - current) / 86400000
    );
}

export function classifyDeadline(task, today) {
    if (task.completed) return "COMPLETED";

    const days = daysUntilDeadline(task.dueDate, today);

    if (days === null) return "NO_DEADLINE";
    if (days < 0) return "OVERDUE";
    if (days === 0) return "DUE_TODAY";
    if (days === 1) return "DUE_TOMORROW";
    if (days <= 7) return "UPCOMING";

    return "SCHEDULED";
}

export function groupByDeadline(tasks, today) {
    const groups = {
        COMPLETED: [],
        OVERDUE: [],
        DUE_TODAY: [],
        DUE_TOMORROW: [],
        UPCOMING: [],
        SCHEDULED: [],
        NO_DEADLINE: []
    };

    tasks.forEach(task => {
        groups[classifyDeadline(task, today)].push(task);
    });

    return groups;
}

export function getUrgentTasks(tasks, today) {
    return tasks.filter(task => {
        const status = classifyDeadline(task, today);

        return [
            "OVERDUE",
            "DUE_TODAY",
            "DUE_TOMORROW"
        ].includes(status);
    });
}
