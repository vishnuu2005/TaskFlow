import test from 'node:test';
import assert from 'node:assert/strict';
import { escapeCsvCell, tasksToCsv } from './csv-export.mjs';

test('escapeCsvCell quotes commas and double quotes', () => {
  assert.equal(escapeCsvCell('a, "b"'), '"a, ""b""' + '"');
});

test('tasksToCsv generates CSV with header', () => {
  const csv = tasksToCsv([{ title: 'Lab', priority: 'HIGH', status: 'PENDING', dueDate: '2026-12-12' }]);
  assert.match(csv, /^Title,Priority,Status,DueDate\nLab,HIGH,PENDING,2026-12-12$/);
});
