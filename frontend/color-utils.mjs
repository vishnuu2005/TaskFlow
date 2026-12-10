export function isValidHexColor(color) {
  return typeof color === 'string' && /^#([0-9a-fA-F]{3}|[0-9a-fA-F]{6})$/.test(color.trim());
}

export function normalizeCategoryColor(color, fallback = '#8b5cf6') {
  return isValidHexColor(color) ? color.trim().toLowerCase() : fallback;
}
