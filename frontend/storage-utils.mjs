export function safeJsonParse(raw, fallback = null) {
  if (!raw || typeof raw !== 'string') return fallback;
  try {
    return JSON.parse(raw);
  } catch {
    return fallback;
  }
}

export function buildStorageKey(namespace, key) {
  return `taskflow:${namespace}:${key}`;
}
