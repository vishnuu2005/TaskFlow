import test from 'node:test';
import assert from 'node:assert/strict';
import { computeCompletionRate } from './analytics-utils.mjs';

test('computeCompletionRate returns percentage', () => {
  assert.equal(computeCompletionRate([]), 0);
  assert.equal(computeCompletionRate([{ completed: true }, { completed: false }]), 50);
});
