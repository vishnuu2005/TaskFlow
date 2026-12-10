const PRIORITY_WEIGHT = { HIGH: 3, MEDIUM: 2, LOW: 1 };

export function sortTasksByPriority(tasks) {
  return [...(tasks || [])].sort(
    (a, b) => (PRIORITY_WEIGHT[b.priority] || 0) - (PRIORITY_WEIGHT[a.priority] || 0)
  );
}

export function sortTasksByDueDate(tasks) {
  return [...(tasks || [])].sort((a, b) =>
    String(a.dueDate || '9999-12-31').localeCompare(String(b.dueDate || '9999-12-31'))
  );
}
