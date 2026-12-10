export function formatApiError(payload, fallback = 'An unexpected error occurred') {
  if (!payload || typeof payload !== 'object') return fallback;
  if (payload.details && typeof payload.details === 'object') {
    const first = Object.values(payload.details)[0];
    if (first) return String(first);
  }
  return payload.error || payload.message || fallback;
}
