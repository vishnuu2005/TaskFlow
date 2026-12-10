import test from 'node:test';
import assert from 'node:assert/strict';
import { filterTasks } from './task-filter.mjs';

test('filterTasks filters by search, priority, and completion', () => {
  const items = [
    { title: 'Math HW', priority: 'HIGH', completed: false },
    { title: 'Read Book', priority: 'LOW', completed: true },
  ];
  assert.equal(filterTasks(items, { search: 'math' }).length, 1);
  assert.equal(filterTasks(items, { priority: 'LOW', completed: true }).length, 1);
  assert.equal(filterTasks(items, { completed: false }).length, 1);
});
