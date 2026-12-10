export function isOverdue(dueDateStr, todayStr = new Date().toISOString().slice(0, 10)) {
  if (!dueDateStr) return false;
  return String(dueDateStr).slice(0, 10) < String(todayStr).slice(0, 10);
}

export function daysUntil(dueDateStr, todayStr = new Date().toISOString().slice(0, 10)) {
  if (!dueDateStr) return null;
  const start = new Date(`${String(todayStr).slice(0, 10)}T00:00:00Z`);
  const end = new Date(`${String(dueDateStr).slice(0, 10)}T00:00:00Z`);
  return Math.round((end - start) / 86400000);
}
