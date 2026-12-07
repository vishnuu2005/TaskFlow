export function formatDate(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");

    return `${year}-${month}-${day}`;
}

export function generateCalendar(year, month) {
    if (!Number.isInteger(month) || month < 0 || month > 11) {
        throw new Error("Month must be between 0 and 11.");
    }

    const first = new Date(year, month, 1);
    const start = new Date(year, month, 1 - first.getDay());

    return Array.from({ length: 42 }, (_, index) => {
        const date = new Date(
            start.getFullYear(),
            start.getMonth(),
            start.getDate() + index
        );

        return {
            date: formatDate(date),
            day: date.getDate(),
            currentMonth: date.getMonth() === month,
            weekend: [0, 6].includes(date.getDay())
        };
    });
}

export function groupTasksByDate(tasks) {
    const groups = new Map();

    tasks.forEach(task => {
        if (!task.dueDate) return;

        if (!groups.has(task.dueDate)) {
            groups.set(task.dueDate, []);
        }

        groups.get(task.dueDate).push(task);
    });

    return groups;
}

export function attachCalendarTasks(calendar, tasks) {
    const groups = groupTasksByDate(tasks);

    return calendar.map(day => ({
        ...day,
        tasks: groups.get(day.date) || []
    }));
}

export function navigateMonth(year, month, offset) {
    const date = new Date(year, month + offset, 1);

    return {
        year: date.getFullYear(),
        month: date.getMonth()
    };
}
