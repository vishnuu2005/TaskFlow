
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
