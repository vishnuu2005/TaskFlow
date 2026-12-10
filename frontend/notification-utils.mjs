export function countUnread(notifications) {
  return (notifications || []).filter((n) => !n.read && !n.isRead).length;
}

export function formatBadgeCount(count) {
  if (!count || count <= 0) return '';
  return count > 99 ? '99+' : String(count);
}
