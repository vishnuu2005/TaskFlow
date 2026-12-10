import test from 'node:test';
import assert from 'node:assert/strict';
import { formatRecurrenceLabel } from './recurrence-utils.mjs';

test('formatRecurrenceLabel formats singular and plural intervals', () => {
  assert.equal(formatRecurrenceLabel('DAILY', 1), 'Every day');
  assert.equal(formatRecurrenceLabel('WEEKLY', 2), 'Every 2 weeks');
});
