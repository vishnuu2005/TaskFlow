export function calculateProductivity(tasks, today) {
    const total = tasks.length;

    const completed = tasks.filter(
        task => task.completed === true
    ).length;

    const pending = total - completed;

    const overdue = tasks.filter(task =>
        !task.completed &&
        task.dueDate &&
        task.dueDate < today
    ).length;

    const highPriority = tasks.filter(
        task => task.priority === "HIGH"
    );

    const completedHighPriority = highPriority.filter(
        task => task.completed === true
    ).length;

    const completionRate = total
        ? completed / total
        : 0;

    const priorityRate = highPriority.length
        ? completedHighPriority / highPriority.length
        : completionRate;

    const deadlineRate = total
        ? 1 - overdue / total
        : 0;

    const score = total ? Math.round(
        completionRate * 60 +
        priorityRate * 25 +
        deadlineRate * 15
    ) : 0;

    return {
        total,
        completed,
        pending,
        overdue,
        completionRate: Math.round(completionRate * 100),
        score,
        level: classifyProductivity(score, total)
    };
}

export function classifyProductivity(score, total) {
    if (!total) return "NO_DATA";
    if (score >= 85) return "EXCELLENT";
    if (score >= 70) return "GOOD";
    if (score >= 50) return "MODERATE";
    return "NEEDS_IMPROVEMENT";
}

export function getRecommendations(metrics) {
    const recommendations = [];

    if (!metrics.total) {
        return ["Create your first task to begin tracking."];
    }

    if (metrics.overdue > 0) {
        recommendations.push(
            "Prioritize overdue tasks."
        );
    }

    if (metrics.completionRate < 50) {
        recommendations.push(
            "Break larger tasks into smaller subtasks."
        );
    }

    if (metrics.pending > 10) {
        recommendations.push(
            "Review and prioritize your pending workload."
        );
    }

    if (metrics.score >= 85) {
        recommendations.push(
            "Maintain your current productivity habits."
        );
    }

    return recommendations;
}
