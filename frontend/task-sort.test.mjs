import test from 'node:test';
import assert from 'node:assert/strict';
import { sortTasksByPriority, sortTasksByDueDate } from './task-sort.mjs';

test('sortTasksByPriority orders HIGH before LOW', () => {
  const sorted = sortTasksByPriority([{ priority: 'LOW' }, { priority: 'HIGH' }]);
  assert.equal(sorted[0].priority, 'HIGH');
});

test('sortTasksByDueDate puts earlier dates first', () => {
  const sorted = sortTasksByDueDate([{ dueDate: '2026-12-20' }, { dueDate: '2026-12-11' }]);
  assert.equal(sorted[0].dueDate, '2026-12-11');
});
