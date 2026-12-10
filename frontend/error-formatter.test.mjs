import test from 'node:test';
import assert from 'node:assert/strict';
import { formatApiError } from './error-formatter.mjs';

test('formatApiError extracts validation details or error message', () => {
  assert.equal(formatApiError({ details: { title: 'Title is required' } }), 'Title is required');
  assert.equal(formatApiError({ error: 'Unauthorized' }), 'Unauthorized');
  assert.equal(formatApiError(null), 'An unexpected error occurred');
});
