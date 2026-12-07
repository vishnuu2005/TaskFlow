
export function dailyCompletion(tasks, date) {
    const daily = tasks.filter(t => t.dueDate === date);

    const completed = daily.filter(t =>
        t.completed === true || t.status === "COMPLETED"
    ).length;

    return {
        total: daily.length,
        completed,
        pending: daily.length - completed,
        rate: daily.length
            ? Math.round(completed / daily.length * 100)
            : 0
    };
}

export function tasksInRange(tasks, start, end) {
    if (!start || !end || start > end) {
        throw new Error("Invalid date range");
    }

    return tasks.filter(task =>
        task.dueDate &&
        task.dueDate >= start &&
        task.dueDate <= end
    );
}

export function overloadedDays(tasks, limit = 5) {
    if (!Number.isInteger(limit) || limit < 1) {
        throw new Error("Invalid workload limit");
    }

    const counts = new Map();

    for (const task of tasks) {
        if (!task.dueDate ||
            task.completed === true ||
            task.status === "COMPLETED") continue;

        counts.set(
            task.dueDate,
            (counts.get(task.dueDate) || 0) + 1
        );
    }

    return [...counts.entries()]
        .filter(([, count]) => count > limit)
        .map(([date, count]) => ({
            date,
            count,
            excess: count - limit
        }))
        .sort((a,b) => a.date.localeCompare(b.date));
}

export function estimateDailyEffort(tasks, date) {
    const defaults = {
        HIGH: 90,
        MEDIUM: 60,
        LOW: 30
    };

    const pending = tasks.filter(t =>
        t.dueDate === date &&
        t.completed !== true &&
        t.status !== "COMPLETED"
    );

    const minutes = pending.reduce((total, task) => {
        const estimate = task.estimatedMinutes;

        return total + (
            Number.isFinite(estimate) && estimate > 0
                ? estimate
                : defaults[task.priority] || 60
        );
    }, 0);

    return {
        tasks: pending.length,
        minutes,
        hours: Math.round(minutes / 60 * 100) / 100
    };
}

export function weeklySchedule(tasks, startDate) {
    const start = new Date(startDate + "T00:00:00Z");

    if (!Number.isFinite(start.getTime()) ||
        start.toISOString().slice(0,10) !== startDate) {
        throw new Error("Invalid start date");
    }

    return Array.from({length:7}, (_, index) => {
        const day = new Date(start);

        day.setUTCDate(day.getUTCDate() + index);

        const date = day.toISOString().slice(0,10);

        return {
            date,
            tasks: tasks.filter(t => t.dueDate === date),
            completion: dailyCompletion(tasks, date),
            effort: estimateDailyEffort(tasks, date)
        };
    });
}
