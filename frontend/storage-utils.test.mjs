import test from 'node:test';
import assert from 'node:assert/strict';
import { safeJsonParse, buildStorageKey } from './storage-utils.mjs';

test('safeJsonParse returns fallback on malformed JSON', () => {
  assert.deepEqual(safeJsonParse('{"a":1}'), { a: 1 });
  assert.deepEqual(safeJsonParse('{bad', []), []);
});

test('buildStorageKey namespaces keys', () => {
  assert.equal(buildStorageKey('auth', 'token'), 'taskflow:auth:token');
});
