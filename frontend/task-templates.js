const templates = [
    {
        id: "study",
        title: "Daily Study Session",
        category: "Education",
        priority: "MEDIUM",
        description: "Complete planned study activities.",
        subtasks: [
            "Review previous notes",
            "Study new concepts",
            "Practice questions",
            "Prepare revision notes"
        ]
    },
    {
        id: "development",
        title: "Software Development",
        category: "Development",
        priority: "HIGH",
        description: "Implement and verify a feature.",
        subtasks: [
            "Review requirements",
            "Design implementation",
            "Write source code",
            "Execute tests",
            "Review changes"
        ]
    },
    {
        id: "meeting",
        title: "Team Meeting",
        category: "Work",
        priority: "MEDIUM",
        description: "Prepare and attend team discussion.",
        subtasks: [
            "Prepare agenda",
            "Review progress",
            "Discuss blockers",
            "Record action items"
        ]
    },
    {
        id: "assignment",
        title: "Complete Assignment",
        category: "Education",
        priority: "HIGH",
        description: "Complete academic assignment.",
        subtasks: [
            "Understand questions",
            "Collect references",
            "Prepare answers",
            "Review submission"
        ]
    },
    {
        id: "project",
        title: "Project Milestone",
        category: "Project",
        priority: "HIGH",
        description: "Complete a project milestone.",
        subtasks: [
            "Define objectives",
            "Allocate responsibilities",
            "Implement requirements",
            "Verify deliverables"
        ]
    }
];

export function getTemplates() {
    return JSON.parse(JSON.stringify(templates));
}

export function findTemplate(id) {
    return getTemplates().find(item => item.id === id) || null;
}

export function createTaskFromTemplate(id, dueDate) {
    const template = findTemplate(id);

    if (!template) {
        throw new Error("Unknown task template.");
    }

    return {
        title: template.title,
        description: template.description,
        category: template.category,
        priority: template.priority,
        dueDate: dueDate || null,
        status: "PENDING",
        subtasks: template.subtasks.map(title => ({
            title,
            completed: false
        }))
    };
}
