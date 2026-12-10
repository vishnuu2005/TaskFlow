export function computeCompletionRate(tasks) {
  if (!tasks || tasks.length === 0) return 0;
  const done = tasks.filter((t) => Boolean(t.completed)).length;
  return Math.round((done / tasks.length) * 100);
}
