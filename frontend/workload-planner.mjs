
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
