export function filterTasks(tasks, { search = '', priority = '', completed = null } = {}) {
  const q = search.trim().toLowerCase();
  return (tasks || []).filter((t) => {
    if (q && !String(t.title || '').toLowerCase().includes(q)) return false;
    if (priority && String(t.priority || '').toUpperCase() !== priority.toUpperCase()) return false;
    if (completed !== null && Boolean(t.completed) !== Boolean(completed)) return false;
    return true;
  });
}
