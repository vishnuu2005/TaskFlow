export class TaskSelection {
    constructor() {
        this.selected = new Set();
    }

    select(id) {
        this.selected.add(id);
    }

    deselect(id) {
        this.selected.delete(id);
    }

    toggle(id) {
        if (this.selected.has(id)) {
            this.deselect(id);
        } else {
            this.select(id);
        }
    }

    selectAll(tasks) {
        tasks.forEach(task => this.select(task.id));
    }

    clear() {
        this.selected.clear();
    }

    contains(id) {
        return this.selected.has(id);
    }

    count() {
        return this.selected.size;
    }

    getIds() {
        return Array.from(this.selected);
    }

    getSelectedTasks(tasks) {
        return tasks.filter(task => this.contains(task.id));
    }
}

export function buildPriorityUpdates(tasks, priority) {
    if (!["LOW", "MEDIUM", "HIGH"].includes(priority)) {
        throw new Error("Invalid priority.");
    }

    return tasks.map(task => ({
        id: task.id,
        priority
    }));
}

export function buildCategoryUpdates(tasks, category) {
    const value = String(category || "").trim();

    if (!value || value.length > 50) {
        throw new Error("Invalid category.");
    }

    return tasks.map(task => ({
        id: task.id,
        category: value
    }));
}

export function summarizeSelection(tasks) {
    const completed = tasks.filter(task => task.completed).length;

    return {
        total: tasks.length,
        completed,
        pending: tasks.length - completed
    };
}
