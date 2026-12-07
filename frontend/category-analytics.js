export function analyzeCategories(tasks) {
    const categories = new Map();

    tasks.forEach(task => {
        const name = task.category || "General";

        if (!categories.has(name)) {
            categories.set(name, {
                category: name,
                total: 0,
                completed: 0,
                pending: 0,
                highPriority: 0
            });
        }

        const item = categories.get(name);

        item.total++;

        if (task.completed) {
            item.completed++;
        } else {
            item.pending++;
        }

        if (task.priority === "HIGH") {
            item.highPriority++;
        }
    });

    return Array.from(categories.values()).map(item => ({
        ...item,
        completionRate: item.total
            ? Math.round(item.completed / item.total * 100)
            : 0
    }));
}

export function rankCategories(tasks) {
    return analyzeCategories(tasks).sort(
        (a, b) => b.completionRate - a.completionRate
    );
}

export function getHighestWorkload(tasks) {
    const categories = analyzeCategories(tasks);

    return categories.sort(
        (a, b) => b.pending - a.pending
    )[0] || null;
}

export function getCategorySummary(tasks) {
    const categories = analyzeCategories(tasks);

    return {
        totalCategories: categories.length,
        fullyCompleted: categories.filter(
            item => item.completionRate === 100
        ).length,
        highestWorkload: getHighestWorkload(tasks)
    };
}
