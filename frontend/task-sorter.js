const priorityRank = {
    HIGH: 3,
    MEDIUM: 2,
    LOW: 1
};

export function sortByTitle(tasks, ascending = true) {
    return [...tasks].sort((a, b) => {
        const result = String(a.title || "")
            .localeCompare(String(b.title || ""));

        return ascending ? result : -result;
    });
}

export function sortByPriority(tasks) {
    return [...tasks].sort((a, b) =>
        (priorityRank[b.priority] || 0) -
        (priorityRank[a.priority] || 0)
    );
}

export function sortByDeadline(tasks) {
    return [...tasks].sort((a, b) => {
        if (!a.dueDate && !b.dueDate) return 0;
        if (!a.dueDate) return 1;
        if (!b.dueDate) return -1;

        return a.dueDate.localeCompare(b.dueDate);
    });
}

export function sortByCompletion(tasks) {
    return [...tasks].sort((a, b) =>
        Number(Boolean(a.completed)) -
        Number(Boolean(b.completed))
    );
}

export function sortTasks(tasks, mode) {
    switch (mode) {
        case "TITLE_ASC":
            return sortByTitle(tasks, true);
        case "TITLE_DESC":
            return sortByTitle(tasks, false);
        case "PRIORITY":
            return sortByPriority(tasks);
        case "DEADLINE":
            return sortByDeadline(tasks);
        case "COMPLETION":
            return sortByCompletion(tasks);
        default:
            return [...tasks];
    }
}
