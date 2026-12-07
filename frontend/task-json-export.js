export function serializeTask(task) {
    return {
        id: task.id,
        title: task.title || "",
        description: task.description || "",
        priority: task.priority || "MEDIUM",
        category: task.category || "General",
        completed: Boolean(task.completed),
        dueDate: task.dueDate || null,
        subtasks: Array.isArray(task.subtasks)
            ? task.subtasks.map(item => ({
                title: item.title,
                completed: Boolean(item.completed)
            }))
            : []
    };
}

export function generateExport(tasks) {
    return {
        version: "1.0",
        application: "TaskFlow",
        exportedAt: new Date().toISOString(),
        totalTasks: tasks.length,
        tasks: tasks.map(serializeTask)
    };
}

export function downloadJson(tasks) {
    const data = JSON.stringify(
        generateExport(tasks),
        null,
        2
    );

    const blob = new Blob(
        [data],
        { type: "application/json" }
    );

    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");

    link.href = url;
    link.download = "taskflow-backup.json";

    document.body.appendChild(link);
    link.click();
    link.remove();

    setTimeout(() => URL.revokeObjectURL(url), 1000);
}
