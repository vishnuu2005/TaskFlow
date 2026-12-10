import test from 'node:test';
import assert from 'node:assert/strict';
import { isOverdue, daysUntil } from './date-utils.mjs';

test('isOverdue detects past dates only', () => {
  assert.equal(isOverdue('2026-12-01', '2026-12-10'), true);
  assert.equal(isOverdue('2026-12-10', '2026-12-10'), false);
  assert.equal(isOverdue(null, '2026-12-10'), false);
});

test('daysUntil calculates day delta', () => {
  assert.equal(daysUntil('2026-12-15', '2026-12-10'), 5);
  assert.equal(daysUntil('', '2026-12-10'), null);
});
