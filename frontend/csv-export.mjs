export function escapeCsvCell(value) {
  const str = String(value ?? '');
  if (/[",\n]/.test(str)) {
    return `"${str.replace(/"/g, '""')}"`;
  }
  return str;
}

export function tasksToCsv(tasks) {
  const header = 'Title,Priority,Status,DueDate';
  const rows = (tasks || []).map((t) =>
    [t.title, t.priority, t.status, t.dueDate].map(escapeCsvCell).join(',')
  );
  return [header, ...rows].join('\n');
}
