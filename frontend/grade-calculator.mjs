export function calculatePercentage(earned, total) {
  if (!total || total <= 0) return 0;
  return Math.round((earned / total) * 1000) / 10;
}

export function toLetterGrade(pct) {
  if (pct >= 90) return 'A';
  if (pct >= 80) return 'B';
  if (pct >= 70) return 'C';
  if (pct >= 60) return 'D';
  return 'F';
}
