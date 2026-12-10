export function formatRecurrenceLabel(frequency, interval = 1) {
  const n = Math.max(1, Number(interval) || 1);
  const freq = String(frequency || 'DAILY').toUpperCase();
  const unitMap = { DAILY: 'day', WEEKLY: 'week', MONTHLY: 'month' };
  const unit = unitMap[freq] || 'day';
  return n === 1 ? `Every ${unit}` : `Every ${n} ${unit}s`;
}
