function escapeCsv(value) {
    let text = String(value ?? "");

    if (/^[\s]*[=+\-@]|^[\t\r\n]/.test(text)) {
        text = "'" + text;
    }

    return '"' + text.replace(/"/g, '""') + '"';
}

export function generateTaskCsv(tasks) {
    const columns = [
        "ID",
        "Title",
        "Description",
        "Priority",
        "Category",
        "Due Date",
        "Status"
    ];

    const rows = tasks.map(task => [
        task.id,
        task.title,
        task.description,
        task.priority,
        task.category,
        task.dueDate,
        task.completed ? "Completed" : "Pending"
    ]);

    return [columns, ...rows]
        .map(row => row.map(escapeCsv).join(","))
        .join("\r\n");
}

export function downloadTaskCsv(tasks) {
    const csv = generateTaskCsv(tasks);

    const blob = new Blob(
        ["\uFEFF", csv],
        { type: "text/csv;charset=utf-8" }
    );

    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");

    const date = new Date().toISOString().slice(0, 10);

    link.href = url;
    link.download = "taskflow-" + date + ".csv";

    document.body.appendChild(link);
    link.click();
    link.remove();

    setTimeout(() => URL.revokeObjectURL(url), 1000);
}

export function exportCompletedTasks(tasks) {
    downloadTaskCsv(
        tasks.filter(task => task.completed === true)
    );
}

export function exportPendingTasks(tasks) {
    downloadTaskCsv(
        tasks.filter(task => task.completed !== true)
    );
}
