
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
