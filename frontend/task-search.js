export function searchTasks(tasks, options = {}) {
    const query = String(options.query || "")
        .trim()
        .toLowerCase();

    return tasks.filter(task => {
        const searchable = [
            task.title,
            task.description,
            task.category
        ].filter(Boolean).join(" ").toLowerCase();

        if (query && !searchable.includes(query)) {
            return false;
        }

        if (options.priority &&
            task.priority !== options.priority) {
            return false;
        }

        if (options.category &&
            task.category !== options.category) {
            return false;
        }

        if (typeof options.completed === "boolean" &&
            task.completed !== options.completed) {
            return false;
        }

        if (options.fromDate &&
            (!task.dueDate || task.dueDate < options.fromDate)) {
            return false;
        }

        if (options.toDate &&
            (!task.dueDate || task.dueDate > options.toDate)) {
            return false;
        }

        return true;
    });
}

export function getSearchSuggestions(tasks, query) {
    const term = String(query || "").toLowerCase().trim();

    if (!term) return [];

    return [...new Set(
        tasks.map(task => task.title)
            .filter(title => typeof title === "string")
            .filter(title => title.toLowerCase().includes(term))
    )].slice(0, 10);
}

export function groupSearchResults(tasks) {
    return tasks.reduce((groups, task) => {
        const category = task.category || "General";

        if (!groups.has(category)) {
            groups.set(category, []);
        }

        groups.get(category).push(task);
        return groups;
    }, new Map());
}
